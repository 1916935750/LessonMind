# LessonMind Frontend

这是 LessonMind 的 Vue 3 前端项目，提供登录注册、教案上传、文件列表、文件预览、解析中心和详情展示。

默认登录信息会自动填充：

```text
账号：admin
密码：Admin@123456
```

## 技术栈

- Vue 3
- Vite
- lucide-vue-next
- Fetch API
- JWT Token 本地存储

## 页面

- 登录页：默认账号密码自动填充，支持显示/隐藏密码。
- 注册页：校验账号格式、密码强度和确认密码。
- 工作台：展示统计数据、最近上传和状态分布。
- 上传教案：上传 PDF、DOC、DOCX，上传人由后端根据 JWT 自动识别。
- 文件列表：查看详情、预览文件、发起 AI 解析。
- 文件删除：支持单条删除、勾选、全选当前页和批量删除。
- 解析中心：查看解析状态和解析结果。
- 文件详情：展示文件元信息和 AI 解析结果。
- 预览模态框：PDF 内嵌预览，DOC/DOCX 提供新窗口打开。
- 解析弹窗：解析中显示等待状态，完成后展示成功提示。

## 启动

请先启动后端服务，后端默认地址为 `http://localhost:8080`。

```bash
npm install
npm run dev
```

前端默认地址：

```text
http://localhost:5173
```

## 接口代理

`vite.config.js` 已配置：

```js
server: {
  port: 5173,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

前端会在业务请求中自动携带：

```text
Authorization: Bearer <token>
```

PDF 预览通过 iframe 加载，无法直接设置请求头，因此预览 URL 会附带 `token` 查询参数。

## 删除功能

文件列表页支持：
- 点击单条记录右侧删除图标删除该文件。
- 勾选多条记录后点击“删除选中”批量删除。
- 表头复选框可全选当前页可删除记录。
- `PARSING` 状态文件不允许删除。

删除成功后前端会自动刷新文件列表；如果当前详情页文件被删除，会返回文件列表页。

## 构建

```bash
npm run build
```
