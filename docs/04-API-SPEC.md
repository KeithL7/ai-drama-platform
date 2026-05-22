# 04 - API 接口规范

## 一、通用规范

### 统一返回结构

所有接口必须返回 `ApiResponse<T>`:

```json
{
  "code": 0,              // 0 = 成功,非 0 = 错误码
  "message": "success",   // 提示信息
  "data": { ... },        // 业务数据
  "timestamp": 1716290000000
}
```

**Java 实现**:
```java
@Data
public class ApiResponse<T> {
    private int code;
    private String message;
    private T data;
    private long timestamp = System.currentTimeMillis();

    public static <T> ApiResponse<T> success(T data) { ... }
    public static <T> ApiResponse<T> error(int code, String msg) { ... }
}
```

### 错误码规范

| 范围 | 含义 |
|------|------|
| 0 | 成功 |
| 1000-1999 | 通用错误(参数、权限) |
| 2000-2999 | 课程树相关 |
| 3000-3999 | 内容相关 |
| 4000-4999 | 进度相关 |
| 5000-5999 | 作品相关 |
| 9000-9999 | 系统错误 |
| 501 | 功能未开放(AI 助教用) |

### 路径规范

- 学员端:`/api/...`
- 运营后台:`/admin/...`
- 路径用 kebab-case:`/api/kb/node-children`

### 分页规范

请求:`?page=1&size=20`
返回:
```json
{
  "code": 0,
  "data": {
    "records": [...],
    "total": 100,
    "page": 1,
    "size": 20
  }
}
```

## 二、本期开发接口清单

### 学员端 API

#### 课程浏览

```
GET /api/kb/tree
说明:获取完整课程树(只返回启用的节点)
响应:[{ id, title, nodeType, children: [...] }, ...]

GET /api/kb/node/{id}
说明:获取节点详情(含所有内容块)
响应:{ id, title, subtitle, contents: [...], externalToolUrl, ... }

GET /api/kb/node/{id}/children
说明:获取直接子节点列表
响应:[{ id, title, nodeType, hasChildren }, ...]

GET /api/kb/node/{id}/path
说明:获取从根到当前节点的面包屑路径
响应:[{ id, title }, ...]
```

#### 学习进度

```
POST /api/progress/start
请求:{ nodeId }
说明:开始学习节点(创建/更新 progress 记录)

POST /api/progress/heartbeat
请求:{ nodeId, durationDelta, position }
说明:学习心跳(每 30 秒上报一次)

POST /api/progress/complete
请求:{ nodeId }
说明:标记节点完成

GET /api/progress/me
说明:获取我的学习进度概览
响应:{ totalNodes, completedNodes, learningNodes, totalMinutes }

GET /api/progress/me/node/{id}
说明:获取某节点的我的进度
```

#### 学员作品

```
POST /api/work/submit
请求:{ nodeId, title, videoUrl, videoCover, description }
说明:提交作品

GET /api/work/me?page=1&size=20
说明:我的作品列表

GET /api/work/{id}
说明:作品详情(包含审核结果)

GET /api/work/featured?page=1&size=20
说明:优秀作品展示(无需登录可看)
```

#### 工作台跳转

```
GET /api/tool/redirect/{nodeId}
说明:获取节点关联的工作台 URL(同时记录跳转日志)
响应:{ toolName, toolUrl, toolIcon }
```

#### 视频上传(用户作品)

```
GET /api/vod/upload-signature
说明:获取腾讯云 VOD 上传签名
响应:{ signature, expireTime }
```

#### AI 助教(预留)

```
POST /api/ai/chat
请求:{ nodeId, message, sessionId? }
响应:501 错误,提示"AI 助教功能即将上线"

GET /api/ai/sessions
响应:501

GET /api/ai/session/{id}/messages
响应:501
```

### 运营后台 API

#### 节点管理

```
GET /admin/node/tree
说明:获取完整树(含禁用节点)

POST /admin/node
请求:{ parentId, nodeType, title, subtitle, sortOrder, ... }
说明:新建节点

PUT /admin/node/{id}
请求:同上(字段全量更新)
说明:更新节点

DELETE /admin/node/{id}
说明:软删除节点(同时软删所有子节点)

POST /admin/node/sort
请求:[{ id, sortOrder }, ...]
说明:批量调整同级排序

POST /admin/node/{id}/move
请求:{ newParentId }
说明:移动节点到新父节点(自动更新所有子节点 path)

PUT /admin/node/{id}/toggle
请求:{ isEnabled }
说明:启用/禁用节点
```

#### 内容管理

```
POST /admin/content
请求:{ nodeId, contentType, sortOrder, title, ... }
说明:新增内容块

PUT /admin/content/{id}
说明:更新内容块

DELETE /admin/content/{id}
说明:软删除

POST /admin/content/sort
请求:[{ id, sortOrder }, ...]
说明:同节点内容块排序

GET /admin/content/by-node/{nodeId}
说明:获取节点下所有内容块
```

#### 视频上传(管理后台)

```
GET /admin/vod/upload-signature
说明:获取上传签名

POST /admin/vod/callback
说明:腾讯云 VOD 上传成功回调(配置在腾讯云控制台)
```

#### 作品审核

```
GET /admin/work/pending?page=1&size=20
说明:待审核列表

GET /admin/work/all?status=&page=1&size=20
说明:全部作品(可按状态筛选)

POST /admin/work/{id}/approve
请求:{ comment? }
说明:审核通过

POST /admin/work/{id}/reject
请求:{ comment }
说明:审核驳回

POST /admin/work/{id}/feature
请求:{ isFeatured }
说明:设为/取消优秀案例
```

#### XMind 大纲同步(切片 2.5,详见 09-CONTENT-SYNC.md)

```
POST /admin/sync/xmind/preview
说明:上传 .xmind 文件,返回 diff 预览
参数:multipart/form-data file=<文件>
响应:{ previewId, diff: { add, modify, delete, move } }

POST /admin/sync/xmind/confirm
说明:确认执行同步
请求:{ previewId, approveAdd, approveModify, approveDelete, approveMove }
响应:{ addedCount, modifiedCount, downloadUrl }

GET /admin/sync/xmind/export
说明:导出当前数据库为 XMind 文件
响应:文件下载(.xmind)

GET /admin/sync/xmind/history
说明:同步历史列表

POST /admin/sync/xmind/rollback/{historyId}
说明:回滚到某次同步前的状态
```

#### 数据统计(可选,后期补)

```
GET /admin/stats/overview
说明:平台概览数据

GET /admin/stats/tool-redirect
说明:工作台跳转统计(为后期 Agent 设计提供数据)
```

## 三、接口文档自动化

使用 **Knife4j 4.x** 自动生成接口文档:

```yaml
# application.yml
knife4j:
  enable: true
  setting:
    language: zh_cn
    swagger-model-name: 实体类列表
```

每个 Controller、方法、参数都要加 Swagger 注解:

```java
@Tag(name = "课程节点", description = "学员端课程浏览接口")
@RestController
@RequestMapping("/api/kb")
public class KbNodeController {

    @Operation(summary = "获取完整课程树")
    @GetMapping("/tree")
    public ApiResponse<List<NodeTreeVO>> getTree() { ... }
}
```

## 四、对 Claude Code 的约束

1. **所有接口必须有 Swagger 注解**,方便自测
2. **统一返回结构,统一异常处理**,不要在 Controller 里手动 try-catch
3. **DTO/VO 命名清晰**:
   - `XxxDTO`:接收请求参数
   - `XxxVO`:返回响应数据
   - `XxxEntity`:数据库实体
4. **接口参数必须用 `@Valid` 校验**,不要在 Service 里写一堆 if
5. **预留接口要真的实现**,返回 501 错误,**不要直接 TODO**(否则前端没法做 UI 占位)
