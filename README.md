# CareerPilot

基于 AI 智能体的大学生职业生涯规划系统。项目编号 SE2313-01，班级软 2313，周期 2026-11-03 至 2026-12-28。

当前仓库有实训文档、页面原型（`prototype/`）、数据库设计（`文档/04-数据库设计/`）、Vue 3 前端（`frontend/`，默认调用 Spring Boot，支持独立假数据走查）、接口说明（`文档/05-接口设计/`）和 Spring Boot 后端（`backend/`）。运行时 `career.db` 在后端工作目录生成，不提交。后端从环境变量 `CAREERPILOT_API_KEY` 或 Git 忽略的本机配置文件读取模型密钥。

## 项目选题

基于AI智能体的大学生职业生涯规划系统。

选题纸上少写了一个“的”，正文统一用“基于AI智能体的大学生职业生涯规划系统”。

项目是 Web 前后端加 AI 应用，分成两块：

- Web 前端页面
- Java + AI 应用开发的后端工程

## 技术栈

下午组内把初稿里的 Python、FastAPI、PostgreSQL 改掉了，现在按下面执行。

| 部分  | 选型                                                                                                   | 说明                                  |
| --- | ---------------------------------------------------------------------------------------------------- | ----------------------------------- |
| 前端  | Vue 3 + Vue Router + Axios + Element Plus                                                            | 只调后端接口，浏览器不直接请求大模型                  |
| 后端  | JDK 17 + Spring Boot 3                                                                               | 登录用 JWT。选 JDK 17 是因为 Langchain4j 需要 |
| 数据库 | SQLite，文件名 `career.db`                                                                               | 不单独安装数据库。删掉文件后重启应能重建表和种子数据          |
| AI  | Langchain4j                                                                                          | 只做对话调用。不做向量库，不做知识库检索                |
| 仓库  | [https://github.com/FFForeverCode/CareerPilot.git](https://github.com/FFForeverCode/CareerPilot.git) | 模型密钥保存在仓库跟踪范围之外 |

开发时 Vue 开发服务器代理到 Spring Boot。答辩时先构建前端，再由 Spring Boot 托管页面和 `career.db`。

开发按 `文档/01-需求定义/需求定义书-开发周期节奏.md` 执行。

技术架构设计

本系统采用前后端分离的模块化单体架构，主要由前端展示层、后端业务层、AI应用层、数据访问层及外部大模型服务组成。

1. 前端展示层

前端采用 Vue 3 框架，使用 TypeScript 进行开发，结合 Vite 构建工具、Element Plus UI 组件库、Vue Router 路由管理、Pinia 状态管理及 Axios 网络请求库，实现用户登录、学业档案、职业测评、方向参考、规划对话和方案等页面。

2. 后端业务层

后端采用 Java 语言和 Spring Boot 框架进行开发，使用 Spring Web MVC 提供 RESTful API 接口，按照 Controller、Service、Repository 分层组织业务代码。

后端实现用户与学业档案、职业测评、规划助手、规划方案、发展方向，以及公告、参数和统计六个模块。登录会话在认证请求后续期，连续 8 小时空闲、退出或后端重启后须重新登录。

3. AI应用层

AI 应用层通过 Langchain4j 调用一个对话模型。后端组装档案、最近测评、方向推荐和对话历史，提供规划对话与方案生成。

测评计分和方向推荐由后端规则计算。生成的方案经过标题和方向名称校验后保存。模型不可用时可以切换模拟回复。

4. 数据访问层

系统采用 SQLite 数据库保存用户信息、学业档案、职业测评、方向库、规划方案与其他业务记录。后端采用 Spring Data JPA 实现数据访问与实体管理，满足实训项目的数据持久化需求。

5. 外部模型服务

系统通过后端统一调用外部大语言模型服务，完成自然语言理解、职业分析及规划生成。模型接口地址、API Key 和相关参数通过配置文件或环境变量进行管理，避免敏感信息暴露在前端及代码仓库中。

6. 系统部署

系统采用单体应用部署方式，前端 Vue 项目构建为静态资源，后端 Spring Boot 项目打包为可执行 JAR 文件，SQLite 作为本地业务数据库。系统通过 HTTP 接口完成前后端通信，并通过后端统一管理大模型调用及业务数据访问。

本系统不采用微服务架构，优先保证系统结构清晰、模块职责明确、开发过程可控和八周实训周期内的交付能力。

## 项目成员

班级均为软 2313。

| 姓名  | 学号          | 角色  | 主要负责                          |
| --- | ----------- | --- | ----------------------------- |
| 陈晓飞 | 20232241111 | 组长  | 进度、需求基线、注册登录和权限、答辩材料          |
| 高研  | 20232241011 | 组员  | 测评题目、计分、结果说明和免责声明             |
| 陈清驰 | 20232241519 | 组员  | SQLite 表结构、方案保存、老师不能看聊天记录     |
| 辛译维 | 20232241345 | 组员  | Langchain4j、提示词、超时和模拟回复       |
| 范雨涵 | 20232241152 | 组员  | Vue 页面、打印样式、方向库和管理端，第 8 周组织测试 |

测试不单设一个人。第 8 周由范雨涵和陈晓飞组织，大家一起改问题。

## 本期做什么

主链路是：注册并填写档案 → 完成测评 → 查看推荐方向 → 和助手对话 → 生成并打印方案。老师可以看方案并写评语。

系统只有一个对话助手。回答时带上该生档案和最近一次测评。方案必须包含四个标题：【当前情况】【可选方向】【在校安排】【待确认问题】。方向名称只能来自管理员维护的方向库。

六个模块：

1. 用户与学业档案：学生、就业指导老师、系统管理员
2. 职业意向测评：小组自编题目，不是心理诊断
3. 职业规划智能体：Langchain4j 单助手，含失败提示和模拟回复
4. 职业生涯规划方案：保存、查看、浏览器打印、老师评语
5. 发展方向参考：规则推荐，不由模型现编岗位和薪资
6. 公告、参数与统计：统计只看人数和份数，不能点进某一次聊天

## 本期不做什么

八周、5 个人，下面这些写进了“不包含”，后面不要自行加回基线：

- 简历生成、模拟面试打分、招聘网站爬虫和薪资预测
- 多个智能体互相调用，以及向量知识库
- App 和小程序
- 学校统一身份认证、短信和邮箱找回密码
- 心理诊断，以及考研、考公能否录取的预测
- 上传附件、语音和图片

模型没有额度或答辩当天超时，用模拟回复走完演示。模拟回复必须有明显标记，不能伪装成模型生成。

## 八周安排

| 周次    | 时间          | 主要工作                      |
| ----- | ----------- | ------------------------- |
| 第 1 周 | 11/03—11/09 | 需求定义书 V1.1                |
| 第 2 周 | 11/10—11/16 | 按老师意见改完并冻结基线              |
| 第 3 周 | 11/17—11/23 | Vue 页面原型，12 个路由走通主链路      |
| 第 4 周 | 11/24—11/30 | ER 图和 SQLite 初始化          |
| 第 5 周 | 12/01—12/07 | 接口说明，Langchain4j 接通一个模型   |
| 第 6 周 | 12/08—12/14 | 注册、档案、测评、对话、保存方案；对话先用模拟回复 |
| 第 7 周 | 12/15—12/21 | 接真实模型，补方向库、评语、公告、统计和打印    |
| 第 8 周 | 12/22—12/28 | 按验收项测试、修问题、准备答辩           |

第 6 周先用模拟回复，是为了前端联调不被模型额度卡住。

## 文档目录

| 目录             | 内容                                     |
| -------------- | -------------------------------------- |
| `文档/01-需求定义`   | 需求定义书 Word、开发用基线、项目说明，以及生成 Word 的脚本    |
| `文档/02-需求跟踪矩阵` | 设计用需求跟踪矩阵和说明                           |
| `文档/03-测试成绩书`  | 单体测试成绩书。Excel 记录 OK / NG，Markdown 便于阅读 |
| `文档/04-数据库设计` | 数据库设计说明、建表脚本、种子脚本和验收查询 |
| `文档/05-接口设计` | 前后端接口能力合同（Markdown） |
| `文档/06-概要设计` | CareerPilot 概要设计说明书（Word），第 5 章为接口设计 |
| `frontend/` | Vue 3 前端，默认经 `/api` 调用 Spring Boot |
| `backend/` | JDK 17 + Spring Boot 3 后端。启动时建表并写入种子 |
| `文档/模版`        | 课程下发的需求定义书、需求跟踪矩阵和测试成绩书模版              |

## 根目录文件

| 文件或目录 | 用途 |
| --- | --- |
| `任务清单.md` | 全局实现进度清单。按周任务、功能子项、RTM 行和测试用例跟踪状态，五人分工也在这里 |
| `开发要求.md` | 交给 AI Agent 的持续迭代开发规范。每次开发前把它连同任务说明一起发给 Agent |
| `task/` | 每次开发的记录，命名为 `YYYY-MM-DD-开发主题.md`。第一次开发时创建 |

## 开发流程

每次开发按 `开发要求.md` 的闭环执行：阅读文档，检查代码，对照任务清单，确定目标，实现功能，测试验证，更新 `任务清单.md`，更新上一份 Task 记录，在 `task/` 新建本次记录。代码、任务清单和开发记录三者必须一致。

开发、联调和测试以 `文档/01-需求定义/需求定义书-开发周期节奏.md` 为准。课程提交仍用同目录的 Word。改功能先改需求基线，再改矩阵、测试用例和代码。

## 运行与演示

页面默认调用 Spring Boot，再由后端读写 SQLite。独立的假数据走查通过 `VITE_API_MODE=mock` 启用。现场答辩使用单 JAR，点击顺序写在第 5 节后面的「现场展示操作流程」。开发联调用第 1～3 节。两套账号的学号相同，密码不同，演示时按下表选用。

| 角色 | 学号 | 假数据模式密码 | Spring Boot 密码 |
| --- | --- | --- | --- |
| 管理员 | 20230000001 | Adm123456 | Admin123456 |
| 老师 | 20230009001 | Tea123456 | Teacher123456 |
| 学生 | 20230001001 | Stu123456 | Student123456 |

连续输错 5 次会锁定 15 分钟。演示时直接使用上表密码。

### 环境

| 部分 | 要求 |
| --- | --- |
| 页面 | Node.js 20.19+（20.x）或 22.12 及以上 |
| 后端 | JDK 17、Maven 3.9。`JAVA_HOME` 指向 JDK 17 |
| 数据库 | 不单独安装。运行时在后端启动目录生成 `career.db` |
| 模型 | 可选。环境变量 `CAREERPILOT_API_KEY`。不设置时用模拟回复演示 |

PowerShell 若提示禁止运行脚本，用 `npm.cmd`，不要用 `npm`。

### 1. 前后端联调演示

先在 `backend` 目录启动 Spring Boot，另开终端在 `frontend` 目录启动 Vite。

```powershell
# 后端终端
cd backend
mvn spring-boot:run
```

```powershell
# 前端终端
cd frontend
npm.cmd ci
npm.cmd run dev
```

打开 `http://127.0.0.1:5173`，使用上表 Spring Boot 账号登录。管理员进入 `/admin/ops?tab=config` 打开并保存「模拟回复开关」。退出后注册新学生或用种子学生登录，完成档案、测评、推荐、对话和方案。对话页面应显示模拟回复黄条，方案详情刷新后仍可打开。老师可用学号查学生并写评语。这条路径要同时开两个终端。现场讲解用第 5 节的单 JAR 和「现场展示操作流程」。

### 2. 独立假数据走查

这条路径适合复现第 3 周页面走查和截图。在一个独立的开发终端启动。

```powershell
cd frontend
npm.cmd ci
$env:VITE_API_MODE = 'mock'
npm.cmd run dev
```

浏览器打开 http://127.0.0.1:5173 。

1. 打开 http://127.0.0.1:5173/login?demo=admin ，进入「参数」，地址是 `/admin/ops?tab=config`。打开「模拟回复」并保存。参数页没有密钥输入框。
2. 退出后打开 http://127.0.0.1:5173/login?demo=student 。
3. 首页查看教学演示公告。
4. 打开「档案」。演示学生的姓名、年级、专业、去向已经齐全。
5. 打开「测评」提交一次，在结果页查看前两型和免责声明。
6. 打开「方向」，查看推荐理由。页面不出现薪资。
7. 打开「对话」，发送一条规划问题。回复上方应出现黄条「当前为模拟回复，不是模型生成。」
8. 在对话页生成方案，打开方案详情。正文含【当前情况】【可选方向】【在校安排】【待确认问题】。用浏览器打印，预览时不出现侧栏。
9. 退出后打开 http://127.0.0.1:5173/login?demo=teacher ，再打开 http://127.0.0.1:5173/teacher/students?studentId=1 。可以查看方案并写评语，页面上没有「查看对话」。
10. 再用管理员打开「统计」，确认四个数字卡片。

更细的勾选表在 `frontend/tools/walkthrough-checklist.md`。截图对照在 `frontend/screenshots/README.md`。

### 3. 后端接口演示

另开一个终端，在 `backend` 目录启动。数据库文件生成在这个目录，不要在仓库根目录启动。

```powershell
cd backend
mvn test
mvn spring-boot:run
```

`mvn test` 通过后再启动。服务地址是 http://localhost:8080 。若这个端口已被占用，启动时加上参数 `--server.port=18080`，并把下面地址里的 `8080` 改成同一端口。启动日志出现后，再开一个 PowerShell 做下面的请求。

先用管理员登录，打开模拟回复，并查看统计：

```powershell
$admin = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/login -ContentType "application/json; charset=utf-8" -Body '{"studentNo":"20230000001","password":"Admin123456"}'
$adminHeaders = @{ Authorization = "Bearer $($admin.data.token)" }
Invoke-RestMethod -Uri http://localhost:8080/api/admin/stats -Headers $adminHeaders
$config = '{"apiUrl":"https://api.example.com/v1/chat","modelName":"demo-chat-model","timeoutSeconds":30,"assistantOn":true,"mockOn":true,"disclaimer":"内容仅供规划参考，不代表学校官方意见。"}'
Invoke-RestMethod -Method Put -Uri http://localhost:8080/api/admin/config -Headers $adminHeaders -ContentType "application/json; charset=utf-8" -Body ([System.Text.Encoding]::UTF8.GetBytes($config))
```

刚建好的库在这一步应看到：学生 1、档案完成 1、已测评 0、方案 0。参数返回体里没有密钥字段。`mockOn` 应为 `true`。

再用学生走主链路。种子里的学生档案已经完成，还没有测评记录，所以要先提交 24 题，再对话和生成方案。下面把 24 题都选 A，只为演示计分和推荐：

```powershell
$student = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/login -ContentType "application/json; charset=utf-8" -Body '{"studentNo":"20230001001","password":"Student123456"}'
$studentHeaders = @{ Authorization = "Bearer $($student.data.token)" }
Invoke-RestMethod -Uri http://localhost:8080/api/profile -Headers $studentHeaders
$picks = @{}
1..24 | ForEach-Object { $picks["$_"] = "A" }
$submit = @{ answers = $picks } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/assessment/submit -Headers $studentHeaders -ContentType "application/json; charset=utf-8" -Body ([System.Text.Encoding]::UTF8.GetBytes($submit))
Invoke-RestMethod -Uri http://localhost:8080/api/directions/recommend -Headers $studentHeaders
$session = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/chat/sessions -Headers $studentHeaders -ContentType "application/json; charset=utf-8" -Body ([System.Text.Encoding]::UTF8.GetBytes('{"title":"演示对话"}'))
$message = '{"content":"我想了解考研和在校安排。"}'
$reply = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/chat/sessions/$($session.data.id)/messages" -Headers $studentHeaders -ContentType "application/json; charset=utf-8" -Body ([System.Text.Encoding]::UTF8.GetBytes($message))
$reply.data.mock
$reply.data.mockBanner
$plan = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/plans -Headers $studentHeaders -ContentType "application/json; charset=utf-8" -Body "{}"
$detail = Invoke-RestMethod -Uri "http://localhost:8080/api/plans/$($plan.data.id)" -Headers $studentHeaders
$detail.data.content
```

预期：档案里的 `phoneMasked` 为 `138****1234`；推荐方向包含「计算机升学」「软件开发」「先补基础」；`mock` 为 `true`，黄条原文是「当前为模拟回复，不是模型生成。」；随后查询到的方案正文包含四个规定标题。生成接口本身只返回方案编号和来源 `mock`。

老师查看该学生的方案。种子学生的用户编号是 3：

```powershell
$teacher = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/login -ContentType "application/json; charset=utf-8" -Body '{"studentNo":"20230009001","password":"Teacher123456"}'
$teacherHeaders = @{ Authorization = "Bearer $($teacher.data.token)" }
Invoke-RestMethod -Uri "http://localhost:8080/api/teacher/students/3/plans" -Headers $teacherHeaders
$comment = '{"content":"建议把专业课复习计划写具体。","confirm":false}'
Invoke-RestMethod -Method Put -Uri "http://localhost:8080/api/plans/$($plan.data.id)/comment" -Headers $teacherHeaders -ContentType "application/json; charset=utf-8" -Body ([System.Text.Encoding]::UTF8.GetBytes($comment))
```

老师请求学生对话接口会得到 403。学生请求 `/api/admin/stats` 也会得到 403。

### 4. 删库重建

停掉后端进程，在 `backend` 目录删除 `career.db`、`career.db-wal`、`career.db-shm`，再执行 `mvn spring-boot:run`。启动后应重新出现 14 张表、24 道题、8 个方向、教学演示公告和上表三个后端账号。模拟回复会恢复为关闭，演示对话前需要再打开一次。含真实对话的数据库文件不要提交。

### 5. 打包和运行答辩版

在仓库根目录执行。构建机使用 Node.js、Maven 和 JDK 17。答辩机运行成品只需 Java 17，无需启动 Vite。

```powershell
.\package-demo.ps1
```

将 `backend/target/careerpilot-backend-0.1.0.jar` 复制到答辩目录，在该目录用 Java 17 启动：

```powershell
& "$env:JAVA_HOME\bin\java.exe" -jar .\careerpilot-backend-0.1.0.jar
```

打开 http://127.0.0.1:8080 。Vue 页面与 `/api` 共用该端口，`career.db` 生成在启动命令所在的目录。答辩页没有「体验账号登录」按钮，三个角色都在同一登录框输入学号和密码。进场后的点击顺序见下一节。需要换机重建时，在独立演示目录停止 JAR、移除该目录的 `career.db`、`career.db-wal`、`career.db-shm`，然后从同一目录重启。重启后模拟回复恢复为关闭，要按下一节重新打开。

### 现场展示操作流程

答辩只开一个浏览器窗口，地址是 http://127.0.0.1:8080 ，建议全屏、缩放 100%。主链路大约 8 分钟，顺序固定为：登录、核对档案、完成测评、查看推荐、模拟对话、生成方案、打印预览、老师写评语。种子学生是张小明，学号 `20230001001`，档案四项已经齐全，还没有测评记录。

#### 进场前

观众进场前做完这四步，现场就从学生登录开始讲。

1. 在独立目录启动 JAR，日志出现后再开浏览器。
2. 用管理员 `20230000001` / `Admin123456` 登录。左侧进入「公告与参数」，打开「模型参数」。助手开关保持「开启」，模拟回复开关选「开启」，点「保存参数」。这一页没有密钥输入框。
3. 点右上角「退出登录」。
4. 用学生账号登录一次再退出，确认账号没有被锁定。现场直接使用上表密码。连续输错 5 次会锁定 15 分钟。

若张小明已经有测评、已保存方案少于 5 份，可以从「方向与收藏」接着讲，不必重做 24 题。方案已经有 5 份时，「生成方案」不可用，先在「我的方案」删掉一份；或者停掉 JAR，删掉该目录的数据库文件后从同一目录重启，再重复上面的管理员步骤。

#### 讲解顺序

| 步 | 谁来点 | 页面操作 | 讲的时候指给老师看 |
| --- | --- | --- | --- |
| 1 | 学生 | 学号 `20230001001`，密码 `Student123456`，点「登录」。登录页标题是「学生登录」，老师和管理员也从这里进入。 | 首页公告标题含「教学演示」。页面有「内容仅供规划参考，不代表学校官方意见。」 |
| 2 | 学生 | 打开「学业档案」。核对姓名张小明、年级大三、专业软件工程、去向考研，再点一次保存。 | 档案已完成。手机号显示为 `138****1234`，看不到完整号码。 |
| 3 | 学生 | 打开「测评」。24 题都选每题的第一个选项，再点「提交答卷」。答完前不要离开这个页面。 | 进入结果页。声明原文是「本结果只反映本次作答倾向，不能作为心理诊断、保研或录用依据。」计分在本地完成。 |
| 4 | 学生 | 打开「方向与收藏」。 | 推荐里能看到「计算机升学」「软件开发」「先补基础」。理由使用规则模板。页面不出现薪资和录取概率。可对上架方向点一次收藏，再点一次取消。 |
| 5 | 学生 | 打开「规划对话」。标题留空，点「新建会话」。输入「我想了解考研和在校安排。」点「发送」。 | 黄条原文是「当前为模拟回复，不是模型生成。」顶部声明仍是「内容仅供规划参考，不代表学校官方意见。」输入框旁显示「前置条件已满足，可生成方案」。 |
| 6 | 学生 | 点橙色「生成方案」。到「我的方案」打开刚生成的那一份。 | 来源为「模拟回复」。正文含【当前情况】【可选方向】【在校安排】【待确认问题】。详情能看到「教学演示」和同一句免责声明。页面上没有改正文的入口。 |
| 7 | 学生 | 在方案详情点「打印」。看完预览后关闭打印窗口。 | 预览保留四个标题、生成时间和免责声明，没有左侧菜单和按钮。这一步只使用当前详情，不再请求模型。 |
| 8 | 老师 | 退出后用 `20230009001` / `Teacher123456` 登录。在「学生方案」查询「张小明」或学号，点「打开」。评语填写「建议把专业课复习计划写具体。」点「保存到方案 #编号」。 | 页面只显示最近一次测评的类型和六个得分，并写明不提供逐题答案和对话记录。菜单里没有查看对话。 |
| 9 | 学生 | 退出后再次用张小明登录，打开同一份方案详情。 | 能看到老师刚保存的评语和时间。 |

时间有余时，再用管理员打开「统计与日志」，切到「统计」。四个数字分别是注册学生数、档案完成数、测评人数、方案份数。注册数旁边注明含停用。这一页没有查看对话，也没有导出。

#### 现场卡住时

- 「生成方案」是灰色：看旁边「生成方案还缺」写的是档案、测评、推荐还是份数，补上那一项再生成。
- 对话页整页是「助手维护中」：用管理员把助手开关打开并保存，学生重新进入「规划对话」。
- 发送后只有中文失败提示、没有新的助手回复：输入框里的字还在。用管理员打开模拟回复并保存，学生回到该会话再发送一次。
- 看不到黄条：模拟回复仍是关闭。若已经配置密钥并且关闭了模拟回复，回复和方案来源会显示「模型生成」，可以按真实模型把后面的打印和评语讲完。
- 打印对话框挡住页面：取消即可，方案仍在详情里。

现场保持模拟回复开启，不要改接口地址，不要删库，也不要连续输错密码。学生若要求代写简历或打分，助手会说明做不到，页面不会出现完整简历和分数。

### 6. 改用真实模型

如果已在 `backend/config/application.properties` 配置 `CAREERPILOT_API_KEY`，从 `backend` 目录启动后端即可自动读取。该本机配置文件由 Git 忽略，答辩 JAR 也不会打包它。同名环境变量优先于本机配置。

换机或临时运行时，可在仓库根目录打开 PowerShell，通过隐藏输入设置当前终端的密钥，再启动后端。

```powershell
cd backend
$env:CAREERPILOT_API_KEY = [System.Net.NetworkCredential]::new('', (Read-Host 'DeepSeek API Key' -AsSecureString)).Password
mvn spring-boot:run
```

用管理员登录，进入「模型参数」，将接口地址设为 `https://api.deepseek.com`，模型名设为 `deepseek-flash`，超时设为 `60` 秒。开启助手、关闭模拟回复并保存。学生侧仍按「现场展示操作流程」从档案、测评、推荐走到对话和方案，发送后页面没有模拟回复黄条，方案详情来源显示「模型生成」。接口地址和模型名可参考 [DeepSeek API 文档](https://api-docs.deepseek.com/)。

密钥只由后端进程读取。没有密钥且模拟回复关闭时，这一条对话不会入库，注册、档案和测评仍可使用。可选环境变量 `CAREERPILOT_JWT_SECRET` 用于签发登录令牌，留空时使用开发默认值。

## 当前进度

| 项 | 状态 | 位置 |
| --- | --- | --- |
| 页面原型 | 已完成（2026-11-11） | `prototype/` |
| 数据库设计 | 已完成（2026-11-12），本机 SQLite 建库与验收查询验证通过 | `文档/04-数据库设计/` |
| Vue 3 前端 | 进行中（2026-11-20）：12 路由假数据可点；全量 API 门面；矩阵图 1～13 已嵌入 Vue 截图，走查签字待完成 | `frontend/`、`frontend/screenshots/` |
| 接口说明 | V0.7（明确方案方向列表校验） | `文档/05-接口设计/接口说明.md` |
| 概要设计 | V1.2 第 5 章已对齐接口 V0.7，覆盖 45 项 HTTP 操作。待评审 | [概要设计说明书](文档/06-概要设计/基于AI智能体的大学生职业生涯规划系统_概要设计说明书.docx) |
| 需求跟踪矩阵 | 110 / 111 项编码与测试登记通过。No.91 待换机，PD 待组内评审 | [验收与交付记录](task/2026-12-11-RTM逐项验收与交付.md) |
| Spring Boot 工程 | API-01～16 已实现，20 项自动化测试通过。模型报错和超时已用本地服务回归，DeepSeek 真实对话与方案生成已在单 JAR 上通过接口验证 | `backend/` |
| 答辩单 JAR | Vue 与 API 同进程运行，本机打包通过 | `package-demo.ps1` |
| 运行时 `career.db` | 启动时按脚本生成，删掉后重启会重建 | 进程工作目录 `career.db` |
| 前端接真实接口 | 进行中（2026-12-04）：第 6 周学生主流程及 36 条用例本机通过，成绩书已登记，组内确认待完成 | `frontend/src/api` |

启动命令、两套演示账号和逐步点击、接口请求见上文「运行与演示」。

## 仓库

[https://github.com/FFForeverCode/CareerPilot.git](https://github.com/FFForeverCode/CareerPilot.git)

