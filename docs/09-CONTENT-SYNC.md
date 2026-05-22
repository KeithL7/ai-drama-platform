# 09 - XMind 大纲同步方案

> **核心需求**:运营/产品同学在 XMind 上维护课程大纲(因为脑图思考远比表格录入高效),平台需要提供"一键导入/同步"能力,让 XMind 的变化能简单、智能、安全地反映到平台数据库。

## 一、为什么做这个功能

### 痛点

- 课程大纲会持续迭代(加节点、调结构、改标题)
- 手工在平台后台一个个录入 → 体验崩溃
- 文档(XMind)与系统(平台)分离 → 容易脱节

### 解法

**XMind 是源头,平台数据库是镜像**。
你只在 XMind 维护,平台提供"一键同步"按钮 + diff 预览。

```
XMind 文件 (.xmind)
    ↓ 导出
    ↓ 上传到平台后台
    ↓ 后端解析 + 智能 diff
    ↓ 弹窗:"将新增 N 个,修改 N 个,删除 N 个,是否确认?"
    ↓ 你点确认 → 数据库更新
    ✅ 完成
```

## 二、设计原则

1. **越简单越智能越好**:运营同学不需要学 Markdown、不需要手工标 ID
2. **平台帮你打 ID**:首次导入时平台自动分配 ID,导出时把 ID 写回 XMind
3. **节点匹配靠 ID**:标题改了也不会丢
4. **diff 预览防误操作**:删除节点前必须二次确认
5. **骨架同步,血肉保留**:同步只改"标题/层级/排序",不影响"视频/图文/外部 URL"

## 三、节点匹配策略

**核心:XMind 标题里嵌 ID**

XMind 节点的标题约定格式:
```
节点名称 [#数字ID]
```

示例:
```
知识库引导 [#1]
├── 1. 了解制作全流程 [#2]
│   ├── 阅读理解剧本 [#9]
│   ├── 生成资产 [#10]
│   └── 创作分镜 [#11]
├── 2. 剧本的理解和编写应用 [#3]
└── 3. 如何创作分镜 [#4]
    ├── 每种分镜的理论 [#15]
    │   ├── 氛围 [#22]
    │   ├── 镜头角度 [#23]
    │   └── 轴线 [#24]
    └── 节奏的把握 [#16]

新加的节点(还没 ID):
└── 4. AI 角色一致性技巧
    ├── 种子词控制
    └── LoRA 训练入门
```

### 解析规则

- **有 ID 的节点**:用 ID 在数据库匹配,标题改了也能找到
- **没 ID 的节点**:视为新增,导入时平台自动分配 ID
- **导入完成后**:平台返回带 ID 的 XMind 文件,你下载替换原文件

### 为什么这样设计

| 候选方案 | 优点 | 缺点 |
|---------|------|------|
| 按标题精确匹配 | 简单 | 改名就丢失关联 ❌ |
| 路径 hash | 不用打 ID | 移动节点就丢失关联 ❌ |
| **ID 嵌入标题** ✅ | 永远稳定 | 需要打 ID(但平台帮你打) |

## 四、工作流详解

### 场景 1:首次导入(从零开始)

```
1. 切片 2 完成后,你在平台后台手工录入第一版骨架
   - 比如建好"知识库引导 → 1. 了解制作全流程"等 7 大主线
   - 每个节点平台自动生成 ID

2. 在平台后台点击【导出到 XMind】
   - 下载得到 ai-drama-outline.xmind
   - 每个节点标题已经自动带上 [#xx]

3. 你在本地 XMind 打开这个文件
   - 看到完整的、带 ID 的脑图
   - 继续扩展(加节点不需要打 ID,平台会分配)

4. 后续工作流见场景 2
```

### 场景 2:增量同步(日常使用)

```
1. 你在 XMind 里改改改
   - 新增节点(不用打 ID)
   - 改标题(ID 保留)
   - 调整层级和排序(ID 保留)
   - 删除节点(就直接删)

2. XMind 导出 → 选择 .xmind 格式

3. 平台后台【导入大纲】 → 上传文件

4. 后端解析,弹出 diff 预览:

   ┌─────────────────────────────────────────────┐
   │ 同步预览                                     │
   ├─────────────────────────────────────────────┤
   │ 🟢 新增 3 个节点:                            │
   │    + AI 角色一致性技巧                       │
   │    + 种子词控制                              │
   │    + LoRA 训练入门                           │
   │                                             │
   │ 🟡 修改 2 个节点:                            │
   │    [#15] 每种分镜的理论                      │
   │           → 分镜的核心理论(标题修改)        │
   │    [#22] 氛围                               │
   │           → 移动到[#15]下(原本在[#16]下)   │
   │                                             │
   │ 🔴 删除 1 个节点:                            │
   │    [#88] 旧版示例(将影响 12 个学员的进度)  │
   │    ☐ 我确认要删除                           │
   │                                             │
   │     [取消]            [确认同步]            │
   └─────────────────────────────────────────────┘

5. 你勾选要做的操作,点【确认同步】
6. 平台原子化更新数据库
7. 返回带新 ID 的 XMind 文件下载链接
   (新增的节点已经分配了 ID,你下载替换本地文件)
```

### 场景 3:回滚

如果同步出问题:
```
1. 平台后台【同步历史】
2. 看到最近 10 次同步记录
3. 选择某次同步,点【回滚】
4. 数据库恢复到那次同步前的状态
```

## 五、技术实现要点

### XMind 文件格式

XMind 文件本质是 ZIP 包,核心结构:
```
xxx.xmind/
├── content.json         (新版,XMind 8+)
├── metadata.json
└── Thumbnails/
```

**`content.json` 解析**(伪代码):
```javascript
{
  "rootTopic": {
    "title": "知识库引导 [#1]",
    "children": {
      "attached": [
        {
          "title": "1. 了解制作全流程 [#2]",
          "children": { ... }
        }
      ]
    }
  }
}
```

### 推荐的 Java 库

| 库 | 用途 |
|----|------|
| `org.apache.commons.compress` | 解压 .xmind(就是 zip) |
| `com.fasterxml.jackson.databind` | 解析 content.json |
| Spring 自带 | 文件上传 |

不需要专门的 XMind 库,**用通用 ZIP + JSON 解析即可**。

### ID 提取正则

```java
private static final Pattern ID_PATTERN = Pattern.compile("\\[#(\\d+)\\]");

public Long extractId(String title) {
    Matcher m = ID_PATTERN.matcher(title);
    return m.find() ? Long.parseLong(m.group(1)) : null;
}

public String stripIdSuffix(String title) {
    return title.replaceAll("\\s*\\[#\\d+\\]\\s*$", "").trim();
}
```

### Diff 算法核心

```
1. 解析 XMind → 得到"XMind 节点树" (XmindNode)
2. 查数据库 → 得到"DB 节点树" (DbNode)
3. 双向遍历:
   - XMind 有 ID + DB 有 → 比较内容,标记 MODIFY 或 NOOP
   - XMind 有 ID + DB 没有 → 异常(ID 不存在),跳过
   - XMind 无 ID → 标记 ADD
   - DB 有 + XMind 没出现该 ID → 标记 DELETE
4. 返回 diff 报告
```

### 数据库改动

```sql
-- 在 course_node 表加字段
ALTER TABLE course_node ADD COLUMN xmind_last_sync_at TIMESTAMP;
ALTER TABLE course_node ADD COLUMN xmind_source_hash VARCHAR(64);

-- 新增同步历史表
CREATE TABLE xmind_sync_history (
    id              BIGSERIAL PRIMARY KEY,
    file_name       VARCHAR(200),
    file_hash       VARCHAR(64),
    diff_summary    JSONB,                       -- 这次同步的 diff 摘要
    snapshot        JSONB,                       -- 同步前的完整树快照(用于回滚)
    operator_id     BIGINT,                      -- 操作人(预留)
    created_at      TIMESTAMP DEFAULT NOW()
);
```

## 六、接口设计

### 1. 上传文件,获取 diff 预览

```
POST /admin/sync/xmind/preview
Content-Type: multipart/form-data
Body: file=<xmind 文件>

Response:
{
  "code": 0,
  "data": {
    "previewId": "abc123",         // 预览 ID(后续 confirm 用)
    "diff": {
      "add": [
        { "title": "AI 角色一致性技巧", "parentId": 4, "tempId": "t1" }
      ],
      "modify": [
        { "id": 15, "oldTitle": "每种分镜的理论", "newTitle": "分镜的核心理论" }
      ],
      "delete": [
        { "id": 88, "title": "旧版示例", "affectedLearners": 12 }
      ],
      "move": [
        { "id": 22, "oldParentId": 16, "newParentId": 15 }
      ]
    }
  }
}
```

### 2. 确认执行同步

```
POST /admin/sync/xmind/confirm
Body:
{
  "previewId": "abc123",
  "approveAdd": true,
  "approveModify": true,
  "approveDelete": false,        // 老师不放心,这次不删
  "approveMove": true
}

Response:
{
  "code": 0,
  "data": {
    "addedCount": 3,
    "modifiedCount": 2,
    "downloadUrl": "/admin/sync/xmind/download/abc123"   // 带新 ID 的 XMind 下载
  }
}
```

### 3. 导出当前数据库为 XMind

```
GET /admin/sync/xmind/export

Response: 文件下载,二进制 .xmind 文件
```

### 4. 查询同步历史

```
GET /admin/sync/xmind/history?page=1&size=20
```

### 5. 回滚

```
POST /admin/sync/xmind/rollback/{historyId}
```

## 七、边界场景处理

### 1. ID 冲突
- XMind 里的 ID 在数据库找不到 → 提示用户"ID xxx 不存在,请检查 XMind 文件"
- 同一个 ID 在 XMind 里出现两次 → 提示用户"ID xxx 重复"

### 2. 删除受影响的学员进度
- 删除节点前,先查 `learning_progress` 表统计影响人数
- 在 diff 预览里明确提示:"将影响 12 个学员的进度"
- 用户必须勾选"我确认要删除"才能执行

### 3. 移动节点
- ltree path 自动重算
- 同步影响所有子节点的 path

### 4. 同步过程中失败
- 整个同步在一个数据库事务中
- 失败回滚,不会有"半同步"状态

### 5. 并发同步
- 加分布式锁(Redis)
- 同一时刻只允许一个同步任务
- 第二个请求返回"同步进行中,请稍后"

## 八、Claude Code 实现指引

### 切片 2.5 任务清单

**前置条件**:切片 2(课程树)已完成,基础 CRUD 跑通。

**后端任务**:
- [ ] 加表迁移 `V5__add_xmind_sync.sql`
  - course_node 加 `xmind_last_sync_at` 等字段
  - 新增 `xmind_sync_history` 表
- [ ] 实现 `XmindParser` 工具类
  - 解压 .xmind 文件
  - 解析 content.json
  - 输出统一的 `XmindNode` 对象
- [ ] 实现 `NodeDiffService`
  - 输入:XmindNode 树 + 数据库当前树
  - 输出:DiffResult(add/modify/delete/move 四个列表)
- [ ] 实现 `XmindSyncService`
  - preview 方法:解析 + diff + 暂存到 Redis
  - confirm 方法:从 Redis 取 diff,执行同步,记录历史
  - export 方法:数据库 → XMind 文件
  - rollback 方法:从快照恢复
- [ ] Controller 实现 5 个接口

**前端任务**:
- [ ] 运营后台新增"大纲同步"菜单
- [ ] 上传文件组件
- [ ] Diff 预览页(分类显示新增/修改/删除/移动)
- [ ] 同步确认对话框
- [ ] 同步历史列表 + 回滚按钮
- [ ] 一键导出 XMind 按钮

### 工程难点提醒

1. **XMind 解析要兼容多版本**:XMind 8 用 content.json,老版本可能用 content.xml,先支持 8+ 即可
2. **diff 暂存用 Redis**:不要直接存数据库,30 分钟过期即可
3. **快照存 JSONB**:回滚时按快照重建,不要试图"反向应用 diff"(太复杂)
4. **大文件保护**:限制上传文件 ≤ 5MB,节点数 ≤ 1000

## 九、未来优化方向(本期不做)

- ☁️ **WebDAV 同步**:XMind 文件存云端,平台自动拉取
- 🤖 **AI 辅助命名**:你写了节点但没填学习目标,AI 根据上下文补全
- 📊 **结构健康度分析**:平台分析你的脑图,提示"这个分支太深"、"建议拆分"
- 🔄 **双向同步**:在平台后台改的内容,反推回 XMind
- 📅 **定时同步**:配置每天凌晨自动拉取 XMind 文件并同步

---

## 总结

这个方案的核心精神是:**让运营同学用自己最舒服的工具(XMind)思考课程,让平台做"无聊的搬运工"**。运营专注于内容,平台保证一致性。

切片 2.5 完成后,你的工作流将从"在后台一个个建节点"变成"在 XMind 里随便改,一键同步"——**生产力提升 10 倍以上**。
