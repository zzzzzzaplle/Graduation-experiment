from __future__ import annotations

import argparse
import re
import shutil
from pathlib import Path
from xml.etree import ElementTree as ET


XSI_TYPE = "{http://www.w3.org/2001/XMLSchema-instance}type"
EECG_SOURCE = "http://www.ustb.edu.cn/sei/mde/EnhancedCodeGen"

ECORE_PRIMITIVES = {
    "EString": "String",
    "EInt": "int",
    "EIntegerObject": "Integer",
    "EBoolean": "boolean",
    "EBooleanObject": "Boolean",
    "EDouble": "double",
    "EDoubleObject": "Double",
    "EFloat": "float",
    "EFloatObject": "Float",
    "ELong": "long",
    "ELongObject": "Long",
    "EByte": "byte",
    "EByteObject": "Byte",
    "EShort": "short",
    "EShortObject": "Short",
    "EChar": "char",
    "ECharacterObject": "Character",
    "EJavaObject": "Object",
    "EJavaClass": "Class<?>",
}

MODEL_DOC_PATTERN = re.compile(
    r"(<!--\s*begin-model-doc\s*-->)(.*?)(<!--\s*end-model-doc\s*-->)",
    re.DOTALL,
)

# Matches the `* Algorithm:` section inside a model-doc block up to the next
# specification label (Summary, Related Features, Related Classes, Input,
# Output, Pre-condition, Post-condition) or the end of the model-doc block.
ALGORITHM_SECTION_PATTERN = re.compile(
    r"^[ \t]*\*[ \t]*(?:\d+\.[ \t]*)?(?:\*\*)?Algorithm(?:\*\*)?[ \t]*:.*?"
    r"(?=^[ \t]*\*[ \t]*(?:\d+\.[ \t]*)?(?:\*\*)?"
    r"(?:Summary|Related Features|Related Classes|Inputs?|Outputs?|Pre-conditions?|Post-conditions?)"
    r"(?:\*\*)?[ \t]*:|\Z)",
    re.MULTILINE | re.DOTALL,
)


# 读取 Ecore 文件并解析出 XML 根节点。
def _load_ecore_root(ecore_path: Path) -> ET.Element:
    text = ecore_path.read_text(encoding="utf-8-sig")
    text = re.sub(r'^<\?xml\b[^?]*\?>\s*', "", text, count=1)
    return ET.fromstring(text)


# 从类型引用中提取名称，例如将 #//Book 转为 Book。
def _ref_name(type_ref: str | None) -> str | None:
    if not type_ref:
        return None
    if "//" in type_ref:
        return type_ref.rsplit("//", 1)[1].strip()
    return type_ref.strip()


# 从元素的 eType 属性或同名子节点读取类型引用。
def _element_type_ref(element: ET.Element) -> str | None:
    direct = element.get("eType")
    if direct:
        return direct
    child = element.find("eType")
    if child is not None:
        return child.get("href") or child.get("eType")
    return None


# 根据 upperBound 判断元素是否允许多个值。
def _is_many(element: ET.Element) -> bool:
    upper = element.get("upperBound")
    if upper is None:
        return False
    try:
        value = int(upper)
    except ValueError:
        return False
    return value < 0 or value > 1


# 去掉 Java 类型名中当前模型的包名前缀。
def _simplify_pkg_prefix(java_type: str, pkg_name: str) -> str:
    prefix = f"edu.{pkg_name}."
    return java_type.replace(prefix, "")


# 建立自定义 Ecore 数据类型到 Java 类型的映射，保留泛型信息。
def _build_datatype_map(root: ET.Element) -> dict[str, str]:
    pkg_name = root.get("name", "")
    mapping: dict[str, str] = {}
    for classifier in root.findall("eClassifiers"):
        if classifier.get(XSI_TYPE) != "ecore:EDataType":
            continue
        name = classifier.get("name", "")
        instance_type = classifier.get("instanceTypeName")
        instance_class = classifier.get("instanceClassName")
        resolved = instance_type or instance_class or name
        if not instance_type and instance_class:
            bounds = []
            for param in classifier.findall("eTypeParameters"):
                bound_el = param.find("eBounds")
                bound_name = _ref_name(bound_el.get("eClassifier")) if bound_el is not None else None
                bounds.append(bound_name or "?")
            if bounds:
                resolved = f"{instance_class}<{', '.join(bounds)}>"
        mapping[name] = _simplify_pkg_prefix(resolved, pkg_name)
    return mapping


# 将模型元素的类型转换为 Java 类型，多值元素用 List 或 EList 表示。
def _resolve_type(element: ET.Element, datatypes: dict[str, str], *, for_emf_list: bool = False) -> str:
    raw_name = _ref_name(_element_type_ref(element))
    if not raw_name:
        return "void"
    base = ECORE_PRIMITIVES.get(raw_name) or datatypes.get(raw_name) or raw_name
    if _is_many(element):
        boxed = {
            "int": "Integer",
            "boolean": "Boolean",
            "double": "Double",
            "float": "Float",
            "long": "Long",
            "byte": "Byte",
            "short": "Short",
            "char": "Character",
        }.get(base, base)
        container = "EList" if for_emf_list else "List"
        return f"{container}<{boxed}>"
    return base


# 判断操作是否无注解或带有 EECG generated=true 标记，以筛选目标操作。
def _is_target_operation(op: ET.Element) -> bool:
    annotations = op.findall("eAnnotations")
    if not annotations:
        return True
    for ann in annotations:
        if ann.get("source") == EECG_SOURCE:
            for detail in ann.findall("details"):
                if detail.get("key") == "generated":
                    return detail.get("value") == "true"
    return False


# 将 Ecore 模型转换为 PlantUML 类图文本，展示类、枚举、继承和引用关系。
def ecore_to_plantuml(ecore_path: Path) -> str:
    root = _load_ecore_root(ecore_path)
    pkg_name = root.get("name", ecore_path.stem)
    datatypes = _build_datatype_map(root)

    classes = sorted(
        (c for c in root.findall("eClassifiers") if c.get(XSI_TYPE) == "ecore:EClass"),
        key=lambda c: c.get("name", ""),
    )
    enums = sorted(
        (c for c in root.findall("eClassifiers") if c.get(XSI_TYPE) == "ecore:EEnum"),
        key=lambda c: c.get("name", ""),
    )

    lines = ["@startuml", "", f"title {pkg_name} Model", ""]

    for cls in classes:
        cls_name = cls.get("name", "")
        is_interface = cls.get("interface") == "true"
        is_abstract = cls.get("abstract") == "true"
        if is_interface:
            header = f"interface {cls_name}"
        elif is_abstract:
            header = f"abstract class {cls_name}"
        else:
            header = f"class {cls_name}"
        lines.append(f"{header} {{")

        features = cls.findall("eStructuralFeatures")
        attrs = sorted(
            (f for f in features if f.get(XSI_TYPE) == "ecore:EAttribute"),
            key=lambda f: f.get("name", ""),
        )
        refs = sorted(
            (f for f in features if f.get(XSI_TYPE) == "ecore:EReference"),
            key=lambda f: f.get("name", ""),
        )
        ops = sorted(cls.findall("eOperations"), key=lambda o: o.get("name", ""))

        for attr in attrs:
            lines.append(f"    {attr.get('name')} : {_resolve_type(attr, datatypes)}")
        for ref in refs:
            lines.append(f"    {ref.get('name')} : {_resolve_type(ref, datatypes)}")
        for op in ops:
            params = ", ".join(
                f"{p.get('name')} : {_resolve_type(p, datatypes)}"
                for p in op.findall("eParameters")
            )
            ret = _resolve_type(op, datatypes)
            lines.append(f"    {op.get('name')}({params}) : {ret}")
        lines.append("}")
        lines.append("")

    for enum in enums:
        lines.append(f"enum {enum.get('name')} {{")
        literals = sorted(
            enum.findall("eLiterals"),
            key=lambda lit: int(lit.get("value", "0")),
        )
        for lit in literals:
            lines.append(f"    {lit.get('name')}")
        lines.append("}")
        lines.append("")

    for cls in classes:
        cls_name = cls.get("name", "")
        super_attr = cls.get("eSuperTypes", "").strip()
        if super_attr:
            for token in super_attr.split():
                sup_name = _ref_name(token)
                if sup_name:
                    lines.append(f"{cls_name} --|> {sup_name}")
        refs = sorted(
            (f for f in cls.findall("eStructuralFeatures") if f.get(XSI_TYPE) == "ecore:EReference"),
            key=lambda f: f.get("name", ""),
        )
        for ref in refs:
            target = _ref_name(_element_type_ref(ref))
            if not target:
                continue
            arrow = "*--" if ref.get("containment") == "true" else "-->"
            mult = '"*" ' if _is_many(ref) else ""
            opposite = ref.get("eOpposite")
            opp_note = ""
            if opposite and "/" in opposite:
                opp_note = f"  'opposite: {opposite.rsplit('/', 1)[-1]}"
            lines.append(f"{cls_name} {arrow} {mult}{target} : {ref.get('name')}{opp_note}")

    lines.append("@enduml")
    return "\n".join(lines) + "\n"


# 提取目标操作的包名、类名、操作名和方法签名。
def extract_target_operations(ecore_path: Path) -> list[dict[str, str]]:
    root = _load_ecore_root(ecore_path)
    pkg_name = root.get("name", "")
    datatypes = _build_datatype_map(root)
    operations: list[dict[str, str]] = []

    for cls in root.findall("eClassifiers"):
        if cls.get(XSI_TYPE) != "ecore:EClass":
            continue
        cls_name = cls.get("name", "")
        for op in cls.findall("eOperations"):
            if not _is_target_operation(op):
                continue
            op_name = op.get("name", "")
            params = ", ".join(
                f"{p.get('name')}: {_resolve_type(p, datatypes, for_emf_list=True)}"
                for p in op.findall("eParameters")
            )
            ret = _resolve_type(op, datatypes, for_emf_list=True)
            operations.append({
                "package": f"edu.{pkg_name}" if pkg_name else "",
                "class": cls_name,
                "operation": op_name,
                "signature": f"{cls_name}::{op_name}({params}) : {ret}",
            })
    return operations


# 按类分组生成 Markdown 清单，列出目标操作的总数和方法签名。
def format_target_operations_md(ecore_path: Path) -> str:
    root = _load_ecore_root(ecore_path)
    pkg_name = root.get("name", ecore_path.stem)
    ops = extract_target_operations(ecore_path)
    lines = [
        f"# Target Operations (`edu.{pkg_name}`)",
        "",
        f"Total target operations (`EECG/generated = true`): **{len(ops)}**",
        "",
    ]
    grouped: dict[str, list[dict[str, str]]] = {}
    for item in ops:
        grouped.setdefault(item["class"], []).append(item)
    for cls_name, items in grouped.items():
        lines.append(f"## `{cls_name}`")
        for item in items:
            lines.append(f"- `{item['signature']}`")
        lines.append("")
    return "\n".join(lines).rstrip() + "\n"


# 移除 Java 模型注释中的 Algorithm 段落，返回处理后的源码和移除数量。
def strip_algorithm_text(java_source: str) -> tuple[str, int]:
    stripped_count = 0

    # 清理单个模型注释块，保留起止标记并累计移除的段落数。
    def _clean_block(match: re.Match[str]) -> str:
        nonlocal stripped_count
        start_tag, body, end_tag = match.group(1), match.group(2), match.group(3)
        cleaned, count = ALGORITHM_SECTION_PATTERN.subn("", body)
        stripped_count += count
        return f"{start_tag}{cleaned}{end_tag}"

    updated = MODEL_DOC_PATTERN.sub(_clean_block, java_source)
    return updated, stripped_count


# 递归处理 Java 骨架文件，原地移除注释中的 Algorithm 段落并返回总数。
def strip_algorithm_from_skeleton(skeleton_dir: Path) -> int:
    total_stripped = 0
    for java_file in sorted(skeleton_dir.rglob("*.java")):
        if not java_file.is_file():
            continue
        original = java_file.read_text(encoding="utf-8", errors="replace")
        cleaned, count = strip_algorithm_text(original)
        if count:
            java_file.write_text(cleaned, encoding="utf-8")
            total_stripped += count
    return total_stripped


# 将需求文件复制到输出目录，并生成类图和目标操作清单。
def prepare_static_inputs(ecore_path: Path, requirement_path: Path, output_dir: Path) -> None:
    output_dir.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(requirement_path, output_dir / "requirement.txt")
    (output_dir / "class_diagram.puml").write_text(ecore_to_plantuml(ecore_path), encoding="utf-8")
    (output_dir / "target_operations.md").write_text(format_target_operations_md(ecore_path), encoding="utf-8")


# 解析命令行参数，按需生成实验输入或清理 Java 骨架注释。
def main() -> int:
    parser = argparse.ArgumentParser(
        description="Prepare static MBT inputs from Ecore and/or strip Algorithm from a Java skeleton directory."
    )
    parser.add_argument("--ecore", type=Path, help="Path to *_origin.ecore (or sample .ecore)")
    parser.add_argument("--requirement", type=Path, help="Path to requirement.txt")
    parser.add_argument("--out", type=Path, help="Output directory for static inputs")
    parser.add_argument("--strip-skeleton", type=Path, help="Java skeleton directory to strip Algorithm sections in-place")
    args = parser.parse_args()

    if args.ecore and args.out:
        if args.requirement:
            prepare_static_inputs(args.ecore, args.requirement, args.out)
        else:
            args.out.mkdir(parents=True, exist_ok=True)
            (args.out / "class_diagram.puml").write_text(ecore_to_plantuml(args.ecore), encoding="utf-8")
            (args.out / "target_operations.md").write_text(format_target_operations_md(args.ecore), encoding="utf-8")

    if args.strip_skeleton:
        removed = strip_algorithm_from_skeleton(args.strip_skeleton)
        print(f"Stripped Algorithm from {removed} method doc block(s) under {args.strip_skeleton}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
