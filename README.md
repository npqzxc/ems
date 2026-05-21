# 企业级人员管理系统 (EMS)

## 📖 引言 (Introduction)
这是一套基于现代架构的企业级人员管理系统，包含完整的人员/部门增删改查、Excel导入导出、权限验证功能。本项目严格满足《Github高星项目标准》，实现 **100% 容器化**配置。

## 🛠 技术栈
- **Frontend**: Vue2 + Vue Router + Vuex + Element UI + Vite
- **Backend**: Java 11 + Spring Boot 2.7.x + MyBatis-Plus + Spring Security + JWT
- **Database**: MySQL 8.0 (配置为 utf8mb4 字符集，兼容最新特性)
- **Deployment**: Docker + Docker Compose, Nginx (前端服务器)

## How to Run
1. 确保 Docker 和 Docker Desktop 已启动。
2. 在项目根目录执行以下命令，即可一键全量启动：
   ```bash
   docker compose up --build
   ```
3. 等待所有容器 (`db`, `backend`, `frontend`) 启动完成。

## Services
- **Frontend**: http://localhost:3000
- **Backend Swagger API Docs**: http://localhost:8080/swagger-ui/index.html (包含接口文档)
- **Database**: localhost:3306 (user: `root` / pass: `root`)

## Verification
1. 访问 `http://localhost:3000`，使用内置的测试账号 (`admin` / `123456`) 登录，触发JWT生成过程并成功进入系统主页。
2. 点击侧边栏导航进入「部门管理」，尝试新增一个部门并验证表格与数据库中是否实时出现。
3. 转至「人员管理」模块，点击新增人员，校验表单必填验证，正确填写后提交验证数据库持久化；再次点击修改或删除记录以确保存储更新成功。
4. 在人员列表上方，输入条件利用姓名、部门进行模糊/精确检索并点击查询，核对分页检索与筛选逻辑的正确性。
5. 点击列表上方的“导出”按钮，验证利用 EasyExcel 技术直接获取人员数据集并呈现成 Excel 文件的逻辑交互。
6. 点击“导入”按钮弹窗，测试“下载导入模板”功能并在按规范填报此模板表格后拖拽完成批量数据的新增操作。

## 🧪 测试账号
- Administator: `admin` / `123456`
- Normal User: `user` / `123456`

## 📊 架构设计与核心功能
### 1. 核心架构设计
- **前后端分离**: 完全使用 RESTful API 标准进行通讯，前后端无耦合。后端由 Spring Boot 驱动，前端经 Vite 构建后注入 Nginx。
- **JWT 鉴权**: 无状态 token 基于 Spring Security 控制拦截器，安全且易于扩展。
- **全栈容器化**: `docker-compose.yml` 精确编排，使用 `depends_on` 管理依赖关系，后端链接数据库使用容器名 `db`，真正开箱即用。前端的请求由 Nginx 反向代理至后端，彻底解决开发与生产阶段的跨域问题。

### 2. 数据库设计
我们设计了以下核心表（并在容器启动阶段通过挂载 SQL 自动初始化）：
- `sys_user`: 用户验证表。
- `sys_dept`: 部门基础表。
- `sys_employee`: 员工详细信息表。包含完整的关系外键（`dept_id`）。

### 3. 操作与开发体验 (Vibe Coding)
前后端代码符合严谨的规范。后端分层清晰：`Controller` 层接收与校验请求，`Service` 层封装核心业务与 Excel 相关特性，`Mapper` 层应用 MyBatis-Plus 极简进行持久层交互。前端基于 Vue2 遵循组件化思想并搭配 Vuex 数据状态管理与 Axios 的强格式化错误拦截（包含 Toast 提示等优雅降级体验）。
