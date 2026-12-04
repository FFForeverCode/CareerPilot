# CareerPilot 前端（Vue 3）

对应任务清单 ENG-01 / ENG-10。12 个路由默认连接 Spring Boot。第 3 周的独立假数据走查模式沿用 `prototype/` 的规则。

## 技术栈

Vue 3 + TypeScript + Vite + Vue Router + Pinia + Axios + Element Plus

## 启动

需要 Node.js 20.19+（20.x）或 22.12 及以上。先按根 README 在另一个终端启动 Spring Boot。

```powershell
cd frontend
npm.cmd ci
npm.cmd run dev
```

浏览器打开终端提示的本地地址（默认 http://127.0.0.1:5173）。

```powershell
npm.cmd run build    # 生产构建
npm.cmd run preview  # 预览构建产物
```

第 3 周走查勾选：`tools/walkthrough-checklist.md`。矩阵截图素材：`screenshots/`（见该目录 README）。

开发代理把 `/api` 转到 `http://localhost:8080`。页面统一经 `src/api` 门面调用，登录使用后端的 JWT，刷新时通过 `/api/auth/me` 恢复用户信息。

## 演示账号与假数据走查

默认模式使用根 README 里的 Spring Boot 账号。先用管理员在 `/admin/ops?tab=config` 打开模拟回复，再用学生账号走主流程。

复现第 3 周截图时，在独立终端启用假数据模式。

```powershell
$env:VITE_API_MODE = 'mock'
npm.cmd run dev
```

假数据模式保留快捷登录。

- `/login?demo=student`
- `/login?demo=teacher`
- `/login?demo=admin`
- 老师打开某生：`/teacher/students?studentId=1`

| 角色 | 学号 | 密码 |
| --- | --- | --- |
| 学生 | 20230001001 | Stu123456 |
| 老师 | 20230009001 | Tea123456 |
| 管理员 | 20230000001 | Adm123456 |

主链路演示前，请先用管理员打开「模拟回复开关」并保存，再回学生端对话与生成方案。

## 路由

| 路径 | 页面 |
| --- | --- |
| `/login`、`/login/register` | P-01 |
| `/home` | P-02 |
| `/profile` | P-03 |
| `/assessment` | P-04 |
| `/assessment/result` | P-05 |
| `/chat` | P-06 |
| `/plans/:id` | P-07 |
| `/plans` | P-08 |
| `/directions` | P-09 |
| `/teacher/students` | P-10 |
| `/admin/library` | P-11 |
| `/admin/ops` | P-12 |

## 目录要点

```text
src/layouts/          学生布局 / 管理布局
src/views/            12 个页面
src/mock/             假数据与业务规则（对齐 prototype）
src/api/client.ts     Axios 请求与 Bearer 认证
src/assets/styles/    视觉基线（主色 #1F4E79 等）
```

接口能力合同见仓库 `文档/05-接口设计/接口说明.md`。
