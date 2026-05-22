# 06 - 开发进度追踪

> **Claude Code 重要约定**:每完成一个开发任务,**必须更新本文档**。这是项目的"实时状态快照",新的对话/session 启动时,你需要先读这个文件才知道目前进度。

## 当前进度

**当前切片**:✅ 切片 1 已完成,等待用户验收后进入切片 2

**最后更新**:2026-05-22

## 切片完成情况

| 切片 | 状态 | 完成时间 | Git 分支 | 备注 |
|------|------|----------|----------|------|
| 切片 1:地基 | ✅ 完成 | 2026-05-22 | feature/slice-1-foundation | 见 docs/slices/slice-1-README.md |
| 切片 2:课程树 | ⏳ 等待 | - | feature/slice-2-course-tree(未建) | - |
| 切片 2.5:XMind 同步 | ⏳ 等待 | - | - | 见 docs/09 |
| 切片 3:内容承载 | ⏳ 等待 | - | - | - |
| 切片 4:进度+作品 | ⏳ 等待 | - | - | - |
| 切片 5:润色上线 | ⏳ 等待 | - | - | - |

状态说明:⏳ 等待 / 🚧 进行中 / ✅ 完成 / ❌ 阻塞

## 已建数据库表

> 完成建表后填这里

- [x] **health_check**(切片 1,验证 JDBC 通路)
- [ ] course_node(切片 2)
- [ ] node_content(切片 3)
- [ ] learning_progress(切片 4)
- [ ] student_work(切片 4)
- [ ] tool_redirect_log(切片 3)
- [ ] xmind_sync_history(切片 2.5)
- [ ] kb_document(预留)
- [ ] kb_chunk(预留)
- [ ] node_document_link(预留)
- [ ] ai_chat_session(预留)
- [ ] ai_chat_message(预留)
- [ ] sys_user(预留)
- [ ] sys_order(预留)
- [ ] sys_membership(预留)
- [ ] agent_tool(预留)

## 已实现接口

### 运营后台(platform-admin)
- [x] **GET /api/health** —— 数据库健康检查,INSERT 一条 + 返回 dbTime
- [ ] GET /admin/node/tree
- [ ] ...

### 学员端(platform-student)
- 学员端模块本切片仅占位,未启动
- [ ] GET /api/kb/tree
- [ ] ...

## 已知问题 / TODO

- 单独跑 admin 模块需要先 `mvnw install`(把 common/core 装到本地仓库),切片 2 优化
- 前端缺 eslint/prettier 扫描,切片 2 或更后补
- 跨平台启动脚本(Linux/macOS 版本)切片 5 补
- 远端 Git 仓库未建,所有提交都在本地

## 环境信息

### 本地开发环境

```
后端服务:    http://localhost:8080
运营后台:    http://localhost:5173
学员端:      http://localhost:5174  (本切片未启用)
PostgreSQL: localhost:5432  (用户: postgres / 密码: postgres / 库: ai_drama)
Redis:      localhost:6379
Knife4j:    http://localhost:8080/doc.html
```

### 启动命令

```cmd
REM 1) 数据库
docker compose up -d

REM 2) 后端(首次)
.\mvnw.cmd -DskipTests install
.\mvnw.cmd -f platform-admin\pom.xml spring-boot:run

REM 或一键启动
.\start-dev.cmd

REM 3) 前端
cd frontend\admin-web
npm install
npm run dev
```

### 工具版本(已验证)

| 工具 | 版本 |
|---|---|
| JDK | Temurin 21.0.11 LTS |
| Maven | 3.9.6(通过 Maven Wrapper 锁定) |
| Node.js | 24.14.0 |
| Docker | 29.4.3 |
| Docker Compose | v5.1.4 |
| PostgreSQL | 16(pgvector/pgvector:pg16) |
| Redis | 7-alpine |

## 关键设计决策记录(ADR)

> 详见 docs/slices/slice-1-README.md 第四章

### ADR-001:用 Maven Wrapper 替代全局 Maven
- **背景**:开发机无 Maven,团队版本可能不一致
- **选择**:项目自带 `mvnw.cmd` / `mvnw`,锁定 3.9.6
- **理由**:版本入仓,CI/本地一致,新成员零配置
- **影响**:后续所有 mvn 命令统一用 `mvnw`

### ADR-002:`SELECT LOCALTIMESTAMP` 取代 `SELECT NOW()`
- **背景**:PG NOW() 返回 TIMESTAMPTZ,JDBC 42.7.3 不能映射到 `LocalDateTime`
- **选择**:Mapper 中改用 `SELECT LOCALTIMESTAMP`
- **理由**:与表字段类型 `TIMESTAMP`(无时区)语义一致
- **影响**:涉及"数据库本地时间"的查询都用 `LOCALTIMESTAMP`

### ADR-003:Lombok 必须在每个使用模块直接声明
- **背景**:common 里 Lombok `scope=provided` 不传递
- **选择**:`platform-core` / `platform-admin` 各自在 pom.xml 里加 Lombok 直接依赖
- **理由**:Maven `provided` 作用域不向下游传递
- **影响**:新增模块若用 Lombok,记得添加依赖
