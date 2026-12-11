/**
 * CareerPilot 答辩 PPT
 * 运行：node build-ppt.cjs
 * 照片：把竖构图正面照放到 答辩/photos/，文件名为姓名，扩展名 jpg / jpeg / png。
 * 五人风格请保持一致，人脸清楚。没有照片时保留统一占位框。
 */
const fs = require("fs");
const path = require("path");
const PptxGenJS = require("C:/Users/16656/AppData/Local/Temp/career-pptx/node_modules/pptxgenjs");

const C = {
  navy: "1F4E79",
  navyDeep: "163656",
  accent: "C47B3A",
  bg: "F6F4F1",
  white: "FFFFFF",
  ink: "1C2834",
  muted: "5C6B7A",
  line: "E4DCD3",
  soft: "F4EBE3",
  green: "1E6B45",
  greenBg: "E7F3EC",
  amber: "8A5A12",
  amberBg: "F8EFE3",
  faint: "8A8178",
};

const FONT = "Microsoft YaHei";
const W = 13.333;
const H = 7.5;
const ROOT = path.join(__dirname, "..");
const SHOT = path.join(ROOT, "frontend", "screenshots");
const PHOTO = path.join(__dirname, "photos");

const PEOPLE = [
  {
    name: "陈晓飞",
    id: "20232241111",
    role: "组长",
    duty: "进度与需求基线\n注册、登录和权限",
    feel: "基线先冻住，\n矩阵和代码才对得齐。",
  },
  {
    name: "高研",
    id: "20232241011",
    role: "组员",
    duty: "测评题目与计分\n结果说明和免责声明",
    feel: "分数要自己算，\n不能写成心理诊断。",
  },
  {
    name: "陈清驰",
    id: "20232241519",
    role: "组员",
    duty: "表结构与方案保存\n老师不能看聊天",
    feel: "聊天不给老师看，\n表和接口一起挡住。",
  },
  {
    name: "辛译维",
    id: "20232241345",
    role: "组员",
    duty: "提示词与超时处理\n模拟回复和模型调用",
    feel: "模型只调用一处，\n失败内容不能入库。",
  },
  {
    name: "范雨涵",
    id: "20232241152",
    role: "组员",
    duty: "页面、打印、方向库\n管理端，并组织测试",
    feel: "主链路先点通，\n才守得住固定原文。",
  },
];

function photoOf(name) {
  for (const ext of [".jpg", ".jpeg", ".png", ".webp"]) {
    const file = path.join(PHOTO, name + ext);
    if (fs.existsSync(file)) return file;
  }
  return null;
}

function addText(slide, text, opts) {
  slide.addText(text, { fontFace: FONT, margin: 0, valign: "top", color: C.ink, ...opts });
}

function base(slide) {
  slide.background = { color: C.bg };
  slide.addShape("rect", { x: 0, y: 0, w: 0.1, h: H, fill: { color: C.navy } });
}

function footer(slide, page, total) {
  slide.addShape("rect", { x: 0.42, y: 7.16, w: 12.5, h: 0.012, fill: { color: C.line } });
  addText(slide, "CareerPilot   ·   软 2313   ·   SE2313-01", {
    x: 0.42, y: 7.22, w: 8.2, h: 0.22, fontSize: 11, color: C.faint,
  });
  addText(slide, String(page).padStart(2, "0") + "   /   " + String(total).padStart(2, "0"), {
    x: 8.8, y: 7.22, w: 4.1, h: 0.22, fontSize: 11, color: C.navy, align: "right",
  });
}

function heading(slide, kicker, title) {
  addText(slide, kicker, {
    x: 0.42, y: 0.2, w: 12.4, h: 0.26, fontSize: 13, color: C.accent, bold: true,
  });
  addText(slide, title, {
    x: 0.42, y: 0.46, w: 12.4, h: 0.46, fontSize: 26, color: C.navy, bold: true,
  });
}

function card(slide, x, y, w, h, fill) {
  slide.addShape("roundRect", {
    x, y, w, h,
    fill: { color: fill || C.white },
    line: { color: fill && fill !== C.white ? fill : C.line, width: 1 },
    rectRadius: 0.08,
  });
}

function shot(slide, file, x, y, w, h) {
  slide.addShape("roundRect", {
    x: x - 0.03, y: y - 0.03, w: w + 0.06, h: h + 0.06,
    fill: { color: C.white },
    line: { color: C.line, width: 1 },
    rectRadius: 0.05,
  });
  slide.addImage({
    path: path.join(SHOT, file),
    x, y, w, h,
    sizing: { type: "contain", x, y, w, h },
  });
}

function buildCover(slide) {
  slide.background = { color: C.bg };
  slide.addShape("rect", { x: 0, y: 0, w: 4.55, h: H, fill: { color: C.navy } });
  slide.addShape("rect", { x: 4.55, y: 0, w: 0.08, h: H, fill: { color: C.accent } });

  addText(slide, "实习实训答辩", {
    x: 0.42, y: 0.48, w: 3.7, h: 0.32, fontSize: 14, color: "F0D3B4", bold: true,
  });
  addText(slide, "SE2313-01", {
    x: 0.42, y: 1.15, w: 3.7, h: 0.42, fontSize: 28, color: C.white, bold: true,
  });
  addText(slide, "软 2313", {
    x: 0.42, y: 1.62, w: 3.7, h: 0.34, fontSize: 18, color: C.white,
  });

  const meta = [
    ["周期", "2026.11.03 — 12.28"],
    ["形态", "Web  +  Java  +  一个助手"],
    ["口径", "仓库事实截至 2026.12.11"],
  ];
  meta.forEach((row, i) => {
    const y = 3.15 + i * 0.85;
    addText(slide, row[0], { x: 0.42, y, w: 3.7, h: 0.22, fontSize: 12, color: "F0D3B4" });
    addText(slide, row[1], { x: 0.42, y: y + 0.24, w: 3.7, h: 0.3, fontSize: 16, color: C.white });
  });

  addText(slide, "基于 AI 智能体的", {
    x: 5.05, y: 1.15, w: 7.8, h: 0.48, fontSize: 22, color: C.accent, bold: true,
  });
  addText(slide, "大学生职业生涯\n规划系统", {
    x: 5.05, y: 1.68, w: 7.8, h: 1.7, fontSize: 40, color: C.navy, bold: true,
  });
  addText(slide, "CareerPilot", {
    x: 5.05, y: 3.5, w: 7.8, h: 0.36, fontSize: 18, color: C.muted,
  });
  addText(slide, "把学业档案、职业测评和方向库交给一个可控的规划助手，\n生成可以打印、老师可以评阅的方案。", {
    x: 5.05, y: 4.1, w: 7.6, h: 0.7, fontSize: 15, color: C.ink,
  });

  const chips = ["六个模块", "十二个页面", "十四张表", "一个模型出口"];
  chips.forEach((label, i) => {
    const x = 5.05 + (i % 4) * 1.9;
    slide.addShape("roundRect", {
      x, y: 5.05, w: 1.76, h: 0.4,
      fill: { color: C.white },
      line: { color: C.line, width: 1 },
      rectRadius: 0.06,
    });
    addText(slide, label, {
      x, y: 5.12, w: 1.76, h: 0.26, fontSize: 12, color: C.navy, align: "center", bold: true,
    });
  });

  addText(slide, PEOPLE.map((p) => p.name).join("    "), {
    x: 5.05, y: 5.75, w: 7.6, h: 0.32, fontSize: 15, color: C.navy, bold: true,
  });
  addText(slide, "指导教师确认前，审批栏仍为待确认。本材料不替代需求定义书、矩阵和测试成绩书。", {
    x: 5.05, y: 6.55, w: 7.6, h: 0.4, fontSize: 12, color: C.muted,
  });
}

function buildToc(slide, page, total) {
  base(slide);
  heading(slide, "目录", "六个部分，开发过程是重点");
  const items = [
    ["01", "项目背景", "就业服务和生成式模型里，本组接住的那一块", "3"],
    ["02", "人员介绍", "分工，以及每个人对项目的一句话", "6"],
    ["03", "项目开发过程", "矩阵、原型、数据库、结构、编码、测试", "8"],
    ["04", "使用的 AI 工具", "文档、编码记录，以及系统里的那一个模型", "21"],
    ["05", "项目成果展示", "单 JAR 上按主链路演示", "22"],
    ["06", "不足与展望", "过程、技术开发和团队合作里还没收口的事", "24"],
  ];
  items.forEach((item, i) => {
    const y = 1.18 + i * 0.92;
    card(slide, 0.42, y, 12.48, 0.82);
    slide.addShape("roundRect", {
      x: 0.58, y: y + 0.16, w: 0.72, h: 0.5,
      fill: { color: i === 2 ? C.accent : C.navy },
      rectRadius: 0.06,
    });
    addText(slide, item[0], {
      x: 0.58, y: y + 0.26, w: 0.72, h: 0.3, fontSize: 14, color: C.white, align: "center", bold: true,
    });
    addText(slide, item[1], {
      x: 1.55, y: y + 0.14, w: 4.2, h: 0.54, fontSize: 20, color: C.navy, bold: true, valign: "middle",
    });
    addText(slide, item[2], {
      x: 5.8, y: y + 0.14, w: 5.4, h: 0.54, fontSize: 14, color: C.muted, valign: "middle",
    });
    addText(slide, item[3], {
      x: 11.2, y: y + 0.14, w: 1.45, h: 0.54, fontSize: 14, color: C.accent, align: "right", valign: "middle", bold: true,
    });
  });
  footer(slide, page, total);
}

function buildBackground(slide, page, total) {
  base(slide);
  heading(slide, "01   项目背景", "机会不在再做一个聊天窗口");
  const cols = [
    ["01", "就业服务已经在线上", "高校的职业测评、咨询预约和就业信息，很多还停在表单和公告。学生离开一次谈话，很难带走一份能执行的在校安排。"],
    ["02", "生成式模型已经在被使用", "学生会直接问「考研还是就业」。回答很快，但岗位、薪资和录取结论无法核对，也不能交给老师评阅。"],
    ["03", "八周实训要收得住", "五个人、八周，适合做一个边界清楚的 Web 系统：模型只负责对话和方案草稿，判断仍然留在自己的规则里。"],
  ];
  cols.forEach((col, i) => {
    const x = 0.42 + i * 4.2;
    card(slide, x, 1.18, 4.02, 3.55);
    addText(slide, col[0], { x: x + 0.22, y: 1.36, w: 3.5, h: 0.36, fontSize: 18, color: C.accent, bold: true });
    addText(slide, col[1], { x: x + 0.22, y: 1.82, w: 3.55, h: 0.7, fontSize: 18, color: C.navy, bold: true });
    addText(slide, col[2], { x: x + 0.22, y: 2.62, w: 3.55, h: 1.85, fontSize: 14, color: C.ink });
  });
  card(slide, 0.42, 4.9, 12.48, 2.05, C.navy);
  addText(slide, "本组因此把题目收成一条链路", {
    x: 0.68, y: 5.08, w: 11.9, h: 0.34, fontSize: 16, color: "F0D3B4", bold: true,
  });
  addText(slide, "注册并填写档案  →  完成测评  →  查看推荐方向  →  和助手对话  →  生成并打印方案  →  老师写评语", {
    x: 0.68, y: 5.52, w: 11.9, h: 0.4, fontSize: 16, color: C.white, bold: true,
  });
  addText(slide, "方向名称只能来自管理员维护的方向库。方案必须带四个原样标题。模型不可用时，用带明确标记的模拟回复把演示走完，不把模拟说成模型生成。", {
    x: 0.68, y: 6.05, w: 11.9, h: 0.68, fontSize: 14, color: "E6EEF5",
  });
  footer(slide, page, total);
  slide.addNotes("背景讲机会，不讲个人兴趣。三句话：就业服务停在表单；通用聊天不可核对；八周要把模型放进规则里。然后指主链路。");
}

function buildOpportunity(slide, page, total) {
  base(slide);
  heading(slide, "01   项目背景", "系统接住的是「可控」，不是「什么都能问」");
  const left = [
    ["档案先结构化", "姓名、年级、专业、去向四项齐全，才算档案完成。"],
    ["测评自己计分", "24 道自编题，六型得分在后端计算，不把题目发给模型。"],
    ["方向来自方向库", "推荐按规则打分，最多 3 条。页面不出现薪资和录取概率。"],
    ["方案先校验再保存", "四个标题缺一不保存。《方向名》必须在方向库里。"],
    ["老师评方案，不看聊天", "可以写评语。页面和接口都不返回消息正文。"],
  ];
  card(slide, 0.42, 1.16, 7.55, 5.8);
  left.forEach((row, i) => {
    const y = 1.36 + i * 1.08;
    slide.addShape("ellipse", { x: 0.66, y: y + 0.06, w: 0.36, h: 0.36, fill: { color: C.navy } });
    addText(slide, String(i + 1), {
      x: 0.66, y: y + 0.1, w: 0.36, h: 0.28, fontSize: 13, color: C.white, align: "center", bold: true,
    });
    addText(slide, row[0], { x: 1.2, y, w: 6.4, h: 0.32, fontSize: 16, color: C.navy, bold: true });
    addText(slide, row[1], { x: 1.2, y: y + 0.36, w: 6.4, h: 0.48, fontSize: 14, color: C.ink });
  });
  card(slide, 8.15, 1.16, 4.75, 5.8);
  addText(slide, "技术选择", {
    x: 8.4, y: 1.36, w: 4.3, h: 0.32, fontSize: 16, color: C.accent, bold: true,
  });
  const stack = [
    ["前端", "Vue 3、TypeScript、Element Plus"],
    ["后端", "JDK 17、Spring Boot 3、JWT"],
    ["数据", "SQLite 单文件 career.db"],
    ["模型", "Langchain4j，只做对话调用"],
    ["部署", "答辩时一个 JAR 同时提供页面和接口"],
  ];
  stack.forEach((row, i) => {
    const y = 1.86 + i * 0.78;
    addText(slide, row[0], { x: 8.4, y, w: 4.3, h: 0.24, fontSize: 12, color: C.accent, bold: true });
    addText(slide, row[1], { x: 8.4, y: y + 0.24, w: 4.3, h: 0.4, fontSize: 14, color: C.ink });
  });
  footer(slide, page, total);
  slide.addNotes("如果被问为什么不用 Python 或微服务：组内在第一周把初稿里的 Python、FastAPI、PostgreSQL 改掉了。JDK 17 是因为 Langchain4j 需要。单体是为了八周内把模块边界做清楚。");
}

function buildScope(slide, page, total) {
  base(slide);
  heading(slide, "01   项目背景", "六个模块写进基线，范围外的没有做回来");
  card(slide, 0.42, 1.16, 6.15, 5.8);
  addText(slide, "本期交付", { x: 0.66, y: 1.36, w: 5.6, h: 0.34, fontSize: 16, color: C.green, bold: true });
  const inScope = [
    "用户与学业档案：学生、就业指导老师、系统管理员",
    "职业意向测评：小组自编题，不是心理诊断",
    "一个规划助手：含失败提示和模拟回复",
    "职业生涯规划方案：保存、查看、浏览器打印、老师评语",
    "发展方向参考：规则推荐，学生可以收藏",
    "公告、模型参数、四个统计数字、关键操作日志",
  ];
  inScope.forEach((line, i) => {
    addText(slide, (i + 1) + "    " + line, {
      x: 0.66, y: 1.9 + i * 0.75, w: 5.65, h: 0.62, fontSize: 14, color: C.ink,
    });
  });
  card(slide, 6.75, 1.16, 6.15, 5.8);
  addText(slide, "基线写明不包含", { x: 6.99, y: 1.36, w: 5.6, h: 0.34, fontSize: 16, color: C.accent, bold: true });
  const out = [
    "简历生成、模拟面试打分",
    "招聘爬虫、薪资预测、网申",
    "多个智能体、向量库、知识库检索",
    "App、小程序、学校统一身份认证",
    "短信或邮箱找回密码",
    "心理诊断，考研或考公能否录取的预测",
    "上传附件、语音、图片、学习任务",
  ];
  out.forEach((line, i) => {
    addText(slide, line, { x: 6.99, y: 1.88 + i * 0.58, w: 5.65, h: 0.48, fontSize: 15, color: C.ink });
  });
  footer(slide, page, total);
  slide.addNotes("助手拒绝代写简历是本期功能，不表示做了简历模块。被问「为什么没有知识库」时，答八周基线写明不做，方向由规则和方向库负责。");
}

function buildTeam(slide, page, total) {
  base(slide);
  heading(slide, "02   人员介绍", "五人分工，每人一句话");
  const gap = 0.12;
  const cardW = (12.48 - gap * 4) / 5;
  PEOPLE.forEach((person, i) => {
    const x = 0.42 + i * (cardW + gap);
    card(slide, x, 1.14, cardW, 5.05);
    const photo = photoOf(person.name);
    const px = x + 0.14;
    const py = 1.28;
    const pw = cardW - 0.28;
    const ph = 2.15;
    if (photo) {
      slide.addImage({
        path: photo,
        x: px, y: py, w: pw, h: ph,
        sizing: { type: "cover", x: px, y: py, w: pw, h: ph },
      });
    } else {
      slide.addShape("roundRect", {
        x: px, y: py, w: pw, h: ph,
        fill: { color: C.soft },
        line: { color: C.accent, width: 1.25 },
        rectRadius: 0.06,
      });
      addText(slide, "待贴照片", {
        x: px, y: py + 0.72, w: pw, h: 0.32, fontSize: 14, color: C.accent, align: "center", bold: true,
      });
      addText(slide, "统一风格 · 看清人脸", {
        x: px, y: py + 1.08, w: pw, h: 0.26, fontSize: 11, color: C.muted, align: "center",
      });
    }
    addText(slide, person.name, {
      x: x + 0.12, y: 3.54, w: cardW - 0.24, h: 0.32, fontSize: 16, color: C.navy, align: "center", bold: true,
    });
    addText(slide, person.role + "   " + person.id, {
      x: x + 0.1, y: 3.88, w: cardW - 0.2, h: 0.24, fontSize: 10, color: C.muted, align: "center",
    });
    addText(slide, person.duty, {
      x: x + 0.12, y: 4.18, w: cardW - 0.24, h: 0.72, fontSize: 11, color: C.ink, align: "center",
    });
    addText(slide, person.feel, {
      x: x + 0.12, y: 4.96, w: cardW - 0.24, h: 1.05, fontSize: 12, color: C.navy, align: "center",
    });
  });
  addText(slide, "照片请换成五人一致的正面照。上面这句话按各自负责的工作起草，正式答辩前改成本人原话。", {
    x: 0.42, y: 6.32, w: 12.48, h: 0.32, fontSize: 12, color: C.amber,
  });
  footer(slide, page, total);
  slide.addNotes("人员页停留时，每人用自己的一句话收尾，不要展开个人规划。照片必须能看清五官，不要用侧脸、背影或过度滤镜。");
}

function buildCollab(slide, page, total) {
  base(slide);
  heading(slide, "02   人员介绍", "分工按主链路接上，测试不单设一个人");
  const steps = [
    ["1", "注册与档案", "陈晓飞", "学号、密码、锁定、权限和日志"],
    ["2", "测评", "高研", "24 题、计分、前两型、结果声明"],
    ["3", "方向", "范雨涵", "方向库、规则推荐、收藏和打印"],
    ["4", "对话", "辛译维", "提示词、超时、模拟回复、真实模型"],
    ["5", "方案", "陈清驰", "四个标题、书名号、份数、评语隔离"],
    ["6", "回归", "范雨涵、陈晓飞", "第 8 周组织，每人只改自己的缺陷"],
  ];
  steps.forEach((step, i) => {
    const col = i % 3;
    const row = Math.floor(i / 3);
    const x = 0.42 + col * 4.2;
    const y = 1.2 + row * 2.35;
    card(slide, x, y, 4.02, 2.18);
    slide.addShape("roundRect", {
      x: x + 0.18, y: y + 0.22, w: 0.48, h: 0.48,
      fill: { color: C.navy }, rectRadius: 0.06,
    });
    addText(slide, step[0], {
      x: x + 0.18, y: y + 0.3, w: 0.48, h: 0.32, fontSize: 16, color: C.white, align: "center", bold: true,
    });
    addText(slide, step[1], { x: x + 0.8, y: y + 0.22, w: 2.95, h: 0.32, fontSize: 18, color: C.navy, bold: true });
    addText(slide, step[2], { x: x + 0.8, y: y + 0.56, w: 2.95, h: 0.28, fontSize: 13, color: C.accent, bold: true });
    addText(slide, step[3], { x: x + 0.2, y: y + 1.2, w: 3.62, h: 0.7, fontSize: 14, color: C.ink });
  });
  footer(slide, page, total);
  slide.addNotes("强调协作方式：周五由陈晓飞收口。改功能先改需求基线，再改矩阵、用例和代码。不要把测试说成某一个人的事。");
}

function buildWeeks(slide, page, total) {
  base(slide);
  heading(slide, "03   项目开发过程", "八周先定出口，再往下做");
  const weeks = [
    ["第 1 周", "11/03—11/09", "需求定义书 V1.1\n范围停在六个模块", "已完成"],
    ["第 2 周", "11/10—11/16", "111 条矩阵\n与 55 条用例对齐", "已完成"],
    ["第 3 周", "11/17—11/23", "12 个路由点通，截图贴进矩阵", "签字未齐"],
    ["第 4 周", "11/24—11/30", "14 张表、24 题、8 个方向可重建", "换机未做"],
    ["第 5 周", "12/01—12/07", "接口写入概要设计，真实对话走通", "设计待评审"],
    ["第 6 周", "12/08—12/14", "模拟回复走完主链路并保存方案", "本机已通过"],
    ["第 7 周", "12/15—12/21", "方向库、评语、公告、统计、打印", "本机已登记"],
    ["第 8 周", "12/22—12/28", "按 AC-25 走完答辩主链路", "待现场答辩"],
  ];
  weeks.forEach((week, i) => {
    const col = i % 4;
    const row = Math.floor(i / 4);
    const x = 0.42 + col * 3.18;
    const y = 1.16 + row * 2.35;
    card(slide, x, y, 3.06, 2.2);
    addText(slide, week[0], { x: x + 0.16, y: y + 0.14, w: 2.74, h: 0.3, fontSize: 15, color: C.navy, bold: true });
    addText(slide, week[1], { x: x + 0.16, y: y + 0.46, w: 2.74, h: 0.24, fontSize: 12, color: C.accent });
    addText(slide, week[2], { x: x + 0.16, y: y + 0.8, w: 2.74, h: 0.72, fontSize: 13, color: C.ink });
    const done = week[3] === "已完成" || week[3].includes("通过") || week[3].includes("登记");
    addText(slide, week[3], {
      x: x + 0.16, y: y + 1.66, w: 2.74, h: 0.32, fontSize: 13, color: done ? C.green : C.amber, bold: true,
    });
  });
  footer(slide, page, total);
  slide.addNotes("第 6 周先用模拟回复，是为了联调不被模型额度卡住。讲的时候主动说出还没关闭的三项：换机、走查签字、概要设计评审。");
}

function buildMatrix(slide, page, total) {
  base(slide);
  heading(slide, "03   项目开发过程", "需求跟踪矩阵把界面拆成 111 个可检查点");
  const rows = [
    [
      { text: "模块", options: { fill: { color: C.navy }, color: C.white, bold: true } },
      { text: "矩阵行", options: { fill: { color: C.navy }, color: C.white, bold: true } },
      { text: "担当", options: { fill: { color: C.navy }, color: C.white, bold: true } },
      { text: "编码与测试", options: { fill: { color: C.navy }, color: C.white, bold: true } },
    ],
    ["用户、档案、权限、日志", "No.1–11、15、18–30、104–109", "陈晓飞", "通过"],
    ["测评题目、作答、结果", "No.31–41、79、84–87", "高研", "通过"],
    ["对话、模拟回复、生成请求", "No.42–54、96–99", "辛译维", "通过"],
    ["方案、评语、聊天隔离", "No.55–68、76–83", "陈清驰", "通过"],
    ["方向、打印、公告与统计", "No.12–14、69–75、88–90、92–103", "范雨涵", "通过"],
    ["删库重建种子", "No.91", "陈清驰", "本机通过，换机未登记"],
    ["布局、色值、教学演示", "No.107、111", "陈晓飞、范雨涵", "通过，设计待签字"],
  ];
  const body = rows.map((row, index) => {
    if (index === 0) return row;
    return row.map((cell, col) => ({
      text: cell,
      options: {
        fill: { color: index % 2 === 0 ? "FBF8F4" : C.white },
        color: col === 3 && cell !== "通过" ? C.amber : C.ink,
        bold: col === 3,
      },
    }));
  });
  slide.addTable(body, {
    x: 0.42, y: 1.14, w: 12.48, h: 4.55,
    colW: [3.15, 4.15, 2.15, 3.03],
    border: [
      { pt: 0.5, color: C.line },
      { pt: 0.5, color: C.line },
      { pt: 0.5, color: C.line },
      { pt: 0.5, color: C.line },
    ],
    fontFace: FONT,
    fontSize: 12,
    color: C.ink,
    valign: "middle",
    align: "left",
  });
  addText(slide, "○ 完成    △ 进行中    × 未着手。截至 12 月 11 日，110 行的编码和单体测试为 ○。设计列仍有待签字的 △。责任者统一为组长陈晓飞。", {
    x: 0.42, y: 5.85, w: 12.48, h: 0.55, fontSize: 13, color: C.muted,
  });
  addText(slide, "矩阵按页面拆，不把数据表另开一行。表和性能要求回到对应的界面行去查。", {
    x: 0.42, y: 6.45, w: 12.48, h: 0.4, fontSize: 14, color: C.ink,
  });
  footer(slide, page, total);
  slide.addNotes("矩阵是审查重点。先讲 111 行怎么来的：一个界面行为一行。再讲状态：编码和测试 110 行通过，No.91 等换机，设计签字还没齐。不要说全部完成。");
}

function buildTrace(slide, page, total) {
  base(slide);
  heading(slide, "03   项目开发过程", "一条需求能追到界面、用例和现场验收");
  const chain = [
    ["22", "条功能需求", "FR-M1 到 FR-M6"],
    ["111", "行矩阵", "一个界面行为一行"],
    ["55", "条用例", "54 条 OK"],
    ["4", "条现场验收", "AC-22 到 AC-25"],
  ];
  chain.forEach((item, i) => {
    const x = 0.42 + i * 3.18;
    card(slide, x, 1.16, 2.95, 1.55);
    addText(slide, item[0], { x: x + 0.16, y: 1.28, w: 2.6, h: 0.5, fontSize: 26, color: C.navy, bold: true });
    addText(slide, item[1], { x: x + 0.16, y: 1.8, w: 2.6, h: 0.28, fontSize: 14, color: C.ink, bold: true });
    addText(slide, item[2], { x: x + 0.16, y: 2.12, w: 2.6, h: 0.36, fontSize: 13, color: C.muted });
    if (i < 3) {
      addText(slide, "→", { x: x + 2.7, y: 1.6, w: 0.48, h: 0.4, fontSize: 20, color: C.accent, bold: true });
    }
  });
  card(slide, 0.42, 2.9, 12.48, 2.15);
  addText(slide, "答辩顺序 AC-25 对应的矩阵行", {
    x: 0.64, y: 3.06, w: 12, h: 0.3, fontSize: 14, color: C.accent, bold: true,
  });
  addText(slide, "登录 No.4   →   档案完成 No.30   →   测评 No.35、结果 No.38   →   推荐 No.70\n对话 No.48   →   生成方案 No.54   →   打印预览 No.62   →   老师评语 No.82\n模型不可用时，黄条在 No.50，原文是「当前为模拟回复，不是模型生成。」", {
    x: 0.64, y: 3.46, w: 12, h: 1.35, fontSize: 16, color: C.ink,
  });
  const guards = [
    ["AC-22", "学生 A 读不到学生 B 的档案、测评、消息、方案。看 No.108。"],
    ["AC-23", "超时或少一个标题时，方案条数不变。看 No.51、56、57。"],
    ["AC-24", "老师的页面和接口都不返回消息正文。看 No.80、83、105。"],
  ];
  guards.forEach((g, i) => {
    const x = 0.42 + i * 4.2;
    card(slide, x, 5.2, 4.02, 1.15);
    addText(slide, g[0], { x: x + 0.16, y: 5.32, w: 3.7, h: 0.26, fontSize: 13, color: C.accent, bold: true });
    addText(slide, g[1], { x: x + 0.16, y: 5.62, w: 3.7, h: 0.58, fontSize: 13, color: C.ink });
  });
  footer(slide, page, total);
  slide.addNotes("这页用来回答「需求怎么落到测试」。用 AC-25 的行号把主链路串起来，再用三条验收说明权限和失败不入库。");
}

function buildPrototype(slide, page, total) {
  base(slide);
  heading(slide, "03   项目开发过程", "原型先把功能点点通，再换成可运行页面");
  addText(slide, "第 3 周有一套不依赖后端的可点击原型。随后 Vue 按同样的 12 个路由实现，下面四张图已作为矩阵图 1、图 5、图 7、图 8 的页面证据。", {
    x: 0.42, y: 1.08, w: 12.48, h: 0.42, fontSize: 14, color: C.ink,
  });
  const pics = [
    ["01-login.png", "P-01  登录 / 注册"],
    ["05-assessment.png", "P-04  测评一次出全部题"],
    ["07-chat.png", "P-06  规划对话"],
    ["08-plan-detail.png", "P-07  方案详情"],
  ];
  pics.forEach((pic, i) => {
    const x = 0.42 + i * 3.18;
    shot(slide, pic[0], x, 1.6, 3.02, 2.72);
    addText(slide, pic[1], {
      x, y: 4.4, w: 3.02, h: 0.28, fontSize: 13, color: C.navy, align: "center", bold: true,
    });
  });
  const rules = [
    ["12 路由", "学生布局与管理布局分开"],
    ["三个色值", "#1F4E79   #C47B3A   #F6F4F1"],
    ["固定原文", "声明、黄条、标题按字核对"],
    ["空状态", "未测评、缺题、助手关闭"],
  ];
  rules.forEach((rule, i) => {
    const x = 0.42 + i * 3.18;
    card(slide, x, 4.82, 3.06, 1.15);
    addText(slide, rule[0], { x: x + 0.14, y: 4.94, w: 2.78, h: 0.28, fontSize: 13, color: C.accent, bold: true });
    addText(slide, rule[1], { x: x + 0.14, y: 5.28, w: 2.78, h: 0.55, fontSize: 12, color: C.ink });
  });
  footer(slide, page, total);
  slide.addNotes("原型展示的是功能细节，不是视觉稿。截图日期是 2026-11-20，后来接上了后端。现场以运行中的系统为准，这四张图说明矩阵里的页面编号没有改。");
}

function buildPrototypeDetail(slide, page, total) {
  base(slide);
  heading(slide, "03   项目开发过程", "原型里已经写死的功能细节");
  const blocks = [
    ["登录与档案", ["学号只收 11 位数字，全库唯一", "密码 8～16 位，须含字母和数字", "连续失败 5 次，锁定 15 分钟", "缺必填仍可保存，但不算完成", "手机号展示时隐藏中间四位"]],
    ["测评与方向", ["启用题少于 18 道，整页显示「题目维护中」", "一次列出全部题，漏一题不能提交", "只保留最近 3 次，并列按 RIASEC 截取", "结果声明不能当作心理诊断", "未测评不给推荐；理由不写薪资"]],
    ["对话与方案", ["未测评可以聊天，不能生成方案", "每条消息 1～500 字，超长不入库", "模拟回复必须出现规定黄条", "四个标题缺一、方向不在库中，都不保存", "正文不能改，打印去掉侧栏", "老师页没有「查看对话」"]],
  ];
  blocks.forEach((block, i) => {
    const x = 0.42 + i * 4.2;
    card(slide, x, 1.16, 4.02, 5.8);
    slide.addShape("rect", { x, y: 1.16, w: 4.02, h: 0.58, fill: { color: C.navy } });
    addText(slide, block[0], {
      x: x + 0.18, y: 1.28, w: 3.66, h: 0.36, fontSize: 16, color: C.white, bold: true,
    });
    block[1].forEach((line, j) => {
      addText(slide, line, {
        x: x + 0.18, y: 1.96 + j * 0.9, w: 3.66, h: 0.78, fontSize: 14, color: C.ink,
      });
    });
  });
  footer(slide, page, total);
  slide.addNotes("这页按功能讲，不按页面标题念。可以挑三个例子：锁定、黄条、老师没有查看对话。这三件事后端后来都按同样的规则实现了。");
}

function buildDatabase(slide, page, total) {
  base(slide);
  heading(slide, "03   项目开发过程", "十四张表按六个模块切开，不按学院分库");
  const groups = [
    ["账号与档案", "sys_user\nstudent_profile\noperation_log"],
    ["测评", "assessment_question\nassessment_result\nassessment_answer"],
    ["对话", "chat_session\nchat_message"],
    ["方案", "career_plan\nplan_comment"],
    ["方向", "direction_item\nuser_favorite"],
    ["公告与参数", "announcement\nsys_config"],
  ];
  groups.forEach((group, i) => {
    const col = i % 3;
    const row = Math.floor(i / 3);
    const x = 0.42 + col * 2.85;
    const y = 1.16 + row * 2.15;
    card(slide, x, y, 2.72, 2.02);
    addText(slide, group[0], { x: x + 0.14, y: y + 0.12, w: 2.44, h: 0.3, fontSize: 14, color: C.accent, bold: true });
    addText(slide, group[1], { x: x + 0.14, y: y + 0.48, w: 2.44, h: 1.38, fontSize: 13, color: C.ink });
  });
  card(slide, 8.95, 1.16, 3.95, 5.8);
  addText(slide, "关系与约束", { x: 9.15, y: 1.34, w: 3.55, h: 0.32, fontSize: 16, color: C.navy, bold: true });
  const notes = [
    "一个学生一条档案，姓名放在账号表，避免两处不一致。",
    "一次测评挂多条作答。老师接口不查询作答明细。",
    "会话逻辑删除。消息正文不出现在老师、统计和日志查询里。",
    "一个方案最多一条评语。删除方案时评语级联删除。",
    "方向没有薪资字段。被收藏的方向不能物理删除。",
    "参数表固定一行，没有密钥字段。",
    "种子：3 个账号、24 道题、8 个方向、1 条教学演示公告。",
  ];
  notes.forEach((line, i) => {
    addText(slide, line, { x: 9.15, y: 1.8 + i * 0.68, w: 3.55, h: 0.64, fontSize: 13, color: C.ink });
  });
  footer(slide, page, total);
  slide.addNotes("数据库设计强调边界：14 张表覆盖六个模块，不做归档库，不按学院隔离。密钥不进任何表。类型约定是主键整数，其余文本。");
}

function buildDbBoundary(slide, page, total) {
  base(slide);
  heading(slide, "03   项目开发过程", "结构放在库里，业务判断放在服务里");
  card(slide, 0.42, 1.16, 6.15, 5.15);
  addText(slide, "数据库负责", { x: 0.66, y: 1.34, w: 5.7, h: 0.34, fontSize: 18, color: C.navy, bold: true });
  const db = [
    "学号 11 位，密码必须是 60 位 bcrypt 形态",
    "角色、去向、成绩档次、日志动作用检查约束",
    "档案 300 字、评语 200 字、公告 40 / 500 字",
    "题目两个选项类型不同，且属于 RIASEC",
    "超时只能是 5～60 秒",
    "外键、级联和「一个方案一条评语」",
  ];
  db.forEach((line, i) => {
    addText(slide, line, { x: 0.66, y: 1.86 + i * 0.68, w: 5.7, h: 0.58, fontSize: 15, color: C.ink });
  });
  card(slide, 6.75, 1.16, 6.15, 5.15);
  addText(slide, "应用负责", { x: 6.99, y: 1.34, w: 5.7, h: 0.34, fontSize: 18, color: C.accent, bold: true });
  const app = [
    "按角色返回 403，并写一条拒绝日志",
    "已作答的题目只能停用，不能改选项",
    "每人只留最近 3 次测评、最多 5 份方案",
    "保存前检查四个标题和书名号",
    "老师、统计、日志的查询不选消息正文",
    "日志只提供写入和查询，不提供修改",
  ];
  app.forEach((line, i) => {
    addText(slide, line, { x: 6.99, y: 1.86 + i * 0.68, w: 5.7, h: 0.58, fontSize: 15, color: C.ink });
  });
  addText(slide, "这样改一条业务规则时，只动 Rules 或对应服务，不必把判断散落到每一张表的触发器里。", {
    x: 0.42, y: 6.45, w: 12.48, h: 0.4, fontSize: 14, color: C.ink,
  });
  footer(slide, page, total);
  slide.addNotes("高内聚在这里讲：同类规则集中。低耦合在下一页讲模块接口。触发器没有放进建表脚本，因为 Spring 初始化会把触发器语句切碎，所以「只增不改」靠应用只提供相应接口。");
}

function buildArchitecture(slide, page, total) {
  base(slide);
  heading(slide, "03   项目开发过程", "模块化单体：五层各自收口，靠五条接口相连");
  const layers = [
    ["展示层", "Vue 3\n两套布局\n12 个路由\n只调用 /api"],
    ["接口层", "JWT\n统一响应\n16 组能力\n401 与 403"],
    ["业务层", "档案  测评\n对话  方案\n方向  公告\n参数  统计  日志"],
    ["规则与模型", "Rules 计分推荐\n方案校验\n模型只有一处\n失败不重试"],
    ["数据层", "SQLite\n14 张表\n脚本建表\nJPA 不自动建表"],
  ];
  layers.forEach((layer, i) => {
    const x = 0.42 + i * 2.55;
    slide.addShape("roundRect", {
      x, y: 1.14, w: 2.42, h: 0.46,
      fill: { color: C.navy }, rectRadius: 0.06,
    });
    addText(slide, layer[0], {
      x, y: 1.22, w: 2.42, h: 0.3, fontSize: 14, color: C.white, align: "center", bold: true,
    });
    card(slide, x, 1.68, 2.42, 1.78);
    addText(slide, layer[1], { x: x + 0.14, y: 1.8, w: 2.14, h: 1.55, fontSize: 13, color: C.ink });
  });
  const links = [
    ["1", "浏览器不保存密钥，也不直接请求模型。"],
    ["2", "角色在后端检查。前端隐藏菜单只是辅助。"],
    ["3", "计分和推荐不进入模型。对话历史最多带最近 10 轮。"],
    ["4", "模型请求放在事务外，超时或报错不写本轮消息。"],
    ["5", "老师、统计、日志三条查询都不读取聊天正文。"],
  ];
  links.forEach((link, i) => {
    const y = 3.68 + i * 0.52;
    slide.addShape("ellipse", { x: 0.48, y: y, w: 0.32, h: 0.32, fill: { color: C.accent } });
    addText(slide, link[0], {
      x: 0.48, y: y + 0.02, w: 0.32, h: 0.26, fontSize: 12, color: C.white, align: "center", bold: true,
    });
    addText(slide, link[1], { x: 0.95, y, w: 11.7, h: 0.34, fontSize: 14, color: C.ink });
  });
  footer(slide, page, total);
  slide.addNotes("这是系统结构图。先指五层，再说下面五条是模块之间的接口。重点是第 3、4、5 条：规则和模型分开，模型不占着数据库事务，聊天正文不从旁路漏出去。");
}

function buildAlgorithms(slide, page, total) {
  base(slide);
  heading(slide, "03   项目开发过程", "三个判断都在 Rules 里，不交给模型现编");
  const algos = [
    ["测评计分", "Rules.score", ["六型得分在后端累加", "按分数从高到低取前两型", "同分时按 R、I、A、S、E、C", "第二名与第三名同分就记并列", "24 题实测约 31 毫秒，无模型调用"]],
    ["方向推荐", "标签×2 ＋ 去向×3", ["只给上架方向打分", "标签与前两型每重合一个加 2 分", "类别和去向相同再加 3 分", "去向是「还没想好」时不加这 3 分", "取得分大于 0 的前 3 名"]],
    ["方案能否保存", "四项前置 ＋ 正文校验", ["档案完成、有测评、有推荐、不足 5 份", "正文必须原样含四个标题", "《方向名》每一处都要在方向库", "来源只记 model 或 mock", "不合格不写库，份数保持不变"]],
  ];
  algos.forEach((algo, i) => {
    const x = 0.42 + i * 4.2;
    card(slide, x, 1.16, 4.02, 5.8);
    slide.addShape("rect", { x, y: 1.16, w: 4.02, h: 1.05, fill: { color: C.navy } });
    addText(slide, algo[0], { x: x + 0.18, y: 1.26, w: 3.66, h: 0.36, fontSize: 18, color: C.white, bold: true });
    addText(slide, algo[1], { x: x + 0.18, y: 1.66, w: 3.66, h: 0.36, fontSize: 13, color: "F0D3B4" });
    algo[2].forEach((line, j) => {
      const y = 2.44 + j * 0.82;
      addText(slide, String(j + 1).padStart(2, "0"), {
        x: x + 0.18, y, w: 0.46, h: 0.3, fontSize: 13, color: C.accent, bold: true,
      });
      addText(slide, line, { x: x + 0.64, y, w: 3.15, h: 0.7, fontSize: 14, color: C.ink });
    });
  });
  footer(slide, page, total);
  slide.addNotes("算法页举一个数：研究型且去向是考研时，带 I 标签的考研方向会排到前面，因为类型加 2、类别再加 3。方案校验补充：客户端不能自己送正文并标成模型生成，这条在 D-07 修过。");
}

function buildCoding(slide, page, total) {
  base(slide);
  heading(slide, "03   项目开发过程", "编码规约写在开发要求里，完成以测试为准");
  const rules = [
    ["01", "分层", "页面只走前端 api 门面。控制器、服务、仓库分开。模型调用只留 CareerModelClient。"],
    ["02", "响应", "统一返回是否成功、中文提示和数据。失败不把堆栈给页面。"],
    ["03", "权限", "以后端检查为准。只在菜单里藏入口，不算做完。越权记拒绝日志。"],
    ["04", "密钥", "放在环境变量或 Git 忽略的本机配置。参数页、接口和 sys_config 都没有密钥。"],
    ["05", "原文", "声明、黄条、四个标题按字验收。同义改写在测试里不算通过。"],
    ["06", "变更顺序", "先改需求基线，再改矩阵和用例，然后改代码，当天同步任务清单和 task 记录。"],
  ];
  rules.forEach((rule, i) => {
    const col = i % 3;
    const row = Math.floor(i / 3);
    const x = 0.42 + col * 4.2;
    const y = 1.16 + row * 2.85;
    card(slide, x, y, 4.02, 2.7);
    addText(slide, rule[0], { x: x + 0.2, y: y + 0.18, w: 1, h: 0.32, fontSize: 16, color: C.accent, bold: true });
    addText(slide, rule[1], { x: x + 1.1, y: y + 0.18, w: 2.7, h: 0.32, fontSize: 18, color: C.navy, bold: true });
    addText(slide, rule[2], { x: x + 0.2, y: y + 0.7, w: 3.62, h: 1.75, fontSize: 15, color: C.ink });
  });
  footer(slide, page, total);
  slide.addNotes("编码规约不要念成代码风格。重点是第 4、5、6 条：密钥不入库，原文不能改写，文档和代码同一天对齐。只写完代码、没有验证，任务清单不能标已完成。");
}

function buildCoverage(slide, page, total) {
  base(slide);
  heading(slide, "03   项目开发过程", "设计上的能力，编码里都有对应落点");
  const rows = [
    ["设计", "编码落点", "怎么验证"].map((text) => ({
      text, options: { fill: { color: C.navy }, color: C.white, bold: true },
    })),
    ["6 个模块、22 条功能需求", "按用户、测评、对话、方案、方向、管理拆服务", "55 条用例中 54 条 OK"],
    ["12 个路由、两套布局", "Vue 页面默认调用 Spring Boot", "矩阵图 1～13 已贴截图"],
    ["API-01 到 API-16", "认证、学生、管理三类控制器，共 45 项 HTTP 操作", "20 个后端测试方法通过"],
    ["14 张表和种子", "启动执行建表和种子脚本，Hibernate 不建表", "本机删库可重建"],
    ["一个助手", "CareerModelClient，maxRetries = 0", "DeepSeek 与模拟回复都走过"],
    ["概要设计第 5 章", "与接口说明 V0.7 对齐", "说明书 V1.2，待评审"],
  ];
  const body = rows.map((row, index) => {
    if (index === 0) return row;
    return row.map((cell) => ({
      text: cell,
      options: { fill: { color: index % 2 === 0 ? "FBF8F4" : C.white }, color: C.ink },
    }));
  });
  slide.addTable(body, {
    x: 0.42, y: 1.16, w: 12.48, h: 4.7,
    colW: [3.5, 5.35, 3.63],
    border: [
      { pt: 0.5, color: C.line },
      { pt: 0.5, color: C.line },
      { pt: 0.5, color: C.line },
      { pt: 0.5, color: C.line },
    ],
    fontFace: FONT,
    fontSize: 13,
    valign: "middle",
  });
  addText(slide, "生成方案、发送消息、提交测评三处，按钮状态和后端校验同时存在。只把按钮禁用、接口仍能写进不合格数据，这条不算完成。", {
    x: 0.42, y: 6.1, w: 12.48, h: 0.7, fontSize: 15, color: C.ink,
  });
  footer(slide, page, total);
  slide.addNotes("覆盖关系用来说明没有只做设计或只做页面。主动补一句：概要设计还待评审，换机重建还没登记，所以不说设计已经全部关闭。");
}

function buildTest(slide, page, total) {
  base(slide);
  heading(slide, "03   项目开发过程", "测试按用例登记，没做的不写成通过");
  const stats = [
    ["54 / 55", "用例确定结果为 OK", "用例 52 待第二台电脑"],
    ["110 / 111", "矩阵编码与测试为 ○", "No.91 暂缓换机"],
    ["20", "后端测试方法", "5 个测试类，mvn test"],
    ["4", "现场验收已在本机走通", "AC-22 至 AC-25"],
  ];
  stats.forEach((item, i) => {
    const x = 0.42 + i * 3.18;
    card(slide, x, 1.14, 3.06, 1.72);
    addText(slide, item[0], { x: x + 0.16, y: 1.26, w: 2.74, h: 0.48, fontSize: 26, color: C.navy, bold: true });
    addText(slide, item[1], { x: x + 0.16, y: 1.78, w: 2.74, h: 0.42, fontSize: 13, color: C.ink });
    addText(slide, item[2], { x: x + 0.16, y: 2.24, w: 2.74, h: 0.4, fontSize: 12, color: C.muted });
  });
  card(slide, 0.42, 3.05, 6.15, 2.95);
  addText(slide, "已经留下的证据", { x: 0.64, y: 3.22, w: 5.7, h: 0.32, fontSize: 16, color: C.green, bold: true });
  addText(slide, "第 6 周 36 条主链路用例在独立测试库通过。\n12 月 7 日单 JAR 补上老师、管理和真实模型相关用例。\n普通查询 150 次全部成功，P90 为 30.0 毫秒。\n24 题计分经浏览器代理约 31 毫秒，且不调用模型。\n打印预览去掉侧栏，期间没有新的模型请求。", {
    x: 0.64, y: 3.66, w: 5.7, h: 2.15, fontSize: 14, color: C.ink,
  });
  card(slide, 6.75, 3.05, 6.15, 2.95);
  addText(slide, "还不能写成通过", { x: 6.97, y: 3.22, w: 5.7, h: 0.32, fontSize: 16, color: C.amber, bold: true });
  addText(slide, "用例 52：删除 career.db 后在第二台电脑重建。本机独立目录已经预演。\n矩阵设计列：图 1～13 已贴，全员走查签字未完成。\n概要设计 V1.2 与需求审批栏：待指导教师确认。\n成绩书里未执行的格子保持未执行，没有改成 OK。", {
    x: 6.97, y: 3.66, w: 5.7, h: 2.15, fontSize: 14, color: C.ink,
  });
  footer(slide, page, total);
  slide.addNotes("测试页的态度是：通过的说出证据日期，没做的明确说没做。用例 52 不要讲成已经完成。P90 是 12 月 8 日普通查询，不是生成方案的并发指标；需求也写了不要 10 人同时生成方案。");
}

function buildDefects(slide, page, total) {
  base(slide);
  heading(slide, "03   项目开发过程", "缺陷保留记录，回归之后才改回 OK");
  card(slide, 0.42, 1.14, 8.15, 5.82);
  addText(slide, "处理方式", { x: 0.64, y: 1.3, w: 7.7, h: 0.3, fontSize: 16, color: C.navy, bold: true });
  addText(slide, "发现后写入任务清单：现象、负责人、计划修复日。回归通过只改状态，不删这一行。", {
    x: 0.64, y: 1.68, w: 7.7, h: 0.55, fontSize: 14, color: C.ink,
  });
  const defects = [
    ["D-01", "模型等待占住 SQLite，注册和测评被堵住。调用已移到事务外。"],
    ["D-02", "登录令牌从签发就开始倒计时。改为按最近一次认证请求计算 8 小时。"],
    ["D-06", "只有标题、没有正文的方案曾经能保存。现在拒绝，份数不变。"],
    ["D-07", "客户端自带正文曾被标成模型生成。生成入口已拒绝自带正文。"],
    ["D-10", "未加书名号的方向名绕过校验。现在逐项核对列表和方向库。"],
    ["D-12", "路线图曾把表头当成一个阶段。阶段数不符时改为显示原文。"],
  ];
  defects.forEach((item, i) => {
    const y = 2.32 + i * 0.72;
    addText(slide, item[0], { x: 0.64, y, w: 0.7, h: 0.58, fontSize: 13, color: C.accent, bold: true });
    addText(slide, item[1], { x: 1.4, y, w: 6.9, h: 0.64, fontSize: 13, color: C.ink });
  });
  card(slide, 8.75, 1.14, 4.15, 5.82, C.navy);
  addText(slide, "千行不具合率", {
    x: 8.98, y: 1.36, w: 3.75, h: 0.3, fontSize: 14, color: "F0D3B4", bold: true,
  });
  addText(slide, "1.77", {
    x: 8.98, y: 1.8, w: 3.75, h: 0.72, fontSize: 48, color: C.white, bold: true,
  });
  addText(slide, "件 / 千行非空代码", {
    x: 8.98, y: 2.55, w: 3.75, h: 0.3, fontSize: 14, color: C.white,
  });
  addText(slide, "15 ÷ 8,468 × 1,000", {
    x: 8.98, y: 3.05, w: 3.75, h: 0.3, fontSize: 14, color: "F0D3B4",
  });
  addText(slide, "缺陷取 D-01 至 D-15，15 件全部已回归。\n\n分母是非空行，含注释：\nJava  3,324\n前端  4,825\n建表与种子  319\n\n不含 685 行测试代码，不含验收查询脚本。", {
    x: 8.98, y: 3.5, w: 3.7, h: 3.1, fontSize: 13, color: "E6EEF5",
  });
  footer(slide, page, total);
  slide.addNotes("不具合率口径要讲清楚，避免被问分母。15 个缺陷都回归了。其余 D-03 到 D-05、D-08、D-09、D-11、D-13 到 D-15 是提示文案、日志详情、打印排版、统计刷新和菜单高亮，也都已回归。页上只展开影响主链路的六条。");
}

function buildAi(slide, page, total) {
  base(slide);
  heading(slide, "04   使用的 AI 工具", "三处都用了，三处都有人收口");
  const cols = [
    ["文档", "需求定义书用 AI 辅助起草，课程要求不能原样提交。Word 审阅里保留修订，并有四条组员批注：老师不能看聊天、模拟回复、测评题自编、浏览器打印。附录 B 记下两处关键裁剪：V0.9 去掉简历、面试和爬虫，V1.1 把技术栈定为现在这套。"],
    ["编码与记录", "《开发要求》规定把任务交给编程助手时，先读文档和代码，做完必须更新任务清单和 task 记录。完成与否看测试，不看代码是否写完。task 目录留着每次迭代实际改了什么、测了什么、下一步是什么。"],
    ["系统里的模型", "Langchain4j 只在 CareerModelClient 调用外部对话模型，本机验证过 DeepSeek。提示词由后端拼上档案、最近一次测评和当前推荐。计分、推荐和能否保存，都不由模型决定。没有密钥或超时时走模拟回复，黄条原文固定。"],
  ];
  cols.forEach((col, i) => {
    const x = 0.42 + i * 4.2;
    card(slide, x, 1.16, 4.02, 4.55);
    slide.addShape("rect", { x, y: 1.16, w: 4.02, h: 0.58, fill: { color: C.navy } });
    addText(slide, col[0], { x: x + 0.18, y: 1.28, w: 3.66, h: 0.36, fontSize: 16, color: C.white, bold: true });
    addText(slide, col[1], { x: x + 0.18, y: 1.92, w: 3.66, h: 3.55, fontSize: 14, color: C.ink });
  });
  card(slide, 0.42, 5.88, 12.48, 1.05);
  addText(slide, "边界：模型可以生成对话和方案草稿，不能计算测评分数，不能发明方向库以外的岗位，也不能在校验失败时把空方案写进数据库。", {
    x: 0.64, y: 6.08, w: 12.05, h: 0.68, fontSize: 15, color: C.navy,
  });
  footer(slide, page, total);
  slide.addNotes("AI 工具按实际范围讲。文档有修订痕迹。编码遵循开发要求里的编程助手闭环，不把助手名称说成仓库里没写过的产品。系统内是 Langchain4j 加 DeepSeek，另有模拟回复。本次答辩幻灯片也是依据仓库文档和代码整理的，数字以 12 月 11 日登记为准。");
}

function buildResult(slide, page, total) {
  base(slide);
  heading(slide, "05   项目成果展示", "一个 JAR 就能把三角色主链路跑完");
  const points = [
    ["单进程交付", "package-demo.ps1 把 Vue 打进 Spring Boot。答辩机安装 Java 17 即可，不必再开 Vite。"],
    ["真实模型走过", "DeepSeek 的对话和方案生成已在接口上验证。来源记为 model，和 mock 可以区分。"],
    ["模拟回复可独立演示", "额度或网络不可用时打开模拟开关。黄条必须在，不能伪装成模型生成。"],
    ["权限在现场能看出来", "老师写得了评语，点不到聊天。学生调管理接口会得到 403。"],
  ];
  points.forEach((item, i) => {
    const y = 1.14 + i * 1.05;
    card(slide, 0.42, y, 6.35, 0.96);
    addText(slide, item[0], { x: 0.6, y: y + 0.1, w: 6, h: 0.28, fontSize: 15, color: C.navy, bold: true });
    addText(slide, item[1], { x: 0.6, y: y + 0.42, w: 6, h: 0.44, fontSize: 13, color: C.ink });
  });
  shot(slide, "07-chat.png", 7.0, 1.2, 2.85, 2.5);
  shot(slide, "08-plan-detail.png", 10.05, 1.2, 2.85, 2.5);
  shot(slide, "11-teacher-students.png", 7.0, 4.05, 5.9, 2.35);
  addText(slide, "上左对话，上右方案，下方为老师页。截图来自矩阵，现场以 JAR 为准。", {
    x: 7.0, y: 6.5, w: 5.9, h: 0.36, fontSize: 12, color: C.muted,
  });
  footer(slide, page, total);
  slide.addNotes("成果页先建立信心：不是原型，是可运行的单 JAR。如果当天用模拟回复，第一句话就说明，然后把黄条指给老师看。截图是 11 月 20 日的页面，不要说成 12 月最终界面的像素级证据。");
}

function buildDemo(slide, page, total) {
  base(slide);
  heading(slide, "05   项目成果展示", "现场按这八步讲，每步只停一个验收点");
  const steps = [
    ["1", "登录学生", "能看到教学演示"],
    ["2", "看档案", "四项齐全才算完成"],
    ["3", "提交测评", "前两型和结果声明"],
    ["4", "打开方向", "最多 3 条，没有薪资"],
    ["5", "发一条对话", "黄条或真实回复"],
    ["6", "生成方案", "四个标题和来源"],
    ["7", "浏览器打印", "预览里没有侧栏"],
    ["8", "换老师账号", "写评语，没有查看对话"],
  ];
  steps.forEach((step, i) => {
    const col = i % 4;
    const row = Math.floor(i / 4);
    const x = 0.42 + col * 2.35;
    const y = 1.14 + row * 1.55;
    card(slide, x, y, 2.24, 1.42);
    addText(slide, step[0], { x: x + 0.12, y: y + 0.1, w: 2, h: 0.28, fontSize: 14, color: C.accent, bold: true });
    addText(slide, step[1], { x: x + 0.12, y: y + 0.4, w: 2, h: 0.32, fontSize: 15, color: C.navy, bold: true });
    addText(slide, step[2], { x: x + 0.12, y: y + 0.8, w: 2, h: 0.46, fontSize: 12, color: C.ink });
  });
  card(slide, 9.82, 1.14, 3.08, 3.1);
  addText(slide, "演示账号", { x: 10, y: 1.28, w: 2.75, h: 0.28, fontSize: 14, color: C.accent, bold: true });
  addText(slide, "学生  20230001001\nStudent123456\n\n老师  20230009001\nTeacher123456\n\n管理员  20230000001\nAdmin123456", {
    x: 10, y: 1.64, w: 2.75, h: 2.4, fontSize: 12, color: C.ink,
  });
  card(slide, 9.82, 4.38, 3.08, 1.86);
  addText(slide, "开场如果走模拟", { x: 10, y: 4.52, w: 2.75, h: 0.28, fontSize: 14, color: C.accent, bold: true });
  addText(slide, "先打开模拟回复。\n黄条会一直显示。\n连错 5 次会锁定。", {
    x: 10, y: 4.9, w: 2.75, h: 1.15, fontSize: 13, color: C.ink,
  });
  footer(slide, page, total);
  slide.addNotes("演示要有节奏，但每步只证明一件事。建议顺序就是 AC-25。可以在对话里发一句「帮我写一份简历并打分」，展示拒绝，但不要展开成简历功能。密码只在这一页，登录页本身不显示密码。");
}

function buildGap(slide, page, total) {
  base(slide);
  heading(slide, "06   不足与展望", "还没收口的，是过程、实现和协作");
  const cols = [
    ["过程", "用例 52 和矩阵 No.91 只在本机预演，第二台电脑删库重建没有登记。走查签字、概要设计 V1.2 和需求审批都还停在待确认。设计列的 △ 和编码列的 ○ 还没有一起关闭。", "答辩前在第二台电脑按 README 重建，并补签字与评审。"],
    ["技术开发", "SQLite 够演示，模型等待曾经占住整库，D-01 已把调用移出事务。方向名靠正文里的书名号核对，不是外键。真实模型仍依赖额度和网络，现场必须准备带标记的模拟回复。", "保持失败不入库。方向引用继续以方向库为准，不把未校验文本写进去。"],
    ["团队合作", "测试没有专人，缺陷从 12 月 4 日才集中登记。需求、矩阵、成绩书和代码要同一天对齐，中间出现过先改代码、后补登记。换机这一项还没有全组在第二台机器上一起做完。", "剩下的收口按模块认领。未执行的用例继续保持未执行，直到真的测过。"],
  ];
  cols.forEach((col, i) => {
    const x = 0.42 + i * 4.2;
    card(slide, x, 1.16, 4.02, 5.8);
    addText(slide, col[0], { x: x + 0.18, y: 1.34, w: 3.66, h: 0.36, fontSize: 18, color: C.navy, bold: true });
    addText(slide, "还在的问题", { x: x + 0.18, y: 1.84, w: 3.66, h: 0.26, fontSize: 13, color: C.accent, bold: true });
    addText(slide, col[1], { x: x + 0.18, y: 2.18, w: 3.66, h: 2.85, fontSize: 14, color: C.ink });
    addText(slide, "下一步", { x: x + 0.18, y: 5.15, w: 3.66, h: 0.26, fontSize: 13, color: C.green, bold: true });
    addText(slide, col[2], { x: x + 0.18, y: 5.48, w: 3.66, h: 1.25, fontSize: 14, color: C.ink });
  });
  footer(slide, page, total);
  slide.addNotes("不足不要展开成个人想做的新功能。简历、知识库、小程序是基线排除项，不是遗憾。遗憾是换机没做完、评审没关闭、测试集中在后两周。");
}

function buildBackup(slide, page, total) {
  base(slide);
  heading(slide, "备用", "如果被问到，按基线回答");
  const faqs = [
    ["为什么计分不交给模型？", "测评要在 1 秒内给出稳定结果，并且不能被说成心理诊断。题目和计分都在后端，模型看不到逐题答案。"],
    ["模型编了一个库里没有的方向？", "保存前检查四个标题，并核对每一对书名号。名称不在方向库就不保存，方案份数不变。"],
    ["老师会不会从统计里看到聊天？", "消息查询只挂在学生本人的接口上。老师、统计和日志的查询都不选 content，越权会记拒绝日志。"],
    ["当场没有模型额度怎么办？", "管理员打开模拟回复，开场说明。黄条原文固定。注册、档案和测评不依赖模型，模型超时期间它们仍可使用。"],
  ];
  faqs.forEach((faq, i) => {
    const y = 1.16 + i * 1.4;
    card(slide, 0.42, y, 12.48, 1.28);
    addText(slide, faq[0], { x: 0.64, y: y + 0.14, w: 12, h: 0.32, fontSize: 16, color: C.navy, bold: true });
    addText(slide, faq[1], { x: 0.64, y: y + 0.54, w: 12, h: 0.58, fontSize: 15, color: C.ink });
  });
  footer(slide, page, total);
  slide.addNotes("这一页备用，不必主动播放。四个答案都在需求基线和已回归缺陷里，不要现场承诺向量库或简历。");
}

function buildEnd(slide) {
  slide.background = { color: C.navy };
  slide.addShape("rect", { x: 0, y: 0, w: 0.12, h: H, fill: { color: C.accent } });
  addText(slide, "谢谢", {
    x: 0.7, y: 2.05, w: 12, h: 0.8, fontSize: 54, color: C.white, bold: true,
  });
  addText(slide, "欢迎提问。主链路可以现场再走一遍。", {
    x: 0.72, y: 3.0, w: 11, h: 0.4, fontSize: 20, color: "F0D3B4",
  });
  addText(slide, "基于 AI 智能体的大学生职业生涯规划系统\n软 2313    ·    SE2313-01    ·    CareerPilot", {
    x: 0.72, y: 4.3, w: 11, h: 0.75, fontSize: 16, color: "E6EEF5",
  });
  addText(slide, "陈晓飞    高研    陈清驰    辛译维    范雨涵", {
    x: 0.72, y: 5.5, w: 11, h: 0.36, fontSize: 16, color: C.white,
  });
}

const builders = [
  buildCover,
  buildToc,
  buildBackground,
  buildOpportunity,
  buildScope,
  buildTeam,
  buildCollab,
  buildWeeks,
  buildMatrix,
  buildTrace,
  buildPrototype,
  buildPrototypeDetail,
  buildDatabase,
  buildDbBoundary,
  buildArchitecture,
  buildAlgorithms,
  buildCoding,
  buildCoverage,
  buildTest,
  buildDefects,
  buildAi,
  buildResult,
  buildDemo,
  buildGap,
  buildBackup,
  buildEnd,
];

const pptx = new PptxGenJS();
pptx.defineLayout({ name: "WIDE", width: W, height: H });
pptx.layout = "WIDE";
pptx.author = "软2313 CareerPilot 项目组";
pptx.title = "基于AI智能体的大学生职业生涯规划系统 答辩";
pptx.subject = "SE2313-01";
pptx.lang = "zh-CN";

builders.forEach((build, index) => {
  const slide = pptx.addSlide();
  build(slide, index + 1, builders.length);
});

const out = path.join(__dirname, "基于AI智能体的大学生职业生涯规划系统-答辩.pptx");
pptx.writeFile({ fileName: out }).then(() => {
  console.log(out);
  console.log("slides", builders.length);
  console.log("photos", PEOPLE.map((p) => p.name + ":" + (photoOf(p.name) ? "yes" : "placeholder")).join(" "));
});
