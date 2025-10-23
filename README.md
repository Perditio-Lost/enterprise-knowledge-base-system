

# 开发流程及规范

> [!TIP]
>
> **分支说明**：
>
> + 远程仓库 main 分支作为始终可运行分支，即最终交付分支
> + 远程仓库 dev 分支作为开发分支，作为开发过程中整体 push 和 pull 的分支
> + 本地仓库 clone 远程仓库后，进入 dev 分支，并在 dev 分支下创建 feature 分支
> + 每个 feat 分支作为一个功能，命名规范为 feature-function（例如：feature-login）
> + feature 分支本地测试功能无误后，commit 并 push 到远程仓库
> + 每个 feature 分支提交后在 GitHub 新建 PR，本地合并测试后无冲突合并到 dev

## 一、开发流程

### 1. 本地安装 Git

+ 安装 Git： https://git-scm.com/
+ 在项目文件夹右键打开 **Git Bash**，用命令行操作

### 2. 克隆项目仓库

+ 执行命令

  ```bash
  git clone https://github.com/Perditio-Lost/enterprise-knowledge-base-system.git KBS
  # 该命令拉取远程仓库，并在本地命名为 KBS
  cd KBS
  git checkout dev  # 切换到 dev 分支
  ```

### 3. Coding

+ 确保自己进入了本地的 dev 分支（执行：git checkout dev）

+ 执行命令：

  ```bash
  git checkout -b feature-xxxxxx  # 使用功能替换 xxxxxx
  # 示例
  git checkout -b feature-login
  ```

+ 编写代码并 commit

  ```bash
  git add .  # . 意思是添加所有文件（使用 .gitnore 过滤）
  git commit -m "feat: 添加登录功能"
  # 此提交只存在于本地，-m 为本次提交添加注释
  
  # 可以使用 git status 查看添加与未添加的文件
  ```

> [!TIP]
>
> 提交注释规范：
>
> - `feat:` 新功能
> - `fix:` 修复 bug
> - `docs:` 文档修改
> - `refactor:` 重构代码

+ push 到远程仓库（以 feature-login 为例）

  ```bash
  git push -u origin feature-login
  # 此时建立了远程仓库的 feature-login 和本地 feature-login 的关联
  # 此后开发如需 push，只需要在 feature-login 下 git push 即可更新相应远程分支
  ```

### 4. 发布 PR

+ 打开 GitHub 仓库网页，点击 “Pull request”

+ 选择分支 feature，目标分支选择 dev

+ 填写标题和描述，点击 “Create pull request”

> [!TIP]
>
> 分支由我测试后合并到 dev 分支

### 5. 项目同步

+ 每天开发前或切换任务前，先更新本地 dev，执行命令:

  ```bash
  git checkout dev
  git pull origin dev
  ```

+ 然后再创建新的 feature 分支

## 二、开发规范

### 1. 开发工具及版本

```markdown
Java: Java 17
JDK: Oracle OpenJDK 17.0.14
Spring Boot: 3.0.2
PostgreSQL: 16.10 (H2 DataBase for test)
```

### 2. 初始项目依赖（基本由 pom.xml 管理）

> [!NOTE]
>
> Redis 并未加入到以来中，开发时应预留接口

<img width="987" height="1109" alt="1761164489822" src="https://github.com/user-attachments/assets/7374bc4a-19ed-4667-acfc-21dd8f1abe8d" />


### 3. 项目结构

> [!WARNING]
>
> 当需要新建文件或者目录时，参考以下项目结构中的配置与命名，并放在合理的位置，避免合并冲突

```bash
KBS/ 								    # 项目根目录
├─ pom.xml								# Maven/Gradle 构建文件，管理依赖、编译、打包
├─ src/main/java/cn/edu/zjut/kbs/          # 后端源码根包
│   ├─ KbsApplication.java                 # Spring Boot 启动类，初始化容器，启动服务器
│   │
│   ├─ config/                             # 配置类
│   │   ├─ SecurityConfig.java             # Spring Security 权限与认证配置
│   │   ├─ RedisConfig.java                # Redis 缓存配置
│   │   └─ RabbitMQConfig.java             # 异步任务消息队列配置
│   │
│   ├─ controller/                         # REST API 层，接收前端请求
│   │   ├─ KnowledgeController.java        # 知识点增删改查、详情、关联
│   │   ├─ SearchController.java           # 搜索接口（Lucene）
│   │   ├─ UserController.java             # 用户管理接口
│   │   └─ AdminController.java            # 审批流程、后台管理接口
│   │
│   ├─ service/                            # 业务逻辑接口
│   │   │   ├─ KnowledgeService.java           # 知识点业务逻辑接口
│   │   │   ├─ SearchService.java              # 搜索相关业务逻辑
│   │   │   ├─ UserService.java                # 用户管理业务逻辑
│   │   │   ├─ AnalyticsService.java           # 热点知识、统计分析
│   │   │   └─ DocumentService.java            # 文档解析、格式转换
│   │   │  
│   │   └─service/impl/                        # 业务逻辑实现
│   │       ├─ KnowledgeServiceImpl.java
│   │       ├─ SearchServiceImpl.java
│   │       └─ ...
│   │
│   ├─ repository/                         # JPA 仓库层（CRUD）
│   │   ├─ KnowledgeRepository.java        # 知识点数据访问
│   │   ├─ UserRepository.java             # 用户数据访问
│   │   └─ CommentRepository.java          # 评论数据访问
│   │
│   ├─ mapper/                             # MyBatis Mapper 层（复杂 SQL）
│   │   ├─ AnalyticsMapper.java            # 热点统计、点击率等复杂查询
│   │   └─ SearchMapper.java               # 高级搜索/模糊查询
│   │
│   ├─ model/                              # 数据模型
│   │   ├─ entity/                         # 实体类 → 数据库表映射
│   │   │   ├─ Knowledge.java              # 知识点实体
│   │   │   ├─ User.java                   # 用户实体
│   │   │   ├─ Comment.java                # 评论实体
│   │   │   └─ Category.java               # 分类实体
│   │   ├─ dto/                            # 数据传输对象 → Controller 请求/响应
│   │   │   ├─ KnowledgeDTO.java
│   │   │   └─ UserDTO.java
│   │   └─ vo/                             # 页面展示对象 → 返回前端
│   │       ├─ KnowledgeVO.java
│   │       └─ SearchResultVO.java
│   │
│   │─ log/								# 日志模块
│   │   └─ config/			              # 日志配置
│   │ 
│   ├─ search/                             # 搜索模块
│   │   ├─ LuceneIndexer.java              # 建立 Lucene 索引
│   │   ├─ LuceneSearcher.java             # 搜索查询接口
│   │   └─ HanLPAnalyzer.java              # 中文分词处理
│   │
│   ├─ nlp/                                # NLP 校验模块
│   │   ├─ SpellCheckService.java          # 中文错别字检查
│   │   └─ GrammarCheckService.java        # 英文语法检查
│   │
│   ├─ task/                               # 异步任务
│   │   ├─ DocumentParseTask.java          # 文档解析任务
│   │   └─ HotspotUpdateTask.java          # 热点知识统计任务
│   │
│   └─ util/                               # 工具类
│       ├─ FileUtil.java                   # 文件操作
│       ├─ PDFUtil.java                    # PDF 解析/转换
│       └─ ExcelUtil.java                  # Excel 解析/生成
│
├─ src/main/resources/                      # 资源文件
│   ├─ application.properties               # 配置文件：数据库、缓存、搜索路径、日志等
│   ├─ mybatis/mapper/                      # MyBatis XML 文件
│   └─ static/                              # 静态资源（图片、前端打包文件）
│       └─ docs/                            # 接口文档
│
├─ src/main/frontend/                        # Vue 前端项目
│   ├─ src/
│   │   ├─ components/                      # 公共组件（树状图、评论区、搜索框）
│   │   ├─ views/                           # 页面（首页、知识详情、搜索结果）
│   │   └─ store/                           # Vuex 状态管理
│   └─ public/                              # 公共静态资源（图标、模板）
│
├─ data/			     # 存储数据
│   ├─ uploads/           # 用户上传的原始文件
│   ├─ parsed/            # 解析后的文本/JSON
│   └─ temp/              # 临时缓存
│
└─ logs/			     # 存储日志
```













