# LessonMind 教案文件上传与 AI 辅助解析系统

LessonMind 是一个前后端分离项目。后端基于 Spring Boot 3.x，负责登录注册、JWT 鉴权、文件上传、本地存储、文件预览、AI mock 解析、数据库管理和操作日志；前端基于 Vue 3 + Vite，提供登录注册、工作台、上传、文件列表、解析中心、详情页和 PDF 预览模态框。

默认账号：

```text
账号：admin
密码：Admin@123456
```

## 技术栈

后端：
- Java 17
- Spring Boot 3.x
- Maven
- MySQL 8.x
- MyBatis-Plus
- Lombok
- Knife4j / Swagger OpenAPI 3
- JWT
- 本地磁盘文件存储

前端：
- Vue 3
- Vite
- lucide-vue-next
- Fetch API
- Vite Proxy

## 功能说明

- 登录注册，JWT 校验业务接口。
- 默认账号自动初始化到数据库。
- 密码使用盐值和哈希保存，不保存明文，不做可逆解密。
- 注册时校验账号格式、密码强度和确认密码。
- 上传 PDF、DOC、DOCX 教案文件，最大 50MB。
- 上传人自动记录为当前登录用户。
- 文件保存到本地 `uploads/`，服务端文件名使用 UUID 避免冲突。
- 分页查询文件列表，查看文件详情和解析状态。
- 删除单个文件或批量删除文件，删除时同步清理解析结果和本地文件。
- PDF 支持前端模态框预览，DOC/DOCX 按浏览器能力打开或下载。
- 发起 AI mock 解析，生成标题、年级、学科、3-5 个教学目标、3-5 个关键词和较完整摘要。
- mock 解析支持延迟配置，前端会弹出“正在解析中”的友好提示。
- 记录登录、注册、上传、列表查询、详情查看、预览和解析等操作日志。

## 项目结构

```text
LessonMind
├── frontend/                 # Vue 3 前端
├── sql/
│   └── init.sql              # MySQL 初始化 SQL
├── src/main/java/com/example/lessonai
│   ├── common                # 统一响应、登录上下文
│   ├── config                # JWT、Knife4j、MyBatis-Plus、Jackson、业务配置
│   ├── controller            # REST API
│   ├── dto                   # 请求和内部传输对象
│   ├── entity                # 数据库实体
│   ├── enums                 # 文件状态枚举
│   ├── exception             # 业务异常和全局异常处理
│   ├── mapper                # MyBatis-Plus Mapper
│   ├── service               # 服务接口
│   ├── service.impl          # 服务实现
│   ├── util                  # JWT 和密码工具
│   └── vo                    # API 返回对象
├── src/main/resources/application.yml
├── pom.xml
└── README.md
```

## 数据库初始化

执行：

```bash
mysql -uroot -p < sql/init.sql
```

SQL 会创建：
- `sys_user`：系统用户表。
- `operation_log`：操作日志表。
- `lesson_file`：教案文件表。
- `lesson_parse_result`：AI 解析结果表。

SQL 会插入默认账号 `admin / Admin@123456`。数据库中保存的是盐值和哈希，不保存明文密码。

## 关键配置

配置文件：`src/main/resources/application.yml`

```yaml
server:
  port: 8080

lesson:
  upload-dir: uploads
  jwt:
    secret: ${LESSON_JWT_SECRET:}
    expire-hours: 24
  ai:
    mock: true
    model-name: mock-lesson-parser-v1
    mock-delay-ms: 3000
```

说明：
- `lesson.upload-dir`：本地上传目录。
- `lesson.jwt.secret`：JWT 签名密钥，生产环境必须替换。
- `lesson.jwt.expire-hours`：Token 有效期，单位小时。
- `lesson.ai.mock`：是否启用 mock AI。
- `lesson.ai.mock-delay-ms`：mock 解析延迟，单位毫秒。

## 启动方式

后端：

```bash
mvn clean package
mvn spring-boot:run
```

前端：

```bash
cd frontend
npm install
npm run dev
```

访问：
- 前端：`http://localhost:5173`
- Knife4j：`http://localhost:8080/doc.html`
- Swagger UI：`http://localhost:8080/swagger-ui.html`

## 后端接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/auth/login` | 登录 |
| POST | `/api/auth/register` | 注册 |
| GET | `/api/auth/me` | 当前登录用户 |
| POST | `/api/files/upload` | 上传文件 |
| GET | `/api/files?page=1&size=10` | 分页查询文件列表 |
| GET | `/api/files/{id}` | 查询文件详情和解析结果 |
| GET | `/api/files/{id}/preview` | 预览或打开文件 |
| POST | `/api/files/{id}/parse` | 发起 AI 解析 |
| DELETE | `/api/files/{id}` | 删除单个文件 |
| POST | `/api/files/batch-delete` | 批量删除文件 |

除登录和注册外，业务接口都需要携带：

```text
Authorization: Bearer <token>
```

PDF 预览用于 iframe 时，也支持：

```text
/api/files/{id}/preview?token=<token>
```

## 前端页面

- 登录页：默认填充账号密码，支持显示/隐藏密码。
- 注册页：校验账号、密码强度和确认密码，注册成功后自动登录。
- 工作台：展示文件总数、已解析、待解析、最近上传和状态分布。
- 上传教案：上传人自动使用当前登录用户。
- 文件列表：查看详情、预览文件、发起解析。
- 文件删除：支持单个删除和勾选批量删除，解析中的文件不能删除。
- 解析中心：集中查看解析状态和解析结果。
- 文件详情：展示文件元信息和 AI 解析结果。
- 文件预览：PDF 模态框内嵌预览。
- 解析弹窗：解析中展示等待框，完成后展示友好提示。

## 自测命令

登录：

```bash
curl -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"admin\",\"password\":\"Admin@123456\"}"
```

注册：

```bash
curl -X POST "http://localhost:8080/api/auth/register" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"teacher01\",\"nickname\":\"语文老师\",\"password\":\"Teacher@123\",\"confirmPassword\":\"Teacher@123\"}"
```

上传文件：

```bash
curl -X POST "http://localhost:8080/api/files/upload" \
  -H "Authorization: Bearer <token>" \
  -F "file=@demo.pdf;type=application/pdf"
```

查询列表：

```bash
curl -H "Authorization: Bearer <token>" \
  "http://localhost:8080/api/files?page=1&size=10"
```

查询详情：

```bash
curl -H "Authorization: Bearer <token>" \
  "http://localhost:8080/api/files/{fileId}"
```

预览文件：

```bash
curl -L "http://localhost:8080/api/files/{fileId}/preview?token=<token>" -o preview.pdf
```

发起解析：

```bash
curl -X POST "http://localhost:8080/api/files/{fileId}/parse" \
  -H "Authorization: Bearer <token>"
```

删除单个文件：

```bash
curl -X DELETE "http://localhost:8080/api/files/{fileId}" \
  -H "Authorization: Bearer <token>"
```

批量删除文件：

```bash
curl -X POST "http://localhost:8080/api/files/batch-delete" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d "{\"ids\":[\"文件ID1\",\"文件ID2\"]}"
```

删除说明：
- 删除文件会同步删除解析结果和本地上传文件。
- 文件状态为 `PARSING` 时不允许删除。
- 删除操作会写入 `operation_log`。

## AI 工具使用说明

本项目开发过程中使用了 ChatGPT / Codex 辅助生成项目结构、接口代码、登录注册流程、JWT 校验、前端页面、README 初稿和自测用例。本人对生成代码进行了人工检查，重点检查了文件类型校验、文件大小限制、数据库字段设计、异常处理、接口返回结构、Long ID 序列化、文件预览接口、登录态校验、密码哈希、操作日志、mock AI 解析逻辑和前端交互流程。

当前 AI 解析使用 mock，是因为项目重点是验证前后端流程、模块设计和接口能力，不依赖真实大模型账号、网络环境或 API Key。mock 摘要根据文件名、年级和学科模板生成，不会真正读取文件正文。后续可新增真实实现类并实现 `AiLessonParserService#parse`，先通过 PDF/DOC/DOCX 文本提取读取教案内容，再调用 OpenAI、通义千问、文心一言或 Kimi 等模型接口生成真正基于正文的解析结果。
