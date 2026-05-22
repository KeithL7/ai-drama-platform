# 02 - 技术架构与选型

## 一、技术栈总览

```
┌─────────────────────────────────────────────────────────┐
│                    前端层                                 │
├─────────────────────────────────────────────────────────┤
│  运营后台:Vue 3 + Element Plus + Pinia + Vite         │
│  学员端:  Vue 3 + 移动端适配(后期可扩展小程序)         │
└─────────────────────────────────────────────────────────┘
                          ↕ HTTP/JSON
┌─────────────────────────────────────────────────────────┐
│                    后端层                                 │
├─────────────────────────────────────────────────────────┤
│  Java 21 + Spring Boot 3.2                              │
│  ORM:MyBatis-Plus 3.5                                  │
│  接口文档:Knife4j 4.x (基于 Swagger 3)                  │
│  参数校验:Spring Validation                             │
│  日志:Logback + Slf4j                                  │
└─────────────────────────────────────────────────────────┘
                          ↕
┌─────────────────────────────────────────────────────────┐
│                    存储层                                 │
├─────────────────────────────────────────────────────────┤
│  主数据库:PostgreSQL 16                                  │
│    扩展:ltree(树形)+ pgvector(预留向量)             │
│  缓存:Redis 7                                          │
│  视频:腾讯云 VOD(直传 + CDN)                          │
│  对象存储:腾讯云 COS(图片、作品视频封面)              │
└─────────────────────────────────────────────────────────┘
                          ↕
┌─────────────────────────────────────────────────────────┐
│                    预留层(本期不开发)                    │
├─────────────────────────────────────────────────────────┤
│  AI 助教:MaxKB / LangChain4j(后期决定)                │
│  大模型:DeepSeek / Qwen / 豆包(后期决定)              │
│  工具台 Agent:内部 RPA / Workflow 引擎                  │
└─────────────────────────────────────────────────────────┘
```

## 二、为什么这么选

### 后端为什么用 Spring Boot 3 + Java 21

- 用户要求 Java 语言主导
- Spring Boot 3 是当前主流稳定版,生态最成熟
- Java 21 是 LTS 版本,语法糖足够现代(records、pattern matching)

### ORM 为什么用 MyBatis-Plus 而不是 JPA

- 小团队、中等复杂度业务,MyBatis-Plus 学习曲线低
- 通用 CRUD 直接继承 BaseMapper,省代码
- 复杂查询写 XML SQL 更直观,**特别是要用 ltree 这种特殊语法时**

### 数据库为什么用 PostgreSQL 而不是 MySQL

| 维度 | PostgreSQL | MySQL |
|------|------------|-------|
| 树形结构 | **ltree 扩展原生支持** | 只能 path 或递归 |
| JSON 字段 | **JSONB 性能强、可索引** | JSON 支持弱 |
| 向量检索 | **pgvector 一库通吃** | 需要单独向量库 |
| 事务能力 | 强 | 强 |
| 小团队运维 | 中等 | 简单 |

**最关键的理由**:本项目同时需要"树形查询"+"未来 AI 向量检索",PG 一个库就能搞定,**省一套向量数据库的运维成本**。

### 视频为什么用腾讯云 VOD

- **直传机制**:前端拿签名直接传到腾讯云,你的服务器零带宽
- 自适应码流:不同网速自动切换清晰度
- 防盗链:学员视频不会被外站盗用
- CDN 全国节点,播放流畅

### 前端为什么用 Vue 3 + Element Plus

- 国内生态成熟,组件库丰富
- Element Plus 适合后台管理系统,开箱即用
- Vue 3 组合式 API 对 AI 辅助编码友好
- Pinia 替代 Vuex,状态管理更简单

## 三、项目结构(多模块 Maven)

```
ai-drama-platform/
├── pom.xml                          ← 父 POM
│
├── platform-common/                 ← 通用工具、常量、注解
│   ├── pom.xml
│   └── src/main/java/com/aidrama/common/
│       ├── result/                  ← 统一返回 ApiResponse
│       ├── exception/               ← 全局异常
│       ├── constant/                ← 常量
│       ├── utils/                   ← 工具类
│       └── config/                  ← 通用配置
│
├── platform-core/                   ← 核心业务模块
│   ├── pom.xml
│   └── src/main/java/com/aidrama/core/
│       ├── kb/                      ← 知识库(课程树)
│       ├── content/                 ← 节点内容
│       ├── progress/                ← 学习进度
│       ├── work/                    ← 学员作品
│       └── tool/                    ← 工作台跳转
│
├── platform-admin/                  ← 运营后台 API
│   ├── pom.xml
│   └── src/main/java/com/aidrama/admin/
│       ├── controller/
│       └── AdminApplication.java
│
├── platform-student/                ← 学员端 API
│   ├── pom.xml
│   └── src/main/java/com/aidrama/student/
│       ├── controller/
│       └── StudentApplication.java
│
├── platform-ai/                     ← AI 助教模块(预留)
│   ├── pom.xml
│   └── src/main/java/com/aidrama/ai/
│       └── (预留,本期空实现)
│
└── frontend/
    ├── admin-web/                   ← 运营后台前端(Vue 3)
    └── student-web/                 ← 学员端前端(Vue 3)
```

### 为什么分这么多模块?

- **职责清晰**:`common` 通用、`core` 业务、`admin/student` 是入口
- **后续可拆分微服务**:每个模块独立打包,未来量大了可以拆机器
- **AI 模块独立**:本期是占位,后期完整开发不影响其他模块

### 但 MVP 阶段不要过度拆分

如果 Claude Code 觉得多模块过于复杂,可以**先用单模块结构**,但**包路径必须按照上面的分包方式**。等切片 3-4 完成后再拆模块也来得及。

## 四、部署架构(MVP 阶段)

```
用户浏览器
    ↓
腾讯云 CDN(静态资源 + 视频)
    ↓
Nginx(反向代理 + 前端静态文件)
    ↓
Spring Boot 应用(2 核 4G,Docker 部署)
    ↓
PostgreSQL 16 + Redis 7(独立服务器,2 核 4G)
```

**月活几千的成本估算**:
- 应用服务器:腾讯云轻量 2 核 4G ≈ ¥80/月
- 数据库服务器:腾讯云轻量 2 核 4G ≈ ¥80/月
- 腾讯云 VOD:按流量计费,月活几千约 ¥200-500/月
- 腾讯云 COS:几乎可忽略
- **总计:约 ¥400-700/月**

## 五、开发环境

| 工具 | 版本 | 说明 |
|------|------|------|
| JDK | 21 LTS | 推荐 Temurin |
| Maven | 3.9+ | 包管理 |
| Node.js | 20 LTS | 前端 |
| PostgreSQL | 16 | 本地用 Docker 起 |
| Redis | 7 | 本地用 Docker 起 |
| IDE | IntelliJ IDEA / Cursor / VS Code | 任选 |

## 六、关键依赖版本(供 pom.xml 参考)

```xml
<properties>
    <java.version>21</java.version>
    <spring-boot.version>3.2.5</spring-boot.version>
    <mybatis-plus.version>3.5.5</mybatis-plus.version>
    <postgresql.version>42.7.3</postgresql.version>
    <knife4j.version>4.4.0</knife4j.version>
    <lombok.version>1.18.32</lombok.version>
    <hutool.version>5.8.27</hutool.version>
</properties>
```

> **注意**:具体版本号 Claude Code 可以根据当时的最新稳定版微调,但**大版本不要变**。
