# 05 - 开发计划(垂直切片模式)

> **核心理念**:不按"模块"切,而是按"用户可感知的完整流程"切。每一刀都从前端切到数据库,**每个切片都是一个能跑通的小产品**。

## 一、为什么用垂直切片

### 对比

| 模式 | 问题 |
|------|------|
| 一次性全部生成 | Claude Code 上下文丢失、Bug 难定位、无法中途调整 |
| 模块独立做完再拼 | 拼接时接口对不齐、联调全是坑 |
| **垂直切片** ✅ | 每片都能跑通、问题早暴露、产品形态可见 |

### 给 Claude Code 的好处

- 每个切片单次任务可控,**上下文一致性高**
- 每个切片完成有验收标准,**Bug 可定位**
- 每个切片用独立 Git 分支,**做坏了可弃**

## 二、5+1 个切片总览

```
┌────────────────────────────────────────────────────────────┐
│ 切片 1: 地基 + Hello World        (1-2 天)                 │
│   验收: 前端 → 后端 → 数据库 跑通最短链路                  │
├────────────────────────────────────────────────────────────┤
│ 切片 2: 课程树最小可用            (3-4 天)                 │
│   验收: 后台创建节点,学员端能看到                          │
├────────────────────────────────────────────────────────────┤
│ 切片 2.5: XMind 大纲同步         (2-3 天) ★新增           │
│   验收: 在 XMind 改大纲,上传到平台一键同步                │
│   详见: docs/09-CONTENT-SYNC.md                            │
├────────────────────────────────────────────────────────────┤
│ 切片 3: 内容承载 + 视频 + 工作台跳转 (3-4 天)              │
│   验收: 节点能挂视频/图文,学员能看,能跳转外部工作台         │
├────────────────────────────────────────────────────────────┤
│ 切片 4: 学习进度 + 作品提交        (2-3 天)                │
│   验收: 学习行为留痕,作品提交+人工审核流程跑通             │
├────────────────────────────────────────────────────────────┤
│ 切片 5: 润色 + 预留位置 + 灰度    (2-3 天)                 │
│   验收: AI 助教/付费等占位完整,产品形态完整                │
└────────────────────────────────────────────────────────────┘
                总计:13-19 天,约 2.5-4 周
```

## 三、切片 1:地基 + Hello World

**目标**:跑通"前端 → 后端 → 数据库"的最短链路,定下所有规范。

### 任务清单

#### 后端
- [ ] 创建 Maven 多模块工程骨架(common/core/admin/student/ai)
- [ ] 配置 Spring Boot 3.2 + Java 21
- [ ] 集成 MyBatis-Plus 3.5
- [ ] 集成 Knife4j 4.x(接口文档)
- [ ] 集成 Lombok、Hutool
- [ ] 统一返回 `ApiResponse<T>`
- [ ] 全局异常处理 `GlobalExceptionHandler`
- [ ] 全局参数校验
- [ ] PostgreSQL 16 + Docker Compose 启动脚本
- [ ] 集成 Flyway,执行 V1__init_extensions.sql(只装扩展)
- [ ] 写一张测试表 `health_check`
- [ ] 实现 `GET /api/health` 接口(查表 → 返回 "OK")

#### 前端
- [ ] 创建 Vite + Vue 3 + Element Plus 工程(admin-web)
- [ ] 配置 Pinia、Vue Router、Axios
- [ ] 统一 Axios 拦截器(处理 ApiResponse)
- [ ] 首页调用 `/api/health` 显示数据库连接状态

#### Docker
- [ ] `docker-compose.yml` 包含 PostgreSQL + Redis
- [ ] 一键启动脚本 `start.sh`

### 验收标准

```bash
# 1. 启动数据库
docker-compose up -d

# 2. 启动后端
mvn spring-boot:run -pl platform-admin

# 3. 启动前端
cd frontend/admin-web && npm run dev

# 4. 浏览器打开 http://localhost:5173
#    看到"数据库连接正常: 2026-05-21 14:30:00"
```

### 产出物

- 一份能跑的 Spring Boot 工程
- 一个简单的 Vue 后台首页
- Docker 开发环境
- 所有规范文档(更新 PROJECT_RULES.md)

---

## 四、切片 2:课程树最小可用

**目标**:能在后台创建/编辑/删除课程节点,学员端能看到树形结构。

### 任务清单

#### 后端
- [ ] Flyway 迁移:`V2__create_core_tables.sql`(course_node 表)
- [ ] `CourseNode` Entity + Mapper + Service
- [ ] **ltree 路径自动维护**(核心难点!)
- [ ] 接口:`GET /admin/node/tree`、`POST /admin/node`、`PUT /admin/node/{id}`、`DELETE /admin/node/{id}`
- [ ] 接口:`POST /admin/node/sort`、`POST /admin/node/{id}/move`
- [ ] 接口:`GET /api/kb/tree`、`GET /api/kb/node/{id}/children`
- [ ] 插入测试数据(7 大主线)

#### 前端
- [ ] 运营后台:课程树管理页(`el-tree` 组件)
  - 支持新建、编辑、删除、拖拽排序
  - 支持移动节点到其他父级
- [ ] 学员端工程初始化(可以新建 `student-web` Vue 工程)
- [ ] 学员端:课程树展示页(只读)

### 验收标准

1. 后台新建一个节点"1.1 阅读理解剧本"作为"1. 了解制作全流程"的子节点
2. 后台拖拽调整顺序、移动到其他父级
3. 前台课程树立即反映变化
4. ltree path 自动正确维护

### 不做什么

- 不做内容承载(下个切片)
- 不做权限校验(后期)
- 用户固定为 `user_id=1`

---

## 五、切片 2.5:XMind 大纲同步 ★新增

**目标**:运营同学在 XMind 里改大纲,一键同步到平台,告别手工录入。

> **完整方案见 `docs/09-CONTENT-SYNC.md`**,本节只是任务清单。

### 任务清单

#### 后端
- [ ] 加表迁移 `V5__add_xmind_sync.sql`
  - `course_node` 加 `xmind_last_sync_at`、`xmind_source_hash` 字段
  - 新增 `xmind_sync_history` 表
- [ ] 实现 `XmindParser` 工具类
  - 解压 .xmind 文件(本质是 ZIP)
  - 解析 `content.json`
  - 输出 `XmindNode` 树形对象
  - **支持从标题中提取 `[#数字]` 格式的 ID**
- [ ] 实现 `NodeDiffService`
  - 输入:XmindNode 树 + 数据库当前树
  - 输出:DiffResult(add/modify/delete/move 四个列表)
  - 检测删除影响:统计 `learning_progress` 表中受影响的学员数
- [ ] 实现 `XmindSyncService`
  - `preview`:解析 + diff + 暂存到 Redis(30 分钟过期)
  - `confirm`:从 Redis 取 diff,在事务中执行同步,记录历史
  - `export`:数据库 → XMind 文件(自动给每个节点的标题加 `[#id]`)
  - `rollback`:从快照恢复
- [ ] Controller 5 个接口(见 `docs/04-API-SPEC.md`)
- [ ] 加分布式锁(Redis),防止并发同步

#### 前端(运营后台)
- [ ] 新增"大纲同步"菜单
- [ ] 文件上传组件
- [ ] Diff 预览页:
  - 分类展示:🟢 新增 / 🟡 修改 / 🟡 移动 / 🔴 删除
  - 删除操作必须勾选确认框
  - 删除会显示受影响的学员数
- [ ] 二次确认对话框
- [ ] 同步成功后,提供"下载带 ID 的 XMind 文件"链接
- [ ] 同步历史页 + 回滚按钮
- [ ] "一键导出当前 XMind"按钮

### 验收标准

1. 在 XMind 里维护好课程大纲(可以新建,也可以从平台导出后修改)
2. 上传 .xmind 文件 → 看到清晰的 diff 预览
3. 勾选确认 → 数据库正确更新
4. 下载新的 XMind 文件,标题里都带了 `[#id]`
5. 再次修改 XMind,再次同步 → ID 能正确匹配,改名不丢失
6. 同步历史可查、可回滚

### 不做什么

- 不做 Markdown/OPML 导入(本期只支持 .xmind)
- 不做 WebDAV 自动同步
- 不做双向同步(只支持 XMind → 平台,不支持反向)
- 不做 AI 辅助补全(后期可加)

### 关键工程提醒

- XMind 文件本质是 ZIP,用 `org.apache.commons.compress` 解压
- `content.json` 用 Jackson 解析
- diff 数据**暂存 Redis 不存库**,避免脏数据
- 快照存 JSONB,回滚时按快照重建,**不要做"反向 diff"**

---

## 六、切片 3:内容承载 + 视频 + 工作台跳转

**目标**:节点能挂视频和图文,学员能看,能点跳转外部工作台。

### 任务清单

#### 后端
- [ ] `node_content` 表迁移
- [ ] `tool_redirect_log` 表迁移
- [ ] Content CRUD 完整实现
- [ ] **腾讯云 VOD 集成**:
  - 获取上传签名接口
  - 上传成功回调接口
  - SDK 集成、参数配置
- [ ] 工作台跳转接口 + 埋点日志

#### 前端
- [ ] 运营后台:内容编辑器
  - 视频上传组件(对接 VOD 直传)
  - Markdown 编辑器(推荐 `md-editor-v3`)
  - 工作台 URL 配置表单
- [ ] 学员端:节点详情页
  - 腾讯云 VOD 播放器集成
  - Markdown 渲染
  - **"动手实操"按钮**(核心体验)

### 验收标准

1. 后台给"4. 视频生成"上传一段教学视频
2. 后台添加一段图文教程
3. 后台配置"去即梦实操"按钮(URL=https://jimeng.jianying.com/)
4. 学员端能看到视频、读图文、点击跳转
5. 跳转后 `tool_redirect_log` 有记录

---

## 七、切片 4:学习进度 + 作品提交

**目标**:学员的学习行为有留痕,能提交作品并经过老师审核。

### 任务清单

#### 后端
- [ ] `learning_progress` 表迁移
- [ ] `student_work` 表迁移
- [ ] 进度接口:start/heartbeat/complete/me
- [ ] 作品接口:submit/me/featured/{id}
- [ ] 审核接口:pending/approve/reject/feature

#### 前端
- [ ] 学员端:节点详情页加入进度上报
- [ ] 学员端:视频续播
- [ ] 学员端:"提交作品"按钮 + 表单
- [ ] 学员端:"我的作品"页面
- [ ] 运营后台:作品审核工作台

### 验收标准

1. 学员看视频时,进度自动上报,刷新页面后能续播
2. 学员提交作品,后台显示"待审核"
3. 老师审核通过/驳回,学员能看到状态
4. 优秀作品出现在"优秀案例"页

---

## 八、切片 5:润色 + 预留位置 + 灰度

**目标**:所有预留功能位置占好坑,产品形态完整,可以灰度上线。

### 任务清单

- [ ] AI 助教按钮(显示"开发中",调用 `/api/ai/chat` 返回 501)
- [ ] 所有预留表全部创建(`V3__create_reserved_tables.sql`)
- [ ] 登录占位(可以做个假登录,固定用户)
- [ ] 全链路 e2e 测试
- [ ] Bug 修复
- [ ] 部署文档
- [ ] README 完善

### 验收标准

整个产品形态完整,可以邀请 10-20 个种子用户内测。

---

## 九、对 Claude Code 的硬要求

### 1. 每个切片单独 Git 分支

```bash
git checkout -b feature/slice-1-foundation
# 完成后
git checkout main && git merge feature/slice-1-foundation
```

### 2. 每个切片完成后必须做的 3 件事

1. **跑通端到端**:从前端点一下,到数据库有数据
2. **更新 `docs/06-PROGRESS.md`**:登记本切片产出
3. **写切片 README**:`docs/slices/slice-N-README.md`,记录这一切片做了什么、怎么跑、有哪些已知问题

### 3. 遇到问题先问,不要硬猜

如果切片中遇到设计上的不确定(比如"用 JPA 还是 MyBatis-Plus"),**先停下来问用户**,不要自作主张。

### 4. 不要超前完成

每个切片**只做计划内的事**。不要因为"顺手"就把下个切片的功能也做了——会破坏后续切片的独立性。

### 5. 不要追求 100% 测试覆盖

MVP 阶段,只测**关键的 Controller 接口**。Service 层覆盖核心逻辑即可。
