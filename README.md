# 企业知识库系统 - 文件上传与解析功能

## 功能概述

本系统实现了一个完整的文件上传、解析和存储功能，支持多种文档格式的上传和解析，并将解析结果存储到Redis缓存中，以供后续处理和审核。

## 核心功能

### 1. 多格式文件上传
- 支持多种文档格式：TXT、PDF、DOC、DOCX、XLS、XLSX、PPT、PPTX、HTML、HTM、XML、MD等
- 前端提供友好的拖拽上传界面
- 支持同时上传多个文件

### 2. 智能文档解析
- 使用Apache Tika作为核心解析引擎，自动识别文档格式
- 支持文本内容提取，保留文档主要内容
- 统一的解析接口，易于扩展新格式

### 3. Redis缓存存储
- 解析后的文档内容存储到Redis中，支持快速访问
- 存储完整的文档元数据（标题、标签、关键字、上传者等）
- 30天自动过期机制，避免缓存堆积

## 技术架构

```
前端上传页面 -> API接口 -> 后端服务 -> 文档解析 -> Redis存储
```

### 前端组件
- **Upload.vue**: 提供文件上传界面，包含标题、标签、关键字输入框
- **file.js**: API接口封装，处理文件上传请求

### 后端组件
- **FileUploadController**: 处理文件上传请求
- **FileService**: 核心业务逻辑，协调文件解析和存储
- **FileParsingService**: 文档解析服务，支持多种格式
- **RedisUtil**: Redis操作工具类

## 数据存储结构

上传的文档信息以JSON格式存储到Redis中，包含以下字段：

```json
{
  "id": 1234567890,
  "num": "KB1234567890",
  "title": "文档标题",
  "keywords": "关键字1,关键字2",
  "uploader": "上传用户名",
  "uploaded_at": "2023-12-29T10:30:00+08:00",
  "updated_at": "2023-12-29T10:30:00+08:00",
  "views": 0,
  "favorites": 0,
  "file_url": "",
  "content": "解析出的文档内容",
  "originalFilename": "原始文件名",
  "tags": "标签1,标签2,标签3"
}
```

## 使用方法

### 1. 前端上传操作
1. 访问上传页面（通常为 `/app/upload`）
2. 在表单中输入文档的标题、标签和关键字
3. 通过拖拽或点击选择文件
4. 点击"开始上传"按钮

### 2. API接口使用

#### 文件上传接口
```
POST /api/fileupload/upload
```

**请求参数**：
- `file`: 要上传的文件
- `username`: 上传用户名
- `title`: 文档标题（可选）
- `tags`: 标签（多个标签用逗号分隔，可选）
- `keywords`: 关键字（多个关键字用空格分隔，可选）

**响应示例**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "message": "File stored in Redis with ID: 1234567890",
    "id": 1234567890
  }
}
```

### 3. Redis数据访问

上传成功后，文档数据将存储在Redis中，键格式为：`file:doc:{documentId}`

## 系统配置

### Redis配置
- 存储键前缀：`file:doc:`
- 过期时间：30天
- 存储格式：JSON字符串

### 文件解析配置
- 使用Apache Tika进行文档解析
- 支持自动格式检测
- 解析内容无字符限制

## 开发说明

### 前端API函数
- `uploadFileApi(file, username, title, tags, keywords)`: 上传文件（支持标题、标签、关键字）

### 后端服务类
- `FileParsingService`: 多格式文档解析
- `FileService`: 文件上传业务逻辑
- `RedisUtil`: Redis操作工具

## 验证方法

1. **上传验证**：上传文件后查看控制台输出，系统会将存入Redis的内容直接打印到控制台，格式为JSON字符串
2. **Redis验证**：通过Redis客户端检查`file:doc:*`键是否存在
3. **API验证**：调用相关API检查数据是否正确存储

## 特色功能

1. **元数据存储**：不仅存储文档内容，还存储标题、标签、关键字等元数据
2. **数据库字段匹配**：Redis存储的数据结构与数据库表结构匹配
3. **智能解析**：使用Apache Tika自动识别和解析多种文档格式
4. **缓存管理**：自动过期机制避免缓存堆积
5. **前端集成**：完整的上传界面，支持多字段输入

# 企业知识库系统

## 项目概述

企业知识库系统是一个基于Spring Boot + Vue 3的全栈知识管理平台，支持多种文档格式的上传、解析、存储和检索。系统采用现代化的技术栈，提供友好的用户界面和强大的文档处理能力。

## 核心功能

- **多格式文档上传**: 支持TXT、PDF、DOC、DOCX、XLS、XLSX、PPT、PPTX、HTML、HTM、XML、MD等多种格式
- **智能文档解析**: 使用Apache Tika自动识别并解析文档内容
- **文档元数据存储**: 支持标题、标签、关键字等元数据存储到Redis
- **数据库字段匹配**: Redis中存储的数据结构与数据库表结构匹配
- **Redis存储**: 解析后的文档内容存储在Redis中，提供快速访问
- **用户管理**: 支持用户注册、登录、密码重置等功能
- **内容审核**: 提供文档审核机制，管理员可审核上传的文档
- **主题切换**: 支持明暗主题切换的现代化UI

## 技术栈

### 后端
- **框架**: Spring Boot 3.0.2
- **数据库**: PostgreSQL + H2 Database
- **缓存**: Redis
- **安全**: Spring Security, JWT
- **邮件**: JavaMail
- **文档解析**: Apache Tika 2.9.1
- **其他**: Lombok, JPA

### 前端
- **框架**: Vue 3
- **构建工具**: Vite
- **状态管理**: Pinia
- **UI组件**: Element Plus
- **路由**: Vue Router
- **HTTP客户端**: Axios

## 系统架构

```
前端 (Vue 3 + Vite + Element Plus)
    ↓
API请求 (通过Vite代理或直接调用)
    ↓
后端 (Spring Boot + Spring Security + JWT)
    ↓
数据存储 (PostgreSQL + Redis)
```

## 项目结构

```
enterprise-knowledge-base-system/
├── src/main/java/cn/edu/zjut/kbs/          # 后端源码
│   ├── controller/                         # 控制器层
│   ├── service/                           # 服务层
│   ├── entity/                            # 实体类
│   ├── dto/                               # 数据传输对象
│   ├── repository/                        # 数据访问层
│   ├── config/                            # 配置类
│   ├── util/                              # 工具类
│   └── KbsApplication.java                # 应用启动类
├── src/main/frontend/                     # 前端源码
│   ├── src/
│   │   ├── api/                           # API接口
│   │   ├── views/                         # 页面组件
│   │   ├── components/                    # 通用组件
│   │   ├── router/                        # 路由配置
│   │   ├── store/                         # 状态管理
│   │   └── assets/                        # 静态资源
│   ├── public/
│   ├── package.json
│   └── vite.config.js
├── src/main/resources/                    # 资源文件
│   └── application.properties             # 配置文件
└── pom.xml                                # Maven配置
```

## API接口

### 账户相关
- `POST /api/account/register` - 用户注册
- `POST /api/account/login` - 用户登录
- `POST /api/account/update-password` - 更新密码
- `DELETE /api/account/delete` - 删除账户
- `POST /api/account/reset-password` - 重置密码
- `GET /api/account/status` - 获取账户状态
- `GET /api/account/list` - 获取所有账户
- `POST /api/account/unlock` - 解锁账户
- `GET /api/account/monitor` - 系统监控信息

### 文件上传相关
- `POST /api/fileupload/upload` - 文件上传 (支持title, tags, keywords参数)
- `GET /api/fileupload/list` - 获取文件列表

### 知识审核相关
- `POST /api/knowledgeaudit/audit/{id}` - 审核文档
- `GET /api/knowledgeaudit/pending` - 获取待审核文档

### 邮件相关
- `POST /api/email/send-code` - 发送验证码

## 前端API函数

### 文件相关函数
- `uploadFileApi(file, username, title, tags, keywords)` - 上传文件（支持标题、标签、关键字）
- `getFileDocumentsApi(username)` - 获取文件列表
- `getRedisStatusApi()` - 获取Redis状态
- `checkDocumentInRedisApi(documentId)` - 检查文档在Redis中的状态
- `auditFileDocumentApi(documentId, status)` - 审核文件
- `getFilesForAuditApi()` - 获取待审核文件

### 认证相关函数
- `loginApi(credentials)` - 用户登录
- `registerApi(credentials)` - 用户注册
- `resetPasswordApi(credentials)` - 重置密码

## 数据库设计

### Account表
- id: 主键
- username: 用户名
- password: 密码(加密)
- role: 用户角色
- email: 邮箱
- status: 账户状态
- login_time: 登录时间
- login_count: 登录次数
- locked_until: 锁定时间

### KnowledgeBase表
- id: 主键
- num: 知识库编号
- title: 标题
- keywords: 关键字
- uploader: 上传者
- uploaded_at: 上传时间
- updated_at: 更新时间
- views: 浏览次数
- favorites: 收藏次数

## 配置说明

### 环境变量配置
系统使用`.env`文件进行环境变量配置，需要在项目根目录创建`.env`文件或`.env.local`文件：

```env
# 服务器端口
SERVER_PORT=8080

# 数据库配置
DB_URL=jdbc:postgresql://localhost:5432/kbs_db
DB_DRIVER=org.postgresql.Driver
DB_USERNAME=your_username
DB_PASSWORD=your_password
DB_MAX_POOL_SIZE=20
DB_CONNECTION_TIMEOUT=30000

# 日志级别
LOG_LEVEL=DEBUG

# Redis配置
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# 邮件配置
MAIL_HOST=smtp.example.com
MAIL_PORT=587
MAIL_USERNAME=your_email@example.com
MAIL_PASSWORD=your_password

# JWT配置
JWT_SECRET_KEY=your_jwt_secret_key
JWT_EXPIRATION_TIME=86400000

# 天气API配置
WEATHER_API_URL=https://devapi.qweather.com/v7/weather/now
WEATHER_API_KEY=your_weather_api_key
WEATHER_CITY_URL=https://devapi.qweather.com/v7/weather/7d
```

## 本地开发环境搭建

### 后端启动

1. 确保已安装JDK 17和Maven
2. 配置数据库和Redis服务
3. 创建并配置`.env`文件
4. 执行以下命令启动后端：

```bash
cd enterprise-knowledge-base-system
mvn spring-boot:run
```

### 前端启动

1. 确保已安装Node.js (版本^20.19.0或>=22.12.0)
2. 安装依赖并启动开发服务器：

```bash
cd src/main/frontend
npm install
npm run dev
```

### 生产环境部署

前端构建后的静态文件会自动输出到后端的`src/main/resources/static`目录，通过Spring Boot统一提供服务。

## 功能特性

### 1. 文档上传与解析
- 支持多种文档格式的上传
- 使用Apache Tika自动解析文档内容
- 解析后的文本内容存储到Redis中

### 2. 用户认证与授权
- JWT Token认证
- 多角色权限管理（普通用户、管理员、系统管理员）
- 邮箱验证机制
- 密码重置功能

### 3. 主题切换
- 支持明暗主题切换
- 动画效果的切换体验

### 4. 响应式设计
- 适配不同屏幕尺寸
- 移动端友好的界面

### 5. 内容审核
- 管理员可审核上传的文档
- 审核通过的内容可正式发布

## 部署说明

1. 在生产环境中配置数据库连接信息
2. 配置Redis连接参数
3. 配置邮件服务参数
4. 构建前端并打包到后端静态资源目录
5. 使用Maven打包成可执行JAR文件

## 开发说明

### 后端开发
- 使用Spring Boot进行快速开发
- 采用分层架构设计（Controller-Service-Repository）
- 使用JPA进行数据库操作
- 使用Redis进行文档内容缓存

### 前端开发
- 使用Vue 3 Composition API
- 使用Element Plus组件库
- 使用Pinia进行状态管理
- 使用Vue Router进行路由管理

## 注意事项

1. 确保Redis服务正常运行
2. 配置正确的数据库连接信息
3. 邮件服务配置用于验证码发送
4. JWT密钥需要在生产环境中妥善保管

## 贡献

欢迎提交Issue和Pull Request来改进项目。

## 许可证

本项目采用MIT许可证。