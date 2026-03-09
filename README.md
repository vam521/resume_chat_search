# 简历对话搜索智能体

基于 Spring AI Alibaba 和 DeepSeek API 开发的智能简历搜索系统，支持自然语言对话式简历搜索。

## 功能特性

- **自然语言搜索**: 使用自然语言描述搜索需求，如"找有5年Java经验的北京开发者"
- **智能对话**: 支持多轮对话，上下文记忆，澄清问题
- **混合搜索**: 结合关键词搜索和语义搜索
- **简历管理**: 完整的简历CRUD操作和统计分析
- **RESTful API**: 提供完整的API接口
- **Swagger文档**: 自动生成的API文档

## 技术栈

- **后端框架**: Spring Boot 3.2.0
- **AI框架**: Spring AI Alibaba 0.8.1
- **LLM API**: DeepSeek API
- **数据库**: H2 (开发), PostgreSQL (生产)
- **构建工具**: Maven
- **测试框架**: JUnit 5, Mockito
- **API文档**: SpringDoc OpenAPI 3.0

## 项目结构

```
src/main/java/com/resumechat/
├── ResumeChatApplication.java          # 主应用类
├── config/                            # 配置类
│   ├── AiConfig.java                  # AI配置
│   ├── AppConfig.java                 # 应用配置
│   └── WebConfig.java                 # Web配置
├── controller/                        # 控制器层
│   ├── ChatController.java            # 聊天API
│   └── ResumeController.java          # 简历API
├── service/                           # 服务层
│   ├── ChatService.java               # 聊天服务
│   └── ResumeService.java             # 简历服务
├── agent/                             # 智能体层
│   ├── ChatAgent.java                 # 对话管理智能体
│   ├── ResumeSearchAgent.java         # 简历搜索智能体
│   └── QueryParsingResult.java        # 查询解析结果
├── repository/                        # 数据访问层
│   ├── ResumeRepository.java          # 简历仓库
│   ├── SkillRepository.java           # 技能仓库
│   └── ExperienceRepository.java      # 经验仓库
├── model/                             # 数据模型
│   ├── entity/                        # 实体类
│   ├── dto/                           # 数据传输对象
│   ├── vo/                            # 视图对象
│   └── enums/                         # 枚举类
└── util/                              # 工具类
```

## 快速开始

### 1. 环境要求

- Java 17+
- Maven 3.6+
- DeepSeek API密钥

### 2. 配置DeepSeek API

在 `src/main/resources/application.yml` 中配置您的DeepSeek API密钥：

```yaml
spring:
  ai:
    alibaba:
      ai:
        chat:
          api-key: ${DEEPSEEK_API_KEY:your-api-key-here}
        embedding:
          api-key: ${DEEPSEEK_API_KEY:your-api-key-here}
```

或者通过环境变量设置：
```bash
export DEEPSEEK_API_KEY=your-api-key-here
```

### 3. 构建和运行

```bash
# 克隆项目
git clone <repository-url>
cd ResumeChat

# 构建项目
mvn clean package

# 运行应用
java -jar target/resume-chat-agent-1.0.0.jar

# 或者使用Maven运行
mvn spring-boot:run
```

### 4. 访问应用

- 应用地址: http://localhost:8080/api
- Swagger UI: http://localhost:8080/api/swagger-ui.html
- H2控制台: http://localhost:8080/api/h2-console (JDBC URL: jdbc:h2:mem:resumedb)

## API使用示例

### 1. 创建会话

```bash
curl -X POST http://localhost:8080/api/v1/chat/session
```

### 2. 发送聊天消息

```bash
curl -X POST http://localhost:8080/api/v1/chat/message \
  -H "X-Session-Id: your-session-id" \
  -H "Content-Type: application/json" \
  -d '{
    "message": "帮我找有Java和Spring Boot经验的后端开发",
    "maxResults": 5
  }'
```

### 3. 高级简历搜索

```bash
curl -X POST http://localhost:8080/api/v1/resumes/search \
  -H "Content-Type: application/json" \
  -d '{
    "query": "有微服务经验的Java开发者",
    "skills": ["Java", "Spring Boot"],
    "minYearsExperience": 3,
    "location": "北京",
    "searchMethod": "HYBRID"
  }'
```

### 4. 获取简历列表

```bash
curl -X GET "http://localhost:8080/api/v1/resumes?page=0&size=10"
```

## 智能体功能

### 简历搜索智能体 (ResumeSearchAgent)

- **查询解析**: 解析自然语言查询，提取技能、经验、地点等关键信息
- **混合搜索**: 结合关键词搜索和语义搜索
- **结果排序**: 根据匹配度对搜索结果进行排序
- **自然语言响应**: 生成友好、信息丰富的自然语言响应

### 对话管理智能体 (ChatAgent)

- **会话管理**: 管理用户会话和上下文记忆
- **消息分类**: 自动识别消息类型（搜索、澄清、跟进等）
- **多轮对话**: 支持多轮对话和上下文保持
- **澄清处理**: 当查询不明确时，主动询问澄清问题

## 数据模型

### 主要实体

- **Resume**: 简历主表，包含候选人基本信息
- **Experience**: 工作经历
- **Education**: 教育背景
- **Skill**: 技能
- **Project**: 项目经验

### 嵌入向量

系统使用DeepSeek的嵌入模型为简历全文生成向量嵌入，支持语义搜索：

```java
// 生成嵌入向量
float[] embedding = embeddingModel.embed(resume.getFullText());
resume.setEmbedding(embedding);

// 语义搜索
List<Resume> results = resumeRepository.findSimilarByEmbedding(embeddingStr, threshold);
```

## 配置说明

### 应用配置

在 `application.yml` 中可配置以下参数：

```yaml
resume-chat:
  agent:
    max-results: 10           # 最大返回结果数
    similarity-threshold: 0.7 # 语义搜索相似度阈值
    cache-ttl: 300            # 缓存时间（秒）
    enable-semantic-search: true # 是否启用语义搜索
```

### 环境配置

- `application.yml`: 主配置文件
- `application-dev.yml`: 开发环境配置
- `application-prod.yml`: 生产环境配置（需要创建）
- `application-test.yml`: 测试环境配置

## 测试

### 运行测试

```bash
# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=ResumeServiceTest

# 运行集成测试
mvn test -Dtest=ChatControllerIntegrationTest
```

### 测试覆盖

- **单元测试**: 服务层、智能体层的单元测试
- **集成测试**: 控制器层的集成测试
- **Mock测试**: 使用Mockito模拟外部依赖

## 部署

### Docker部署

```dockerfile
FROM eclipse-temurin:17-jdk-alpine
VOLUME /tmp
COPY target/resume-chat-agent-*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```bash
# 构建Docker镜像
docker build -t resume-chat-agent .

# 运行容器
docker run -p 8080:8080 \
  -e DEEPSEEK_API_KEY=your-api-key \
  resume-chat-agent
```

### Kubernetes部署

参考 `deployment.yaml` 示例配置。

## 性能优化

### 缓存策略

- 使用Redis缓存频繁查询结果
- 实现查询结果缓存，TTL可配置
- 缓存嵌入向量，避免重复计算

### 异步处理

- 使用Spring的@Async处理耗时的AI调用
- 实现批处理简历嵌入生成
- 使用消息队列处理大量简历导入

### 数据库优化

- 为常用查询字段创建索引
- 使用数据库连接池
- 定期清理旧数据

## 安全考虑

### API密钥管理

- 使用环境变量或密钥管理服务存储API密钥
- 实现密钥轮换机制
- 限制API调用频率

### 数据安全

- 简历数据加密存储
- 实现访问控制列表（ACL）
- 定期安全审计

### 输入验证

- 对所有用户输入进行验证和清理
- 防止SQL注入和XSS攻击
- 实现速率限制

## 扩展计划

### 短期计划

1. 添加简历导入功能（PDF、DOCX解析）
2. 实现更复杂的排序算法
3. 添加邮件通知功能
4. 完善管理界面

### 长期计划

1. 集成更多AI模型（多模型支持）
2. 实现智能推荐系统
3. 添加面试安排功能
4. 构建数据分析仪表板

## 贡献指南

1. Fork项目
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启Pull Request

## 许可证

本项目采用MIT许可证。详见 [LICENSE](LICENSE) 文件。

## 联系方式

如有问题或建议，请通过以下方式联系：

- 提交Issue
- 发送邮件至: your-email@example.com

## 致谢

- [Spring AI](https://spring.io/projects/spring-ai) - AI集成框架
- [DeepSeek](https://www.deepseek.com/) - 大语言模型API
- [Spring Boot](https://spring.io/projects/spring-boot) - 后端框架

---

**注意**: 本项目为示例项目，实际使用时请根据需求进行调整和优化。确保遵守相关法律法规和隐私政策。