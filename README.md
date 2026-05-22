# AI 短剧创作教学平台 —— 项目文档包

> **给 Claude Code 的话**:这是一个新项目的完整规划文档。在开始任何编码之前,**请先按顺序阅读 docs/ 目录下的所有文档**,确保理解整个项目的全貌、技术决策、开发节奏。每完成一个开发切片,请同步更新 `docs/06-PROGRESS.md`。

---

## 📦 文档包内容

```
ai-drama-platform/
├── README.md                       ← 你正在读的文件
└── docs/
    ├── 01-PROJECT-OVERVIEW.md     ← 项目定位与全景
    ├── 02-ARCHITECTURE.md         ← 技术架构与选型
    ├── 03-DATABASE-DESIGN.md      ← 数据库表设计 + SQL
    ├── 04-API-SPEC.md             ← 接口清单与规范
    ├── 05-DEVELOPMENT-PLAN.md     ← 切片开发计划
    ├── 06-PROGRESS.md             ← 进度追踪(动态更新)
    ├── 07-CODING-STANDARDS.md     ← 编码规范(项目宪法)
    ├── 08-DOMAIN-KNOWLEDGE.md     ← 业务领域知识
    └── 09-CONTENT-SYNC.md         ← XMind 大纲同步方案 ★新增
```

## 🎯 项目一句话定位

**面向 AI 小白的"AI 短剧/动画创作"职业自学 SaaS 平台**——通过结构化的课程树,带学员从零开始用 AI 工具创作出自己的第一支短剧。

## 🚦 当前开发阶段

**切片 1:地基搭建**(详见 `docs/05-DEVELOPMENT-PLAN.md`)

## ⚠️ 给 Claude Code 的核心约束

1. **永远按"垂直切片"开发**,不要试图一次性把所有模块都做完
2. **每完成一步先验证再继续**,不要堆积未验证的代码
3. **严格遵守 `docs/07-CODING-STANDARDS.md` 的规范**,包结构、命名、统一返回等
4. **AI 助教模块本期不开发,只建表+预留接口**(返回 501)
5. **遇到不确定的设计决策,先停下来问用户**,不要自作主张
6. **每个切片完成后,更新 `docs/06-PROGRESS.md`**
