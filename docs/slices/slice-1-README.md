# 切片 1:地基 + Hello World

> 分支:`feature/slice-1-foundation`
> 状态:✅ 已完成
> 完成时间:2026-05-22

## 一、本切片做了什么

跑通"前端 → 后端 → 数据库"的最短链路,并把后续切片要用到的工程地基全部铺好。

### 后端
- Maven 多模块骨架(`platform-common` / `platform-core` / `platform-admin` / `platform-student` / `platform-ai`)
- Spring Boot 3.2.5 + Java 21 + MyBatis-Plus 3.5.5 + Knife4j 4.4.0
- 统一返回 `ApiResponse<T>`、分页 `PageResponse<T>`
- `ErrorCode` 枚举 + `BusinessException` + `GlobalExceptionHandler`(`@RestControllerAdvice`)
- `MyBatisPlusMetaObjectHandler`:`createdAt` / `updatedAt` 自动填充
- Flyway:`V1__init_extensions.sql`(ltree / vector / pg_trgm)、`V2__create_health_check.sql`
- `health_check` 表:`id` / `status` / `checked_at`
- `GET /api/health`:向 PG 写一条记录并返回数据库时间

### 前端
- Vite 5 + Vue 3 + TypeScript + Element Plus + Pinia + Vue Router
- Axios 拦截器统一拆解 `ApiResponse`(`code=0` 取 `data`,否则 `ElMessage` 报错)
- Home.vue 调用 `/api/health` 展示数据库连接状态
- Vite 开发代理 `/api` → `http://localhost:8080`

### 基础设施
- Docker Compose:`pgvector/pgvector:pg16`(自带 vector 扩展)+ `redis:7-alpine`
- `docker/init/postgres/01-create-extensions.sql`:首次启动装好三个扩展
- Maven Wrapper(`mvnw.cmd` / `mvnw`):锁定 Maven 3.9.6,免全局安装,自动检测 JDK 21

## 二、如何启动

### 1. 启动数据库(Docker)
```bash
docker compose up -d
```
首次会拉镜像 + 装扩展,大约 1 分钟。

### 2. 启动后端(Spring Boot)
项目根目录下:
```cmd
.\mvnw.cmd -DskipTests install
.\mvnw.cmd -f platform-admin\pom.xml spring-boot:run
```
> 第一次必须先 `install`,把 `platform-common` / `platform-core` / `platform-ai` 装到本地仓库,
> 否则 `-f platform-admin\pom.xml` 单独跑 admin 时会找不到依赖。
> 后续只改 admin 模块代码,可以只跑 `spring-boot:run`。

或者用一键脚本:
```cmd
.\start-dev.cmd
```
(自动设 `JAVA_HOME` → 起 Docker → 等 PG 健康 → 跑 Spring Boot)

启动成功后:
- 后端:http://localhost:8080
- 健康检查:http://localhost:8080/api/health
- Knife4j 接口文档:http://localhost:8080/doc.html

### 3. 启动前端(Vite)
```bash
cd frontend/admin-web
npm install     # 仅首次
npm run dev
```
打开 http://localhost:5173,首页应显示"**数据库连接正常**" + 数据库时间 + 记录 ID。

## 三、项目结构

```
ai-drama-platform/
├── pom.xml                                ← 父 POM(版本管理 + 模块声明)
├── mvnw / mvnw.cmd                        ← Maven Wrapper(免装 Maven)
├── start-dev.cmd                          ← 一键启动
├── docker-compose.yml                     ← PG 16(pgvector)+ Redis 7
├── docker/
│   └── init/postgres/01-create-extensions.sql
│
├── platform-common/                       ← 通用层(被所有模块依赖)
│   └── src/main/java/com/aidrama/common/
│       ├── result/       (ApiResponse / PageResponse)
│       ├── exception/    (ErrorCode / BusinessException / GlobalExceptionHandler)
│       └── config/       (MyBatisPlusMetaObjectHandler)
│
├── platform-core/                         ← 核心业务模块
│   └── src/main/java/com/aidrama/core/
│       └── health/       (切片 1 唯一业务:Entity / Mapper / Service / VO)
│
├── platform-admin/                        ← 运营后台启动模块
│   └── src/main/
│       ├── java/com/aidrama/admin/
│       │   ├── AdminApplication.java
│       │   ├── config/Knife4jConfig.java
│       │   └── controller/HealthController.java
│       └── resources/
│           ├── application.yml
│           └── db/migration/V1__... V2__...
│
├── platform-student/                      ← 学员端启动模块(本切片仅占位)
├── platform-ai/                           ← AI 助教模块(本切片仅占位)
│
├── frontend/
│   └── admin-web/                         ← Vite + Vue 3 + Element Plus
│       └── src/
│           ├── main.ts / App.vue
│           ├── router/index.ts
│           ├── views/Home.vue             (验收页)
│           ├── api/health.ts
│           └── utils/request.ts           (Axios + ApiResponse 拦截)
│
└── docs/                                  ← 项目文档(不动)
```

## 四、关键设计决策

### ADR-001:用 Maven Wrapper 替代全局 Maven
- **背景**:开发环境没装 Maven,且团队成员可能装的版本不一致
- **选择**:项目自带 `mvnw.cmd` / `mvnw`,锁定 Maven 3.9.6
- **理由**:版本入仓,CI 与本地一致;新成员 clone 就能跑;符合 Spring 官方推荐
- **影响**:后续所有 mvn 命令都用 `mvnw`,文档示例也跟着改

### ADR-002:`SELECT LOCALTIMESTAMP` 取代 `SELECT NOW()`
- **背景**:`NOW()` 返回 `TIMESTAMPTZ`,而 PG JDBC 42.7.3 不允许把带时区列映射到 `LocalDateTime`
- **选择**:Mapper 里改用 `SELECT LOCALTIMESTAMP`(无时区)
- **理由**:`health_check.checked_at` 字段类型本身就是 `TIMESTAMP` 不带时区,语义一致
- **影响**:后续凡是要"数据库本地时间"的查询都用 `LOCALTIMESTAMP`,不混用 `NOW()`

### ADR-003:Lombok 必须每个用到的模块直接声明
- **背景**:`platform-common` 已声明 Lombok(`scope=provided`),但 provided 不会传递
- **选择**:每个用到 `@Data` / `@Slf4j` 等注解的模块在自己的 pom.xml 里直接加 Lombok 依赖
- **理由**:Maven 的可见性规则,`provided` 是给打包时的 servlet 容器用的,不传递给下游
- **影响**:今后新增模块如果用了 Lombok,记得加这个依赖

## 五、已知问题 / 待办

1. **`platform-admin` 启动方式有点啰嗦**:必须先 `mvnw install`,再 `mvnw -f platform-admin/pom.xml spring-boot:run`。原因是单模块运行时,Maven 从本地仓库找其他模块。**有改进空间**(用 `mvnw -pl platform-admin -am` 组合,但需要在父 POM 加配置让 `spring-boot:run` 跳过聚合模块)。本切片先这样,切片 2 再优化。
2. **前端没接 `eslint` / `prettier`**:本切片优先跑通流程,代码规范扫描后续加。
3. **未来 CI 配置**:Github Actions 配置文件未创建,等到有远端仓库后再做。
4. **`start-dev.cmd` 没有对应的 macOS / Linux 版本**:本机是 Windows,跨平台脚本切片 5 再补。
5. **登录/权限**:本切片所有接口无鉴权,user_id 后续切片仍固定 1。

## 六、验收记录

| 检查项 | 结果 |
|---|---|
| `docker compose up -d` 拉起 PG + Redis | ✅ Healthy |
| PG 扩展 ltree / vector / pg_trgm | ✅ 已安装 |
| Flyway 自动迁移 V1 / V2 | ✅ Successfully applied 2 migrations |
| `GET http://localhost:8080/api/health` | ✅ `{ code:0, data:{ status:"OK", dbTime, recordId } }` |
| `health_check` 表能查到记录 | ✅ |
| Knife4j `http://localhost:8080/doc.html` | ✅ 200 OK |
| 前端 `http://localhost:5173/` | ✅ 200 OK |
| 前端通过 Vite 代理调 `/api/health` | ✅ 拿到 `data.dbTime` |

## 七、下一步:切片 2

参见 `docs/05-DEVELOPMENT-PLAN.md` 第四章。
切片 2 起新分支 `feature/slice-2-course-tree`,核心是 `course_node` 表 + ltree 路径维护 + 7 大主线种子数据。
