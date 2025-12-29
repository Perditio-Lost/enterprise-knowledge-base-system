# 企业知识库系统

## 核心功能

### 文件上传管理

#### 1. 文件上传功能
- 支持多格式文件（PDF, DOC, DOCX, XLS, XLSX, PPT, PPTX, TXT, HTML, XML, MD等）上传
- 文件解析并存储到数据库和Redis
- 用户身份验证和文件归属管理

#### 2. 文件列表功能
- 查看当前用户上传的文件列表
- 显示文件基本信息（标题、类型、大小、上传时间）

#### 3. Redis缓存机制
- 上传的文件内容同时存储到数据库和Redis
- Redis中使用`file:doc:{documentId}`格式的键存储文件内容
- 设置30天过期时间，避免缓存过多过期数据

## API 接口

### 上传文件
```
POST /api/fileupload/upload
Content-Type: multipart/form-data
```

**请求参数:**
- file: 上传的文件
- username: 当前用户名

**响应:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "title": "文件标题",
    "content": "文件内容",
    "originalFilename": "original.txt",
    "fileType": "txt",
    "fileSize": 1024,
    "uploadTime": "2025-12-27T10:00:00+08:00",
    "uploadedBy": "username"
  }
}
```

### 获取文件列表
```
GET /api/fileupload/list?username={username}
```

**响应:**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "title": "文件标题",
      "content": "文件内容",
      "originalFilename": "original.txt",
      "fileType": "txt",
      "fileSize": 1024,
      "uploadTime": "2025-12-27T10:00:00+08:00",
      "uploadedBy": "username"
    }
  ]
}
```

### Redis验证接口
```
GET /api/redis-verification/status
GET /api/redis-verification/document/{documentId}
```

**响应:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "documentId": 1,
    "existsInRedis": true,
    "contentLength": 1234,
    "contentPreview": "文档内容预览..."
  }
}
```

### 用户认证接口

#### 用户注册
```
POST /api/account/register
```

**请求参数:**
```json
{
  "username": "用户名",
  "password": "密码",
  "role": "角色(user/manager/root)",
  "email": "邮箱地址",
  "code": "邮箱验证码"
}
```

#### 用户登录
```
POST /api/account/login
```

**请求参数:**
```json
{
  "username": "用户名",
  "password": "密码",
  "role": "角色(user/manager/root)"
}
```

**响应:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "JWT令牌",
    "username": "用户名",
    "role": "角色",
    "userId": "用户ID"
  }
}
```

## 前端功能

### 文件上传页面
- 拖拽上传功能
- 多格式文件类型提示
- 上传状态反馈
- 个人文件列表展示

### 用户认证页面
- 登录/注册切换
- 邮箱验证机制
- 忘记密码功能
- 主题切换（明暗模式）

## 系统架构

### 技术栈
- **后端**: Spring Boot 3.0.2, Spring Security, JWT, Spring Data JPA
- **数据库**: PostgreSQL
- **缓存**: Redis
- **前端**: Vue 3, Element Plus, Pinia, Vite
- **构建工具**: Maven

### 数据流
1. 用户上传文件到后端
2. 后端解析文件内容
3. 文件信息保存到PostgreSQL数据库
4. 文件内容同时存储到Redis缓存
5. 前端获取文件列表时，优先从缓存获取内容

## 环境配置

### 1. 数据库配置
在 `.env` 文件中配置数据库连接信息：

```
DB_URL=jdbc:postgresql://localhost:5432/kbs_db
DB_USERNAME=your_db_username
DB_PASSWORD=your_db_password
```

### 2. Redis配置
在 `.env` 文件中配置Redis连接信息：

```
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=your_redis_password
```

### 3. JWT配置
在 `.env` 文件中配置JWT密钥：

```
JWT_SECRET_KEY=your_jwt_secret_key
JWT_EXPIRATION_TIME=86400000
```

### 4. 邮件服务配置
在 `.env` 文件中配置邮件服务信息：

```
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_email_password
```