# 企业知识库系统

## 项目概述

本项目是一个基于Spring Boot + Vue的企业知识库系统，支持文档上传、审核、存储和检索功能。系统采用前后端分离架构，后端使用Spring Boot 3.0.2 + Java 17，前端使用Vue 3 + Element Plus + Vite，数据库使用PostgreSQL，缓存使用Redis，文档解析使用Apache Tika。

## 新增功能：Apache Tika + HanLP + Lucene 处理链

我们实现了完整的文档处理链，包括以下组件：

### 1. 文档解析（Apache Tika）
- 支持多种文档格式（PDF、Word、Excel、PPT、HTML、XML、TXT、MD等）
- 提取纯文本内容供后续处理

### 2. 文本处理（HanLP）
- **文本标准化**：统一空白字符、去除控制字符
- **错字纠正**：使用HanLP的纠错功能纠正OCR/文档解析中的错别字
- **拼音生成**：生成全拼和首字母拼音，用于拼音检索
- **分词功能**：可选的中文分词功能

### 3. 索引与检索（Lucene）
- **多字段索引**：同时索引原文、纠错后文本、拼音、首字母拼音
- **混合搜索**：支持中文、拼音及混合搜索
- **高亮显示**：支持搜索结果高亮

## 整体架构设计

```
文件(PDF/Word/…)   Apache Tika 
                    
                     纯文本
                    
             文本预处理模块   
             - 去噪           
             - 归一化         
                    
             HanLP NLP 管线   
             - 分词           
             - 错字纠正       
             - 拼音生成       
                    
             Lucene 索引构建  
             - 原文           
             - 纠错文本       
             - 拼音字段       
```

## 数据库表结构

### knowledge_base 表
- id: 主键
- num: 知识库编号
- title: 标题
- keywords: 关键字
- uploader: 上传者
- uploaded_at: 上传时间
- updated_at: 更新时间
- views: 浏览次数
- favorites: 收藏次数

### knowledge_content 表
- kb_id: 外键，关联knowledge_base表
- file_url: 文件URL
- content: 原始内容
- content_corrected: 纠错后内容
- content_pinyin: 内容拼音
- content_pinyin_short: 内容首字母拼音

## 核心功能

### 1. 文件上传
- 上传文件后，系统会使用Apache Tika解析文档内容
- 使用HanLP对文本进行标准化、纠错和拼音生成
- 将包含原文、纠错文本、拼音等信息的JSON数据存储到Redis中

### 2. 文件审核
- 管理员可查看待审核文件列表
- 审核界面显示原文、纠错后文本、拼音等信息
- 审核通过后，数据存入PostgreSQL数据库并建立Lucene索引
- 审核拒绝后，从Redis中删除相关数据

### 3. 搜索功能
- 支持普通搜索：在原文、纠错文本中搜索
- 支持混合搜索：同时在中文和拼音中搜索
- 支持拼音搜索：直接输入拼音搜索中文内容

## 技术栈

### 后端
- Spring Boot 3.0.2
- Java 17
- PostgreSQL
- Redis
- Apache Tika
- HanLP
- Lucene
- JWT

### 前端
- Vue 3
- Element Plus
- Vite

## API 接口

### 文件相关
- `POST /api/file/upload` - 文件上传
- `POST /api/file/audit/{documentId}` - 文件审核
- `GET /api/file/pending/detailed` - 获取待审核文件列表

### 搜索相关
- `GET /api/search/knowledge` - 普通搜索
- `GET /api/search/mixed` - 混合搜索

## 部署说明

1. 确保安装了Java 17和Maven
2. 配置PostgreSQL数据库连接信息
3. 配置Redis连接信息
4. 运行后端：`mvn spring-boot:run`
5. 运行前端：在frontend目录下执行`npm install`和`npm run dev`

## 项目特点

1. **分步处理**：纠错、拼音在入库前完成，Lucene只做索引和查询
2. **多层检索**：中文全文 + 拼音字段并行索引
3. **实时处理**：上传时即时进行文本处理，审核时存入数据库
4. **高可用性**：采用Redis缓存层，避免重复处理
5. **易扩展性**：模块化设计，易于添加新的NLP功能

## 开发说明

本系统实现了"解析 → 清洗 → 纠错 → 标准化 → 索引"的完整处理链，而不是一次性把所有事情交给搜索引擎。这种设计的优势包括：

- 处理过程透明，便于调试和优化
- 每个环节职责单一，便于维护
- 支持多种检索方式，提高用户体验
- 纠错和标准化在入库前完成，保证数据质量