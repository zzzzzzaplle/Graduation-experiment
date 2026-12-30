import {Presentation,PresentationFile,FileBlob} from "@oai/artifact-tool";
import fs from 'node:fs/promises';import path from 'node:path';import {pathToFileURL} from 'node:url';
const dir=process.cwd(),skill=process.env.SKILLDIR,ct=skill+'/container_tools/',py=process.env.PYEXE;
const {defineLayoutSlot,fillLayoutSlot}=await import(pathToFileURL(ct+'native_layout_slots.mjs'));
const fontPolicy={basis:"reference",families:["Microsoft YaHei"],referencePath:"C:/Users/Zeqing/Downloads/论文汇报.pdf",referenceSha256:"963ff71dc72b5402bc401e0a73ce0ff2a5c6bfb7f012fe537b2c799e37a13fa9"};
const presentation=Presentation.create({slideSize:{width:1280,height:720}});presentation.slides.add();
const m=presentation.masters.add("正文"),l=presentation.layouts.add("组会");l.setParentLayoutId(m.id);
const slot=defineLayoutSlot(l,{name:"Title",type:"title",index:0,position:{left:24,top:16,width:1232,height:80},style:{fontSize:"28pt",typeface:"Microsoft YaHei",alignment:"center",verticalAlignment:"middle",bold:true,color:"#000000"}});
function makeNativeBulletParagraphs(items, options = {}) {
  if (!Array.isArray(items) || items.length === 0 ||
      items.some((item) => typeof item !== "string" || !item.trim())) {
    throw new Error("Native bullet items must be nonempty source-backed strings");
  }
  const allowed = new Set(["marginLeftPoints", "hangingPoints", "spaceAfterPoints", "bulletCharacter"]);
  if (!options || typeof options !== "object" || Array.isArray(options) ||
      Object.keys(options).some((key) => !allowed.has(key))) {
    throw new Error("Use explicit point-based native bullet options");
  }
  const { marginLeftPoints = 18, hangingPoints = 9, spaceAfterPoints = 8,
    bulletCharacter = "•" } = options;
  if (![marginLeftPoints, hangingPoints, spaceAfterPoints].every((value) =>
    typeof value === "number" && Number.isFinite(value) && value >= 0 && value <= 1000) ||
    hangingPoints <= 0 || marginLeftPoints < hangingPoints ||
    typeof bulletCharacter !== "string" || [...bulletCharacter].length !== 1 || !bulletCharacter.trim()) {
    throw new Error("Invalid native bullet geometry or marker");
  }
  return items.map((item) => ({
    bulletCharacter,
    marginLeft: Math.round(marginLeftPoints * 12700),
    indent: -Math.round(hangingPoints * 12700),
    spaceAfter: Math.round(spaceAfterPoints * 100),
    runs: [item],
  }));
}

/** Keep formatted notes homogeneous, including the blank lines between sections. */
function makeSpeakerNotesParagraphs(options = {}) {
  if (!options || typeof options !== "object" || Array.isArray(options) ||
      Object.keys(options).some(key => key !== "cues" && key !== "sources")) {
    throw new TypeError("Pass speaker notes as an object with cues and/or sources");
  }
  const { cues = [], sources = [] } = options;
  const paragraphs = [];
  for (const [heading, items] of [["Notes", cues], ["Sources", sources]]) {
    if (!Array.isArray(items)) throw new TypeError(`${heading} must be a list of strings`);
    for (const item of items) {
      if (typeof item !== "string" || !item.trim() || item.includes("[object Object]")) {
        throw new TypeError(`${heading} entries must contain the intended text`);
      }
    }
    if (items.length === 0) continue;
    if (paragraphs.length > 0) paragraphs.push({ runs: [] }, { runs: [] });
    paragraphs.push({ runs: [{ run: heading, textStyle: { bold: true } }] });
    paragraphs.push(...makeNativeBulletParagraphs(items, { spaceAfterPoints: 0 }));
  }
  return paragraphs;
}

let s;const p=presentation;
function tx(t,x,y,w,h,size,b=false,center=false,name="正文",bullet=false){
let a=s.shapes.add({geometry:"textbox",name,position:{left:x,top:y,width:w,height:h},line:{style:"solid",fill:"none",width:0},fill:"none"});
a.text=bullet?makeNativeBulletParagraphs([t],{bulletCharacter:"➢",marginLeftPoints:24,hangingPoints:24,spaceAfterPoints:0}):t;
a.text.style={fontSize:size+"pt",typeface:"Microsoft YaHei",bold:b,color:"#111111",alignment:center?"center":"left",verticalAlignment:"middle",autoFit:"none",insets:{left:0,right:0,top:0,bottom:0}};return a}
function title(t){s=p.slides.add({layoutId:l.id});fillLayoutSlot(s,slot,t)}
function row(t,y,b=false){tx(t,b?84:132,y,b?1140:1095,54,b?20:17,b,false,b?"主题":"说明",true)}
function notes(cues,...sources){s.speakerNotes.text=makeSpeakerNotesParagraphs({cues,sources})}
function table(v,y,ws,rh,sz=16){let width=ws.reduce((a,b)=>a+b);let a=s.tables.add({rows:v.length,columns:ws.length,position:{left:(1280-width)/2,top:y,width,height:rh*v.length},columnWidths:ws,values:v});
v.forEach((r,i)=>{a.rows[i].height=rh;r.forEach((t,j)=>{let c=a.getCell(i,j);c.fill=i?(i%2?"#CDD4DB":"#E8EBEF"):"#156082";c.anchor="center";c.text.style={typeface:"Microsoft YaHei",fontSize:sz+"pt",bold:i===0||j===0,color:i?"#111111":"#FFFFFF",alignment:"center",verticalAlignment:"middle"};let z={style:"solid",fill:"#FFFFFF",width:2};c.borders={top:z,bottom:z,left:z,right:z}})})}
s=p.slides.items[0];tx("从需求到测试计划",40,120,1200,80,34,true,true,"Title");tx("大语言模型与 GraphWalker 如何分工？",30,200,1220,65,25,true,true,"Subtitle")
table([["研究问题","让大模型先描述业务流程，能否减少建图错误？"],["输入","需求文档、UML 类图和待测操作清单"],["方法","大模型提取场景，程序按规则建图，GraphWalker 生成路径"],["输出","包含操作步骤和预期结果的测试计划"]],320,[185,885],57,15);
notes(["放置一根管道后再撤销，看起来只有两个动作。但如果第一步就失败了，第二步应该检查什么？我想用这个例子说明怎样从一条需求得到不同的测试路径。"],"gw-demo/README.md，Pipeline","gw-demo/WEB_TEST_PROMPT_PA19_BLIND.md");
function list(t,rows){title(t);rows.forEach((r,i)=>{row(r,114+i*58+Math.floor(i/3)*15,i%3===0)})}
list("为什么先让大模型写时序图？",[
"以管道游戏中的“放置与撤销”为例",
"玩家把管道放入空格后再撤销，管道应回到队首。",
"如果目标格已占用，且此前没有放置记录，撤销会怎样？",
"直接生成图模型时，大模型要同时处理两类问题",
"理解业务规则，判断每种条件下允许哪些操作、应该看到什么结果。",
"维护图的结构，保证每条边都有起点和终点，分支能接回后续流程。",
"我们的思路",
"让大模型按发生顺序描述交互，在结果不同的地方写明条件和预期。",
"让程序按固定规则连接各个步骤，便于单独检查业务描述和图结构。"])
notes(["先请大家想一想，撤销失败的前提是什么？如果历史记录里还有上一次放置，答案就会变。这个前提需要从业务语义中提取。","大模型也可以直接写图。我们想验证，减少它维护节点引用的工作，能否提高生成质量。"],"gw-demo/WEB_TEST_PROMPT_PA19_BLIND.md，Gameplay Operations","gw-demo/samples/01_place_and_undo_pipe.json")
list("GraphWalker 如何生成测试路径？",[
"GraphWalker 是开源的基于模型的测试工具（Model-Based Testing，MBT）",
"它接受有向图。顶点表示流程所处的位置，边表示操作或状态变化。",
"它从起点出发，按选定的策略生成一条或多条测试路径。",
"为什么选用 GraphWalker？",
"可以指定停止条件，例如要求模型中的每条边至少经过一次。",
"可以组合不同策略。原型先探索尚未覆盖的边，再用 A* 寻路回到起点。",
"如何核对覆盖结果？",
"以放置与撤销为例，原型记录了 12 条不同的边，覆盖了模型中的全部 12 条边。",
"如果建图时漏掉了某条需求，边覆盖率仍可能达到 100%。"])
notes(["选它的理由是路径生成有明确的规则，覆盖结果也可以逐条核对。原型使用 Java 版 GraphWalker 4.3.3。","边覆盖率统计模型中经过的不同边数占总边数的比例。真实游戏是否符合预期，要运行测试才能回答。"],"GraphWalker 官方项目 https://graphwalker.github.io/","gw-demo/output/test_plan.md，Summary","gw-demo/src/main/java/edu/ustb/iecoregen/gwdemo/TestPlanGenerator.java，第 45 至 76 行")
title("技术路线：从需求中提取场景，再生成测试路径".replace("：","　"))
table([["阶段","谁来做","这一步产出什么"],["提取业务场景","大语言模型","根据需求和类图，按时间顺序写出操作、条件和预期结果。"],["构建图模型","确定性转换程序","把操作连成路径，在条件处分支，再把分支接回后续流程。"],["生成路径","GraphWalker","按覆盖目标遍历模型，记录每次经过的边。"],["整理测试计划","测试计划生成器","按返回起点的位置切分路径，去重后补上每步的预期结果。"]],126,[198,238,708],74,16)
row("为什么要加一条从终点回到起点的边？",533,true)
row("走完成功分支后，工具可以回到起点继续探索。程序也据此区分两次遍历。",597)
notes(["时序图是中间表示，记录谁在什么条件下做了什么。对于相同的时序图，转换规则会生成相同的图结构。","回到起点只发生在图上，真正运行用例时还要重新准备游戏状态。目前循环只考虑跳过和进入一次。"],"gw-demo/README.md，Pipeline","gw-demo/src/main/java/edu/ustb/iecoregen/gwdemo/GraphWalkerBuilder.java，第 87 至 170 行")
title("同一个场景如何生成两条测试用例？")
row("玩家尝试在第 2 行 B 列放置管道，然后撤销",113,true)
row("两条路径使用同一个目标格。测试前先设置格子的占用状态，并清空放置记录。",168)
table([["测试步骤","用例一　目标格为空","用例二　目标格已占用"],["尝试放置","放置成功，队首管道移入目标格","放置失败，棋盘和队列保持原样"],["检查放置结果","目标格显示刚放入的管道形状","没有新增放置记录，步数不变"],["执行撤销","撤销成功，目标格清空，管道回到队首","撤销失败，棋盘、队列和步数不变"]],253,[180,490,490],71,16)
row("关键前提是撤销时有没有可用的放置记录",563,true)
row("如果此前放置过其他管道，即使本次放置失败，玩家仍可能撤销上一次放置。",618)
notes(["这里选取原型失败分支中的一种情况，即目标格已占用。可以用预置棋盘准备该状态，让历史记录保持为空。","表中写的是期望结果。生成计划后，还需在实际程序中验证这些预期。"],"gw-demo/output/test_plan.md，01_place_and_undo_pipe-01、01_place_and_undo_pipe-02")
list("原型结果与下一步对照实验",[
"原型已从 6 个样例场景生成 15 条测试用例",
"每张图的边覆盖率均为 100%。这些数字只反映模型遍历情况。",
"循环目前只覆盖跳过和执行一次，多次迭代中的错误仍可能遗漏。",
"待验证的问题：先写时序图能否减少建图错误？".replace("待验证的问题：",""),
"A 组由大模型直接生成 GraphWalker 图模型。B 组先生成时序图，再由程序建图。",
"两组使用相同的需求、类图和操作清单，固定模型与设置，各独立生成 5 次。",
"分别检查图结构和业务语义",
"先比较首次生成的图能否加载、能否遍历，再核对遗漏的分支和错误的预期。",
"同时记录每次生成的词元数，比较两种方法的生成成本。"])
notes(["原型汇总来自现有样例，不能用这 15 条用例推断哪种方案更优。","实验拟按每次请求统计首次可用率，同时按同一份需求清单人工核对两组结果。若图能运行却漏掉撤销失败的前提，也要记录。"],"gw-demo/output/test_plan.md，Summary，2 + 2 + 4 + 2 + 2 + 3 = 15","gw-demo/WEB_TEST_PROMPT_PA19_DIRECT_GW.md 与 WEB_TEST_PROMPT_PA19_BLIND.md")
const candidatePath=path.join(dir,'.gw-slides/draft.pptx'),finalPath=path.join(dir,'gw-demo/meeting/从需求到测试计划.pptx');
await(await PresentationFile.exportPptx(p)).save(candidatePath);
const {finalizePresentation}=await import(pathToFileURL(ct+'artifact_tool_utils.mjs'));
async function render(f){let doc=await PresentationFile.importPptx(await FileBlob.load(f));for(let [i,slide] of doc.slides.items.entries()){await fs.writeFile('.gw-slides/'+i+'.png',new Uint8Array(await(await doc.export({slide,format:'png',scale:0.65})).arrayBuffer()))}}
await render(candidatePath)
await finalizePresentation({workspaceDir:dir,candidatePath,finalPath,pythonExecutable:py,integrityValidatorPath:ct+'inspect_presentation_package_integrity.py',layoutValidatorPath:ct+'inspect_presentation_layout_geometry.py',layoutArgs:['--expected-slide-size-emu','12192000,6858000','--validate-bullet-geometry','--cover-role','explicit_hybrid','--allow-cover-table'],coverExhibitRequestQuote:'你只需要学习一下我的 PPT 风格就可以',requiredNativeTableOwnerSlides:[1,4,5],maxTotalSlideCount:6,fontPolicy,verifyArtifactToolImport:true,receiptPath:path.join(dir,'.gw-slides/validation.json')});await render(finalPath)
