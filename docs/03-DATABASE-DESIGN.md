# 03 - 数据库设计

> **重要**:本文档包含**可直接执行的建表 SQL**。Claude Code 在切片 1 完成基础工程后,需要将这些 SQL 整理成 Flyway 或 Liquibase 迁移文件,或者放在 `resources/db/init.sql` 中。

## 一、设计原则

1. **统一字段命名**:snake_case
2. **统一通用字段**:`created_at`、`updated_at`、`deleted_at`(软删除)
3. **逻辑删除**:不物理删除,用 `deleted_at IS NULL` 过滤
4. **预留字段**:即使本期不用也要建好,避免后期改表
5. **索引策略**:外键、查询字段、状态字段都加索引

## 二、数据库初始化

```sql
-- ============================================
-- 启用必要扩展
-- ============================================
CREATE EXTENSION IF NOT EXISTS ltree;       -- 树形结构
CREATE EXTENSION IF NOT EXISTS vector;      -- 向量(预留 AI)
CREATE EXTENSION IF NOT EXISTS pg_trgm;     -- 模糊搜索
```

## 三、本期核心表(必须开发)

### 表 1:`course_node` 课程节点(知识库核心)

```sql
CREATE TABLE course_node (
    id                  BIGSERIAL PRIMARY KEY,
    parent_id           BIGINT,                          -- 父节点 ID
    path                LTREE NOT NULL,                  -- 层级路径,如 'root.s1.c1.n5'
    node_type           VARCHAR(20) NOT NULL,            -- category/chapter/section/leaf
    title               VARCHAR(200) NOT NULL,           -- 节点标题
    subtitle            VARCHAR(500),                    -- 副标题/简介
    learning_goal       TEXT,                            -- 学习目标
    sort_order          INT DEFAULT 0,                   -- 同级排序
    is_enabled          BOOLEAN DEFAULT TRUE,            -- 是否启用
    is_vip_only         BOOLEAN DEFAULT FALSE,           -- [预留] 是否会员专享
    estimated_minutes   INT DEFAULT 0,                   -- 预计学习时长(分钟)

    -- 工作台跳转(本期核心特色)
    external_tool_url   VARCHAR(500),                    -- 外部工作台 URL
    external_tool_name  VARCHAR(100),                    -- 工作台显示名(如"即梦")
    external_tool_icon  VARCHAR(500),                    -- 工作台 logo URL

    -- 预留字段
    linked_tool_id      BIGINT,                          -- [预留] 未来内部 Agent ID
    prerequisite_ids    BIGINT[],                        -- [预留] 前置节点

    -- 通用
    created_at          TIMESTAMP DEFAULT NOW(),
    updated_at          TIMESTAMP DEFAULT NOW(),
    deleted_at          TIMESTAMP
);

CREATE INDEX idx_course_node_path ON course_node USING GIST (path);
CREATE INDEX idx_course_node_parent ON course_node(parent_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_course_node_enabled ON course_node(is_enabled) WHERE deleted_at IS NULL;

COMMENT ON TABLE course_node IS '课程节点表(知识库树形结构)';
COMMENT ON COLUMN course_node.path IS 'ltree 路径,自动维护,用于树形查询';
COMMENT ON COLUMN course_node.node_type IS 'category=分类, chapter=章节, section=小节, leaf=叶子节点';
COMMENT ON COLUMN course_node.external_tool_url IS '外部工作台跳转链接(如即梦官网)';
```

**ltree 路径维护规则**(Claude Code 必须实现):
- 根节点:`path = 'n' || id`(如 id=1 则 path='n1')
- 子节点:`path = parent.path || '.' || 'n' || self.id`(如父 path='n1',self.id=5,则 path='n1.n5')
- **新增节点时,必须先 INSERT 拿到 id,再 UPDATE path**(或用 PG 函数)
- 移动节点时,需要同时更新自己和所有子节点的 path

### 表 2:`node_content` 节点内容(视频/图文)

```sql
CREATE TABLE node_content (
    id                  BIGSERIAL PRIMARY KEY,
    node_id             BIGINT NOT NULL,                 -- 关联节点
    content_type        VARCHAR(20) NOT NULL,            -- video/markdown/image/download
    sort_order          INT DEFAULT 0,                   -- 显示顺序
    title               VARCHAR(200),                    -- 内容块标题

    -- 视频字段(腾讯云 VOD)
    video_file_id       VARCHAR(100),                    -- VOD 文件 ID
    video_url           VARCHAR(500),                    -- 播放地址
    video_cover         VARCHAR(500),                    -- 封面
    video_duration      INT,                             -- 秒

    -- 图文字段
    markdown_content    TEXT,                            -- Markdown 原文

    -- 扩展(图片列表、下载链接、附件等)
    meta                JSONB,

    created_at          TIMESTAMP DEFAULT NOW(),
    updated_at          TIMESTAMP DEFAULT NOW(),
    deleted_at          TIMESTAMP
);

CREATE INDEX idx_node_content_node ON node_content(node_id) WHERE deleted_at IS NULL;

COMMENT ON TABLE node_content IS '节点内容块(一个节点可挂多个内容块)';
COMMENT ON COLUMN node_content.content_type IS 'video=视频, markdown=图文, image=图片, download=下载附件';
```

### 表 3:`learning_progress` 学习进度

```sql
CREATE TABLE learning_progress (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,                 -- [预留] 用户 ID
    node_id             BIGINT NOT NULL,
    status              VARCHAR(20) DEFAULT 'not_started', -- not_started/learning/completed
    duration_seconds    INT DEFAULT 0,                   -- 累计学习时长
    last_position       INT DEFAULT 0,                   -- 视频上次播放位置(秒)
    started_at          TIMESTAMP,
    completed_at        TIMESTAMP,
    created_at          TIMESTAMP DEFAULT NOW(),
    updated_at          TIMESTAMP DEFAULT NOW(),
    UNIQUE(user_id, node_id)
);

CREATE INDEX idx_progress_user ON learning_progress(user_id);
CREATE INDEX idx_progress_status ON learning_progress(status);

COMMENT ON TABLE learning_progress IS '学习进度表';
```

### 表 4:`student_work` 学员作品(人工审核)

```sql
CREATE TABLE student_work (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,                 -- [预留]
    node_id             BIGINT,                          -- 关联节点(哪个章节的作业)
    title               VARCHAR(200) NOT NULL,
    video_url           VARCHAR(500),                    -- 作品视频地址
    video_cover         VARCHAR(500),
    description         TEXT,                            -- 创作说明

    -- 人工审核字段
    status              VARCHAR(20) DEFAULT 'pending',   -- pending/approved/rejected
    reviewer_id         BIGINT,                          -- 审核老师 ID
    review_comment      TEXT,                            -- 审核意见
    reviewed_at         TIMESTAMP,
    is_featured         BOOLEAN DEFAULT FALSE,           -- 是否设为优秀案例

    created_at          TIMESTAMP DEFAULT NOW(),
    updated_at          TIMESTAMP DEFAULT NOW(),
    deleted_at          TIMESTAMP
);

CREATE INDEX idx_work_status ON student_work(status) WHERE deleted_at IS NULL;
CREATE INDEX idx_work_user ON student_work(user_id);
CREATE INDEX idx_work_featured ON student_work(is_featured) WHERE is_featured = TRUE;

COMMENT ON TABLE student_work IS '学员作品提交表';
```

### 表 5:`tool_redirect_log` 工作台跳转日志

```sql
CREATE TABLE tool_redirect_log (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT,                          -- [预留]
    node_id             BIGINT,
    tool_name           VARCHAR(100),
    tool_url            VARCHAR(500),
    user_agent          VARCHAR(500),
    ip_address          VARCHAR(50),
    created_at          TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_redirect_node ON tool_redirect_log(node_id);
CREATE INDEX idx_redirect_user ON tool_redirect_log(user_id);
CREATE INDEX idx_redirect_created ON tool_redirect_log(created_at);

COMMENT ON TABLE tool_redirect_log IS '工作台跳转埋点日志(为后期 Agent 设计提供数据)';
```

## 四、预留表(本期建表,不写业务)

### AI 助教相关

```sql
-- 知识库文档
CREATE TABLE kb_document (
    id              BIGSERIAL PRIMARY KEY,
    title           VARCHAR(200),
    source_type     VARCHAR(20),
    raw_content     TEXT,
    tags            VARCHAR(100)[],
    created_at      TIMESTAMP DEFAULT NOW(),
    updated_at      TIMESTAMP DEFAULT NOW(),
    deleted_at      TIMESTAMP
);

-- 知识切片 + 向量
CREATE TABLE kb_chunk (
    id              BIGSERIAL PRIMARY KEY,
    document_id     BIGINT,
    chunk_text      TEXT,
    embedding       VECTOR(1536),
    token_count     INT,
    created_at      TIMESTAMP DEFAULT NOW()
);
CREATE INDEX idx_kb_chunk_doc ON kb_chunk(document_id);
-- 向量索引后期再加(数据量大时):
-- CREATE INDEX ON kb_chunk USING ivfflat (embedding vector_cosine_ops);

-- 节点-文档关联
CREATE TABLE node_document_link (
    node_id         BIGINT,
    document_id     BIGINT,
    weight          FLOAT DEFAULT 1.0,
    PRIMARY KEY(node_id, document_id)
);

-- AI 对话会话
CREATE TABLE ai_chat_session (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT,
    node_id         BIGINT,
    created_at      TIMESTAMP DEFAULT NOW()
);

-- AI 对话消息
CREATE TABLE ai_chat_message (
    id              BIGSERIAL PRIMARY KEY,
    session_id      BIGINT,
    role            VARCHAR(20),                         -- user/assistant
    content         TEXT,
    tokens          INT,
    created_at      TIMESTAMP DEFAULT NOW()
);
CREATE INDEX idx_chat_message_session ON ai_chat_message(session_id);
```

### 用户/订单/Agent 相关

```sql
-- 用户表
CREATE TABLE sys_user (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(50) UNIQUE,
    phone           VARCHAR(20) UNIQUE,
    nickname        VARCHAR(50),
    avatar          VARCHAR(500),
    password        VARCHAR(200),
    status          VARCHAR(20) DEFAULT 'active',
    created_at      TIMESTAMP DEFAULT NOW(),
    updated_at      TIMESTAMP DEFAULT NOW(),
    deleted_at      TIMESTAMP
);

-- 订单表
CREATE TABLE sys_order (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT,
    order_no        VARCHAR(50) UNIQUE,
    amount          DECIMAL(10,2),
    status          VARCHAR(20),
    pay_method      VARCHAR(20),
    paid_at         TIMESTAMP,
    created_at      TIMESTAMP DEFAULT NOW(),
    updated_at      TIMESTAMP DEFAULT NOW()
);

-- 会员表
CREATE TABLE sys_membership (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT,
    level           VARCHAR(20),
    start_at        TIMESTAMP,
    expire_at       TIMESTAMP,
    created_at      TIMESTAMP DEFAULT NOW()
);

-- 工具台 Agent 配置
CREATE TABLE agent_tool (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(100),
    type            VARCHAR(50),
    config          JSONB,
    is_enabled      BOOLEAN DEFAULT TRUE,
    created_at      TIMESTAMP DEFAULT NOW(),
    updated_at      TIMESTAMP DEFAULT NOW()
);
```

## 五、XMind 同步相关(切片 2.5,详见 09-CONTENT-SYNC.md)

```sql
-- course_node 加字段(切片 2.5 时加)
ALTER TABLE course_node ADD COLUMN xmind_last_sync_at TIMESTAMP;
ALTER TABLE course_node ADD COLUMN xmind_source_hash VARCHAR(64);

-- 同步历史表
CREATE TABLE xmind_sync_history (
    id              BIGSERIAL PRIMARY KEY,
    file_name       VARCHAR(200),
    file_hash       VARCHAR(64),
    diff_summary    JSONB,                       -- 这次同步的 diff 摘要
    snapshot        JSONB,                       -- 同步前的完整树快照(用于回滚)
    operator_id     BIGINT,                      -- 操作人(预留)
    sync_status     VARCHAR(20) DEFAULT 'success', -- success/failed/rolled_back
    created_at      TIMESTAMP DEFAULT NOW()
);
CREATE INDEX idx_xmind_history_created ON xmind_sync_history(created_at);

COMMENT ON TABLE xmind_sync_history IS 'XMind 同步历史(支持回滚)';
COMMENT ON COLUMN xmind_sync_history.snapshot IS '同步前的完整树快照,JSONB 格式';
```

**说明**:这部分在**切片 2.5** 实现,本文档 09 有完整方案。

---

## 六、初始测试数据(便于开发自测)

```sql
-- 插入根节点和 7 大主线(对应产品脑图)
INSERT INTO course_node (parent_id, path, node_type, title, sort_order) VALUES
(NULL, 'n1',    'category', '知识库引导', 1);

INSERT INTO course_node (parent_id, path, node_type, title, sort_order) VALUES
(1, 'n1.n2', 'chapter', '1. 了解制作全流程', 1),
(1, 'n1.n3', 'chapter', '2. 剧本的理解和编写应用', 2),
(1, 'n1.n4', 'chapter', '3. 如何创作分镜', 3),
(1, 'n1.n5', 'chapter', '4. 视频生成', 4),
(1, 'n1.n6', 'chapter', '5. 剪辑', 5),
(1, 'n1.n7', 'chapter', '6. 音频编辑', 6),
(1, 'n1.n8', 'chapter', '7. 交付全流程', 7);

-- 给"4. 视频生成"挂一个外部工作台跳转(测试用)
UPDATE course_node
SET external_tool_url = 'https://jimeng.jianying.com/',
    external_tool_name = '即梦',
    external_tool_icon = 'https://example.com/jimeng-logo.png'
WHERE id = 5;
```

> **注意**:实际开发中,id 是 BIGSERIAL 自增,上面的 id 数值仅为示意。Claude Code 实现时应通过代码逻辑维护 path,不要硬编码。

## 七、对 Claude Code 的要求

1. **建表 SQL 整理为迁移文件**(推荐 Flyway):
   - `V1__init_extensions.sql`(扩展)
   - `V2__create_core_tables.sql`(核心表)
   - `V3__create_reserved_tables.sql`(预留表)
   - `V4__insert_seed_data.sql`(测试数据)

2. **ltree 路径维护必须封装在 Service 层**,不要让 Controller 直接操作

3. **Mapper XML 中操作 ltree 时**,使用 PG 原生函数:
   - `subpath()`、`nlevel()`、`<@`、`@>` 等

4. **所有表都建好后,执行一次 schema 校验**,确保索引、注释、字段类型都正确
