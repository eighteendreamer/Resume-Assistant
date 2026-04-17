# Resume-Assistant

毕业设计助手是一个面向高校毕业设计全过程管理的多端项目，围绕“学生执行、教师指导、过程留痕、文档评阅、模板分发”这条主线搭建。仓库当前包含：

- 学生端微信小程序
- 教师端 Web 后台
- Spring Boot 后端服务
- MySQL 初始化脚本
- 一个可选的 Python AI 文档处理原型服务

项目目标是把毕业设计从启动、选题、任务书、文献综述、开题、论文撰写，到结题验收、评阅、答辩、综合评分、材料归档、总结评优等阶段统一到一套系统中管理。

## 项目概览

### 系统角色

- 学生：查看个人阶段进度、任务清单、附件模板、过程性评价，提交阶段文档。
- 教师：查看名下学生、维护学生信息、上传阶段模板、评阅学生过程文档。
- 管理员：当前通过教师表中的 `ADMIN` 角色进行演示数据支持，后续可继续扩展为独立后台角色。
    
### 当前仓库包含的核心能力

- 12 个毕业设计阶段的阶段化管理
- 阶段任务清单与用户任务完成状态记录
- 阶段模板文件上传、删除、查询
- 学生过程性文档上传
- 基于 MinIO 的文件存储
- 教师对过程文档的打分与评语回写
- 学生端查看进度、附件、阶段反馈
- 教师端仪表盘、学生管理、模板附件、过程评阅
- 预留 AI 文档评价接口，并提供独立 Python 原型目录

## 仓库结构

```text
Resume-Assistant/
├─ database/                    # 数据库脚本
│  └─ documentai.sql
├─ Server/                      # Spring Boot 后端
│  ├─ pom.xml
│  └─ src/main/
├─ teacher-web/                 # 教师端 Web
│  ├─ package.json
│  └─ src/
├─ uni-app/                     # 学生端微信小程序工程
│  ├─ package.json
│  └─ miniprogram/
├─ agentProject/                # 可选的 AI 文档分析原型服务（Python/Flask）
└─ README.md
```

## 技术架构

### 后端

- Java 17
- Spring Boot 4.0.3
- MyBatis-Plus 3.5.12
- MySQL 8.0
- MinIO 8.5.7
- SpringDoc OpenAPI / Swagger UI
- JWT 依赖已接入，当前仓库内仍以基础登录流程为主

### 教师端 Web

- Vite 6
- Vue 3
- Naive UI
- Pinia
- Vue Router
- ECharts
- TypeScript

### 学生端

- 微信小程序工程
- TypeScript
- Skyline 渲染器配置
- 自定义页面与组件目录

### AI 原型服务

- Python
- Flask
- Flask-CORS
- 向量检索与多模态分析原型代码

## 系统架构关系

```text
学生端微信小程序 ─┐
                  ├──> Spring Boot 后端 ───> MySQL
教师端 Web 后台 ──┘            │
                               ├──> MinIO
                               └──> AI 评价服务（可选）
```

## 主要业务模块

### 1. 学生端微信小程序

学生端位于 [uni-app](G:/Code/Java/Resume-Assistant/uni-app) 与 [miniprogram](G:/Code/Java/Resume-Assistant/uni-app/miniprogram) 目录，重点面向学生的毕业设计执行过程。

#### 当前页面

- `pages/index/index`：首页，总体进度、阶段导航、当前阶段摘要
- `pages/stage/stage`：阶段进度页，查看各阶段完成情况
- `pages/profile/profile`：个人中心
- `pages/ai/ai`：AI 相关页面入口
- `pages/logs/logs`：日志/示例页面

#### 学生端典型能力

- 查询个人信息
- 查询全部阶段
- 查询个人阶段进度
- 查看阶段模板附件
- 上传阶段性文档
- 查看 AI 或教师评语

### 2. 教师端 Web 后台

教师端位于 [teacher-web](G:/Code/Java/Resume-Assistant/teacher-web)，是本仓库最新补齐的老师端管理界面。

#### 当前页面

- `LoginView.vue`：教师登录
- `DashboardView.vue`：仪表盘总览
- `StudentsView.vue`：学生管理
- `TemplatesView.vue`：模板附件管理
- `ReviewsView.vue`：过程文档评阅

#### 当前能力

- 教师登录
- 查看本人指导学生列表
- 查看学生阶段进度与平均成绩
- 新增、编辑、删除学生
- 上传、筛选、删除阶段模板
- 查看学生提交的过程性文档
- 为过程性文档填写分数与评语

### 3. Spring Boot 后端

后端位于 [Server](G:/Code/Java/Resume-Assistant/Server)，负责统一提供 REST API、数据落库、文件存储、教师端与学生端联调支持。

#### 当前控制器

- `HelloController`
- `UserController`
- `StageController`
- `TaskController`
- `AttachmentController`
- `UserStageController`
- `UserTaskController`
- `TeacherController`

#### 后端当前职责

- 用户、阶段、任务、附件的基础 CRUD
- 用户阶段数据聚合
- 用户任务完成状态更新
- 文件上传到 MinIO
- 学生上传文档后写入阶段记录
- 调用 AI 评价接口
- 教师端聚合查询和管理操作

### 4. AI 文档处理原型服务

`agentProject` 是仓库内的独立 Python 原型目录，不是教师端和学生端启动的必需条件，但它对应了后端的 AI 评价能力扩展方向。

当前目录体现的方向包括：

- 文档上传与处理
- 向量检索
- 文档问答
- OCR / 语音 / 视频等多模态分析尝试

后端默认 AI 地址配置为：

```yaml
ai:
  evaluation:
    url: http://127.0.0.1:5000/api/evaluate/paper
```

如果你要联调 AI 批阅流程，需要根据 [agentProject/app.py](G:/Code/Java/Resume-Assistant/agentProject/app.py) 和其路由实现补齐 Python 服务。

## 数据库设计概览

数据库脚本位于 [documentai.sql](G:/Code/Java/Resume-Assistant/database/documentai.sql)。

### 核心表

- `user`：学生用户信息
- `stage`：毕业设计阶段
- `task`：阶段任务
- `attachment`：模板文件与学生提交文档
- `user_stage`：学生阶段成绩、反馈、文件路径
- `user_task`：学生任务完成状态
- `teacher`：教师账号信息
- `teacher_student`：教师与学生关系

### 阶段设计

系统预置了 12 个阶段，覆盖毕业设计常见全流程：

1. 启动阶段
2. 选题阶段
3. 任务书阶段
4. 文献综述阶段
5. 开题阶段
6. 论文撰写阶段
7. 结题验收阶段
8. 评阅阶段
9. 答辩阶段
10. 综合评分阶段
11. 材料归档阶段
12. 总结评优阶段

### 附件分类

当前 `attachment` 已扩展为两类：

- `TEMPLATE`：教师或管理员上传的阶段模板
- `SUBMISSION`：学生上传的过程性文档

同时支持记录：

- 学生归属 `user_id`
- 教师评分 `review_score`
- 教师评语 `review_comment`
- 评阅时间 `review_time`

## 教师端接口概览

教师端接口统一由 [TeacherController.java](G:/Code/Java/Resume-Assistant/Server/src/main/java/cn/pantoria/server/Controller/TeacherController.java) 提供。

### 已实现能力

- `POST /teacher/login`
  - 教师登录
- `GET /teacher/dashboard/{teacherId}`
  - 教师总览数据
- `GET /teacher/{teacherId}/students`
  - 查询名下学生
- `GET /teacher/{teacherId}/students/{studentId}`
  - 查询学生详情
- `POST /teacher/students`
  - 新增学生
- `PUT /teacher/students/{studentId}`
  - 修改学生
- `DELETE /teacher/{teacherId}/students/{studentId}`
  - 删除学生
- `GET /teacher/{teacherId}/templates`
  - 查询模板附件
- `POST /teacher/templates/upload`
  - 上传模板
- `DELETE /teacher/{teacherId}/templates/{attachmentId}`
  - 删除模板
- `GET /teacher/{teacherId}/reviews`
  - 查询过程性文档评阅列表
- `POST /teacher/reviews`
  - 教师评分与评语提交

## 学生端接口概览

与学生端最相关的接口主要集中在 [StageController.java](G:/Code/Java/Resume-Assistant/Server/src/main/java/cn/pantoria/server/Controller/StageController.java) 与用户/任务相关控制器中。

### 典型接口

- `GET /stage/list`
- `GET /stage/get/{id}`
- `GET /stage/getStage?userId=...`
- `POST /stage/upload`
- `POST /stage/evaluate`
- `POST /stage/updateCompleted`
- `GET /user/get/{id}`
- `GET /userStage/listByUser/{userId}`
- `GET /userTask/listByUser/{userId}`

## 开发环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- MinIO
- Node.js 18+（建议）
- 微信开发者工具
- 可选：Python 3.10+（用于 `agentProject`）

## 本地启动说明

### 1. 初始化数据库

> 注意：`documentai.sql` 中包含 `DROP TABLE IF EXISTS`，导入前请确认目标库可以被重建。

```bash
mysql -h localhost -P 3307 -u root -p < database/documentai.sql
```

默认数据库名为 `documentai`。

### 2. 配置后端

后端配置文件位于 [application.yml](G:/Code/Java/Resume-Assistant/Server/src/main/resources/application.yml)。

当前关键配置包括：

- 后端端口：`8032`
- 数据库：`jdbc:mysql://localhost:3307/documentai`
- MinIO：`http://localhost:9000`
- Swagger：`/swagger-ui.html`
- AI 评价服务：`http://127.0.0.1:5000/api/evaluate/paper`

### 3. 启动后端

```bash
cd Server
mvn spring-boot:run
```

或：

```bash
cd Server
mvn -q -DskipTests compile
```

后端默认地址：

- `http://localhost:8032`

Swagger 地址：

- `http://localhost:8032/swagger-ui.html`

### 4. 启动教师端 Web

```bash
cd teacher-web
npm install
npm run dev
```

教师端默认地址：

- `http://localhost:5173`

Vite 开发代理已配置：

- `/teacher` -> `http://127.0.0.1:8032`
- `/stage` -> `http://127.0.0.1:8032`

### 5. 启动学生端小程序

推荐直接使用微信开发者工具导入小程序工程目录。

可优先尝试导入：

- [uni-app/miniprogram](G:/Code/Java/Resume-Assistant/uni-app/miniprogram)

如果你的本地工程习惯是从上层目录导入，也可以结合现有微信开发者工具配置文件使用：

- [uni-app](G:/Code/Java/Resume-Assistant/uni-app)

### 6. 可选启动 AI 原型服务

```bash
cd agentProject
pip install -r requirements.txt
python app.py
```

默认监听端口：

- `http://127.0.0.1:5000`

## 默认测试数据

SQL 脚本中已经包含了演示数据，可用于本地联调。

### 教师账号

- 管理员：`admin / admin123456`
- 教师：`teacher01 / 123456`
- 教师：`teacher02 / 123456`

### 学生演示数据

- `user_id = 1`：`admin`
- `user_id = 2`：微信登录示例用户

> 当前教师与学生的绑定关系已在 `teacher_student` 中写入，导库后可以直接测试教师端学生列表、模板管理和评阅流程。

## 关键目录说明

### 后端目录

- [Controller](G:/Code/Java/Resume-Assistant/Server/src/main/java/cn/pantoria/server/Controller)
  - REST 接口
- [Entity](G:/Code/Java/Resume-Assistant/Server/src/main/java/cn/pantoria/server/Entity)
  - 数据实体
- [Mapper](G:/Code/Java/Resume-Assistant/Server/src/main/java/cn/pantoria/server/Mapper)
  - MyBatis Mapper
- [service](G:/Code/Java/Resume-Assistant/Server/src/main/java/cn/pantoria/server/service)
  - 业务逻辑
- [mapper xml](G:/Code/Java/Resume-Assistant/Server/src/main/resources/cn/pantoria/server/mapper)
  - SQL 映射

### 教师端目录

- [src/views](G:/Code/Java/Resume-Assistant/teacher-web/src/views)
  - 页面级视图
- [src/components](G:/Code/Java/Resume-Assistant/teacher-web/src/components)
  - 布局与图表组件
- [src/api](G:/Code/Java/Resume-Assistant/teacher-web/src/api)
  - 接口请求封装
- [src/stores](G:/Code/Java/Resume-Assistant/teacher-web/src/stores)
  - Pinia 状态管理

### 学生端目录

- [pages](G:/Code/Java/Resume-Assistant/uni-app/miniprogram/pages)
  - 小程序页面
- [components](G:/Code/Java/Resume-Assistant/uni-app/miniprogram/components)
  - 小程序组件
- [utils](G:/Code/Java/Resume-Assistant/uni-app/miniprogram/utils)
  - 工具函数
- [styles](G:/Code/Java/Resume-Assistant/uni-app/miniprogram/styles)
  - 公共样式

## 当前项目状态

### 已完成

- 学生端基础页面与阶段流程展示
- 后端基础实体、阶段、任务、附件管理
- MinIO 文件上传与删除
- 教师端 Web 项目初始化与主要业务页面
- 教师端学生管理
- 教师端模板附件管理
- 教师端过程性文档评阅
- SQL 脚本补齐教师相关表与演示数据

### 仍可继续完善

- 统一登录态与权限认证
- 教师/管理员角色边界继续细化
- AI 评价服务正式化与稳定化
- 小程序端更多业务页面打通
- 教师端交互和视觉继续抛光
- 文件预览、下载、安全策略增强

## 开发建议

- `documentai.sql` 是当前最完整的初始化脚本，优先以它为准。
- 后端返回格式目前存在两类：
  - 标准 `Result<T>` 包装
  - 直接返回数组/对象
  前端联调时需要兼容这两种情况。
- `agentProject` 更适合作为独立实验或后续 AI 服务基础，不建议在没有确认接口协议前直接当生产依赖。
- 如果需要继续开发教师端，优先从 [teacher-web](G:/Code/Java/Resume-Assistant/teacher-web) 入手。

## 适用场景

- 高校毕业设计过程管理课程项目
- 论文/任务书/开题报告的阶段化提交与评阅
- 教师指导多名学生的集中管理
- 文件型流程系统与 AI 批阅结合的实验项目

## 维护说明

如果后续你继续扩展本项目，建议优先保持以下文档同步更新：

- `README.md`
- `database/documentai.sql`
- `Server/src/main/resources/application.yml`
- `teacher-web/src/api/client.ts`

这样能保证数据库结构、后端接口和前端联调方式始终一致。
