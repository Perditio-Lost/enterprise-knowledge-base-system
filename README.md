## 企业知识库管理系统​

基于 Spring Boot + Vue.js 构建的全栈企业级知识管理解决方案，聚焦解决企业知识分散、检索低效、协作困难等痛点，实现知识从创建、审核、存储到共享的全生命周期管理

> [!NOTE]
> 此项目为 JavaEE 课程的课程设计项目，作为一个本科生的练手之作，并不是非常的完善。虽然它大体上差强人意，但是实际上，由于水平以及时间的限制和期末复习的压力，它并没有达到我预期的设想，依然存在很多问题
> 
> 然而，作为一次项目实践经历，它教会了我许多课本之外的知识，包括团队的沟通与协作、系统架构的整体设计与细化、git 的分支策略与开发规范等等；我相信这个“不那么完美”的项目对我而言具有存在的意义，我也相信我会不断的投入时间来逐步完善这个项目

---
### 使用方法

1. 克隆项目到本地，删除 `.git` 目录（或者下载源码压缩包并解压到本地目录）
2. 运行 `mvn install` 或者 IntelliJ IDEA 等 IDE 的图形用户界面的按钮，安装必要依赖
3. 删除 `.env.template` 文件名中的 `.template`，配置 `.env` 文件中的各个配置项
4. 运行入口类 `KbsApplication.java`，在控制台输出中会列出所有可以访问的网络访问地址，点击即可在浏览器打开

> [!CAUTION]
> 缺少数据库等必要配置会导致启动失败，缺少 API 接口只影响对应功能

---
### 系统预览

#### 亮色模式

![image.png](https://picture-perditio.oss-cn-hangzhou.aliyuncs.com/PicGo/kbs-dashboard-preview.png)

#### 暗色模式

![image.png](https://picture-perditio.oss-cn-hangzhou.aliyuncs.com/PicGo/kbs-dashboard-preview-dark.png)

---
### 核心功能​

1. 权限控制​：
	- 三级角色体系（普通用户 / 管理员 / 超级管理员）​
	- 细粒度权限管控（数据可见范围 + 操作权限分离）​
2. 知识管理​：
	- 多格式文档批量上传 / 下载
	- 层级化知识图谱
	- 文档在线预览、评论于 AI 问答
3. 高效检索​：
	- 毫秒级响应全文检索（基于 Lucene 与 Redis）​
	- 模糊匹配 + 拼音检索​
	- 错别字 / 同音词智能纠错​
	- 按不同条件筛选搜索​
4. 交互体验​：
	- 可视化知识图谱
	- AI 助手问答与相关推荐
	- 美观的布局与字体

---
### 技术栈

#### 前端

- 框架：Vue 3 + Vite、Pinia（状态管理）、Vue Router​
- UI 组件库：Element Plus​
- 可视化：ECharts（图表）、AntV G6（知识图谱）​

#### 后端

- 框架：Spring Boot 3、Spring Security、JWT​
- 数据访问：Spring Data JPA
- 数据库：PostgreSQL（主库）、Redis（缓存）​
- 文档解析：Apache Tika（格式解析）
- 自然语言处理：HanLP（中文分词）
- 对象存储服务：阿里云 OSS 对象存储服务
- AI 能力集成：智谱清言 GLM-4.5 API

















