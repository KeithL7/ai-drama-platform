# 切片 1 启动 Prompt(给 Claude Code 用)

> **使用说明**:把整个 `ai-drama-platform/` 文件夹拖给 Claude Code,然后把下面这段 Prompt 粘贴进去。

---

## 🎯 任务

你现在要为我开发一个 SaaS 平台,叫 **"AI 短剧创作教学平台"**。

### 第一步:理解项目

请按顺序读完以下文档,**完整理解整个项目**:

1. `README.md` —— 项目入口
2. `docs/01-PROJECT-OVERVIEW.md` —— 项目全景
3. `docs/02-ARCHITECTURE.md` —— 技术架构
4. `docs/03-DATABASE-DESIGN.md` —— 数据库设计
5. `docs/04-API-SPEC.md` —— 接口规范
6. `docs/05-DEVELOPMENT-PLAN.md` —— 开发计划(关键)
7. `docs/06-PROGRESS.md` —— 当前进度
8. `docs/07-CODING-STANDARDS.md` —— 编码规范(项目宪法)
9. `docs/08-DOMAIN-KNOWLEDGE.md` —— 业务领域知识
10. `docs/09-CONTENT-SYNC.md` —— XMind 大纲同步方案(切片 2.5 用)

### 第二步:理解后,请向我复述

读完后,**先不要写代码**,先用简短的话回答我:
1. 这个平台是做什么的?核心用户是谁?
2. 本期开发的核心模块是什么?哪些是预留?
3. "垂直切片"开发模式的含义是什么?你打算怎么执行?
4. 当前应该开发哪个切片?切片 1 的验收标准是什么?
5. 有没有任何文档里让你疑惑或不明确的地方?

**等我确认你理解到位后,再开始动手开发。**

### 第三步:开始切片 1

只有在我说"OK,开始"之后,才开始切片 1 的开发。切片 1 的具体任务清单见 `docs/05-DEVELOPMENT-PLAN.md` 的"三、切片 1"部分。

---

## ⚠️ 重要约束

1. **严格按切片 1 的范围开发,不要超前实现切片 2+ 的功能**
2. **严格遵守 `docs/07-CODING-STANDARDS.md` 的所有规范**
3. **每完成一个子任务,简要汇报进度,不要憋大招**
4. **遇到设计上的不确定,停下来问我,不要自作主张**
5. **切片 1 完成时,必须更新 `docs/06-PROGRESS.md`**
6. **切片 1 完成时,在 `docs/slices/` 下创建 `slice-1-README.md`**

## 📦 切片 1 的最终交付物

完成时,我希望看到:

1. 可以一键启动的 Docker Compose(PostgreSQL + Redis)
2. 可以 `mvn spring-boot:run` 启动的 Spring Boot 后端
3. 可以 `npm run dev` 启动的 Vue 3 前端
4. 浏览器打开 `http://localhost:5173` 显示"数据库连接正常"
5. Knife4j 接口文档可访问:`http://localhost:8080/doc.html`
6. 一份切片 1 的 README,说明:
   - 切片 1 实现了什么
   - 如何启动
   - 项目结构说明
   - 已知问题(如果有)

---

**现在,请开始读文档,然后向我复述。**
