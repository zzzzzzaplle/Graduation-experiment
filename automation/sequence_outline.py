"""Extract candidate test paths from a restricted PlantUML sequence diagram."""

import argparse
import json
import re
from pathlib import Path


def parse(source):
    """Keep source lines and nested control blocks, rejecting unknown syntax."""
    body = []
    stack = []
    actors = set()
    participants = set()
    lines = source.read_text(encoding="utf-8-sig").splitlines()
    content = [(i, s.strip()) for i, s in enumerate(lines, 1)
               if s.strip() and not s.strip().startswith("'")]
    if not content or content[0][1] != "@startuml" or content[-1][1] != "@enduml":
        raise ValueError(f"{source}: expected one @startuml ... @enduml block")
    for number, line in content[1:-1]:
        location = f"{source}:{number}"
        if line.startswith("title "):
            continue
        if match := re.fullmatch(r"(actor|participant) (\w+)", line):
            role, name = match.groups()
            participants.add(name)
            if role == "actor":
                actors.add(name)
        elif match := re.fullmatch(r"(alt|loop|else)\s+(.+)", line):
            kind, label = match.groups()
            if kind == "else":
                if not stack or stack[-1][1]["kind"] != "alt":
                    raise ValueError(f"{location}: unexpected else")
                block = stack[-1][1]
            else:
                block = {"kind": kind, "line": number, "arms": []}
                body.append(block)
                stack.append((body, block))
            body = []
            block["arms"].append((number, label, body))
        elif line == "end":
            if not stack:
                raise ValueError(f"{location}: unmatched end")
            body, block = stack.pop()
            if block["kind"] == "alt" and len(block["arms"]) < 2:
                raise ValueError(f"{location}: expected explicit else")
        elif match := re.fullmatch(r"(\w+)\s*(--?>)\s*(\w+)\s*:\s*(.+)", line):
            sender, arrow, receiver, message = match.groups()
            if not {sender, receiver} <= participants:
                raise ValueError(f"{location}: undeclared participant")
            kind = "internal"
            if sender in actors and arrow == "->":
                kind = "call"
            elif receiver in actors and arrow == "-->":
                kind = "reply"
            body.append({"line": number, "kind": kind, "from": sender, "to": receiver,
                         "arrow": arrow, "message": message})
        elif re.fullmatch(r"note (left|right) of \w+\s*:.+", line, re.I):
            body.append({"line": number, "kind": "note", "message": line})
        else:
            raise ValueError(f"{location}: unsupported syntax: {line}")
    if stack:
        raise ValueError(f"{source}:{stack[-1][1]['line']}: unclosed block")
    return body


def paths(nodes):
    """Depth-first enumeration. A loop has two alternatives: skip or enter once."""
    if not nodes:
        yield []
        return
    node, *rest = nodes
    if "arms" not in node:
        for tail in paths(rest):
            yield [node, *tail]
        return
    if node["kind"] == "loop":
        for tail in paths(rest):
            yield [{"kind": "loop", "line": node["line"], "iterations": 0,
                    "label": node["arms"][0][1]}, *tail]
    for number, label, branch in node["arms"]:
        choice = {"kind": node["kind"], "line": number, "label": label}
        if node["kind"] == "loop":
            choice["iterations"] = 1
        for tail in paths(branch + rest):
            yield [choice, *tail]


def outline(trace):
    steps, review, pending = [], [], []
    choices, observations = [], []
    for event in trace:
        line = event["line"]
        if event["kind"] in ("alt", "loop"):
            choices.append(event)
        elif event["kind"] == "note":
            observations.append(event)
        elif event["kind"] == "internal" and event["arrow"] == "-->":
            observations.append(event)
        elif event["kind"] == "call":
            step = {"line": line, "target": event["to"], "call": event["message"]}
            steps.append(step)
            pending.append((event["from"], step))
        elif event["kind"] == "reply":
            if not pending or (pending[-1][0], pending[-1][1]["target"]) != (event["to"], event["from"]):
                review.append(f"L{line} 返回消息缺少匹配的外部调用")
                continue
            _, step = pending.pop()
            value = event["message"]
            step["reply_line"] = line
            if value == "void":
                review.append(f"L{line} 无返回值，需补充可观察的状态检查")
            elif re.fullmatch(r"true|false|null|-?\d+", value):
                step["expected"] = value
            else:
                step["expected_description"] = value
                review.append(f"L{line} 需明确预期值或判定规则")
    for _, step in pending:
        review.append(f"L{step['line']} 需补充结果检查")
    if not any(e["kind"] in ("call", "internal") for e in trace):
        review.append("该路径没有操作消息，需确认是否有可检查的初始状态")
    elif not steps:
        review.append("缺少外部调用，需明确测试入口")
    return {"choices": choices, "steps": steps, "observation_candidates": observations,
            "review": review, "source_lines": [e["line"] for e in trace]}


def generate(directory):
    result = {"loop_iterations": [0, 1], "diagrams": []}
    for source in sorted(directory.glob("*.puml")):
        candidates = []
        for index, trace in enumerate(paths(parse(source)), 1):
            if index > 1024:
                raise ValueError(f"{source}: more than 1024 paths, split the diagram")
            candidates.append({"id": f"{source.stem}-{index:02}", **outline(trace)})
        result["diagrams"].append({"source": source.name, "paths": candidates})
    if not result["diagrams"]:
        raise ValueError(f"{directory}: no .puml files")
    return result


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("diagrams", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    try:
        result = generate(args.diagrams)
        args.output.write_text(json.dumps(result, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    except (OSError, ValueError) as error:
        parser.error(str(error))
    for diagram in result["diagrams"]:
        print(diagram["source"], len(diagram["paths"]))
