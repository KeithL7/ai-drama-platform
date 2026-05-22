# 07 - 编码规范(项目宪法)

> **这是项目最重要的约束文档**。Claude Code 在每次开发前必须读一遍。任何代码都必须遵守。

## 一、Java 后端规范

### 包结构

```
com.aidrama
├── common                          ← platform-common 模块
│   ├── result                      ← 统一返回
│   │   ├── ApiResponse.java
│   │   └── PageResponse.java
│   ├── exception                   ← 异常体系
│   │   ├── BusinessException.java
│   │   ├── ErrorCode.java
│   │   └── GlobalExceptionHandler.java
│   ├── constant                    ← 常量
│   ├── utils                       ← 工具类
│   ├── config                      ← 通用配置
│   └── annotation                  ← 自定义注解
│
├── core                            ← platform-core 模块
│   └── {模块名}                     ← kb/content/progress/work/tool
│       ├── controller             (仅 admin/student 模块有)
│       ├── service
│       │   ├── XxxService.java     ← 接口
│       │   └── impl
│       │       └── XxxServiceImpl.java
│       ├── mapper
│       │   └── XxxMapper.java
│       ├── entity                  ← 数据库实体
│       │   └── XxxEntity.java
│       ├── dto                     ← 请求 DTO
│       │   └── XxxCreateDTO.java
│       └── vo                      ← 响应 VO
│           └── XxxVO.java
│
├── admin                           ← platform-admin 模块
│   ├── AdminApplication.java
│   └── controller
│       └── XxxAdminController.java
│
└── student                         ← platform-student 模块
    ├── StudentApplication.java
    └── controller
        └── XxxController.java
```

### 命名规范

| 类型 | 规范 | 示例 |
|------|------|------|
| 包名 | 全小写 | `com.aidrama.core.kb` |
| 类名 | 大驼峰 | `CourseNodeService` |
| 方法名 | 小驼峰 | `getNodeTree()` |
| 常量 | 全大写下划线 | `MAX_TREE_DEPTH` |
| 数据库表 | snake_case | `course_node` |
| 数据库字段 | snake_case | `created_at` |
| Java 字段 | 小驼峰 | `createdAt` |
| URL 路径 | kebab-case | `/api/kb/node-children` |

### 类命名后缀

- Controller:`XxxController`、`XxxAdminController`
- Service:`XxxService`(接口)、`XxxServiceImpl`(实现)
- Mapper:`XxxMapper`
- Entity:`XxxEntity`(对应数据库表)
- DTO:`XxxCreateDTO`、`XxxUpdateDTO`、`XxxQueryDTO`(接收请求)
- VO:`XxxVO`、`XxxDetailVO`、`XxxListVO`(返回响应)
- 异常:`XxxException`
- 工具类:`XxxUtils`
- 配置:`XxxConfig`

### Controller 规范

```java
@Tag(name = "课程节点", description = "学员端课程浏览")
@RestController
@RequestMapping("/api/kb")
@RequiredArgsConstructor
@Slf4j
public class CourseNodeController {

    private final CourseNodeService courseNodeService;

    @Operation(summary = "获取完整课程树")
    @GetMapping("/tree")
    public ApiResponse<List<CourseNodeTreeVO>> getTree() {
        return ApiResponse.success(courseNodeService.getTree());
    }

    @Operation(summary = "获取节点详情")
    @GetMapping("/node/{id}")
    public ApiResponse<CourseNodeDetailVO> getDetail(
            @Parameter(description = "节点ID") @PathVariable Long id) {
        return ApiResponse.success(courseNodeService.getDetail(id));
    }
}
```

**Controller 红线**:
- ❌ 不要 try-catch 业务异常(全局异常处理统一处理)
- ❌ 不要在 Controller 里写业务逻辑
- ❌ 不要直接调 Mapper
- ✅ 只做参数接收、调用 Service、返回结果

### Service 规范

```java
public interface CourseNodeService {
    List<CourseNodeTreeVO> getTree();
    CourseNodeDetailVO getDetail(Long id);
    Long create(CourseNodeCreateDTO dto);
    void update(Long id, CourseNodeUpdateDTO dto);
    void delete(Long id);
    void move(Long id, Long newParentId);
}

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseNodeServiceImpl implements CourseNodeService {

    private final CourseNodeMapper courseNodeMapper;

    @Override
    public List<CourseNodeTreeVO> getTree() {
        // 业务逻辑
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CourseNodeCreateDTO dto) {
        // 1. 校验父节点存在
        // 2. 插入节点
        // 3. 维护 ltree path
        // 4. 返回 id
    }
}
```

**Service 红线**:
- ✅ 写业务接口 + 实现类两个文件
- ✅ 写操作必须 `@Transactional`
- ✅ 用 `@Slf4j` 打关键日志
- ❌ 不要在接口上加 `@Transactional`(放实现类)

### 异常处理规范

```java
// 业务异常
throw new BusinessException(ErrorCode.NODE_NOT_FOUND);

// 全局异常处理(common 模块)
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ApiResponse<?> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return ApiResponse.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<?> handleValidException(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return ApiResponse.error(1001, msg);
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<?> handleException(Exception e) {
        log.error("系统异常", e);
        return ApiResponse.error(9999, "系统错误,请联系管理员");
    }
}
```

### 参数校验规范

```java
@Data
public class CourseNodeCreateDTO {
    @NotNull(message = "父节点ID不能为空(根节点传0)")
    private Long parentId;

    @NotBlank(message = "节点标题不能为空")
    @Size(max = 200, message = "标题不能超过200字")
    private String title;

    @NotBlank(message = "节点类型不能为空")
    @Pattern(regexp = "category|chapter|section|leaf", message = "节点类型不合法")
    private String nodeType;

    @Size(max = 500)
    private String subtitle;
}

// Controller 中用 @Valid 触发校验
public ApiResponse<Long> create(@Valid @RequestBody CourseNodeCreateDTO dto) { ... }
```

### MyBatis-Plus 规范

```java
// Entity
@Data
@TableName("course_node")
public class CourseNodeEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long parentId;
    private String path;        // ltree 在 PG 中用 String 接收
    private String nodeType;
    private String title;
    // ...

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic   // 软删除
    private LocalDateTime deletedAt;
}

// Mapper
public interface CourseNodeMapper extends BaseMapper<CourseNodeEntity> {
    // 通用 CRUD 不用写,复杂查询写 XML

    List<CourseNodeEntity> selectDescendants(@Param("path") String path);
}
```

**MyBatis-Plus 红线**:
- ✅ 软删除统一用 `deleted_at`(时间戳),不用 `deleted` 布尔
- ✅ 公共字段用 MetaObjectHandler 自动填充
- ✅ ltree 操作写 XML SQL(用 `${path}` 而非 `#{path}`,因为是 PG 函数参数)

## 二、前端规范(Vue 3)

### 目录结构

```
admin-web/
├── src/
│   ├── api/                ← 接口封装
│   │   ├── kb.ts
│   │   └── content.ts
│   ├── components/         ← 通用组件
│   ├── views/              ← 页面
│   │   ├── kb/
│   │   │   ├── NodeManage.vue
│   │   │   └── NodeEdit.vue
│   │   └── content/
│   ├── stores/             ← Pinia stores
│   ├── router/
│   ├── utils/
│   │   └── request.ts      ← Axios 封装
│   └── main.ts
└── vite.config.ts
```

### 命名规范

- 组件文件:大驼峰 `NodeManage.vue`
- 组件名:大驼峰 `<NodeManage />`
- 路由路径:kebab-case `/kb/node-manage`
- API 文件:小驼峰 `kb.ts`

### API 封装规范

```typescript
// api/kb.ts
import request from '@/utils/request'

export interface NodeTreeItem {
  id: number
  title: string
  nodeType: string
  children?: NodeTreeItem[]
}

export const getNodeTree = () => {
  return request.get<NodeTreeItem[]>('/admin/node/tree')
}

export const createNode = (data: NodeCreateDTO) => {
  return request.post<number>('/admin/node', data)
}
```

### 组件规范

```vue
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getNodeTree, type NodeTreeItem } from '@/api/kb'

const treeData = ref<NodeTreeItem[]>([])
const loading = ref(false)

const loadTree = async () => {
  loading.value = true
  try {
    treeData.value = await getNodeTree()
  } finally {
    loading.value = false
  }
}

onMounted(loadTree)
</script>

<template>
  <div v-loading="loading">
    <el-tree :data="treeData" />
  </div>
</template>
```

## 三、Git 规范

### 分支命名

- `main`:主分支(只接受合并)
- `feature/slice-N-{name}`:切片开发分支
- `fix/{issue}`:bug 修复
- `docs/{name}`:文档更新

### Commit 规范

```
<type>(<scope>): <subject>

<body>
```

**type**:`feat`、`fix`、`docs`、`refactor`、`test`、`chore`

**示例**:
```
feat(kb): 实现课程节点树形查询接口

- 实现 GET /admin/node/tree
- 使用 ltree 优化查询性能
- 添加 Knife4j 接口文档

切片 2 进度: 30%
```

## 四、注释规范

### Java
- 所有 public 方法必须有 Javadoc
- 复杂业务逻辑必须有行内注释解释"为什么这样做"
- 不要写"是什么"的注释(代码本身就说明了)

### Vue
- 复杂逻辑的 `<script>` 加注释
- 组件 props 必须写类型和说明

## 五、禁止事项(硬红线)

1. ❌ 不要在 Controller 写业务逻辑
2. ❌ 不要直接 catch 业务异常
3. ❌ 不要硬编码错误码(用 ErrorCode 枚举)
4. ❌ 不要用 `System.out.println`(用 `log.info`)
5. ❌ 不要写 TODO 注释而不实现(预留功能用 501 错误)
6. ❌ 不要修改本文档约定的包路径
7. ❌ 不要跳过单元测试(关键 Service 必须测)
8. ❌ 不要把密码/秘钥硬编码(用配置文件 + 环境变量)
9. ❌ 不要超出当前切片范围
10. ❌ 不要修改已合并到 main 的旧代码(除非是 bug)
