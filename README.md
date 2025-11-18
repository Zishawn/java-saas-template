# Java SaaS Template

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen?style=flat-square&logo=spring-boot)
![License](https://img.shields.io/badge/License-MIT-blue?style=flat-square)

一个基于 Spring Boot + Thymeleaf 的现代化 SaaS 应用模板，集成了 Supabase、Stripe、Resend 等服务，帮助开发者快速构建 SaaS 产品。

[功能特性](#-功能特性) • [快速开始](#-快速开始) • [项目结构](#-项目结构) • [开发路线图](#-开发路线图) • [贡献指南](#-贡献指南)

</div>

---

## 📋 目录

- [功能特性](#-功能特性)
- [技术栈](#-技术栈)
- [快速开始](#-快速开始)
- [项目结构](#-项目结构)
- [配置说明](#-配置说明)
- [开发路线图](#-开发路线图)
- [安全说明](#-安全说明)
- [社区准则](#-社区准则)
- [贡献指南](#-贡献指南)
- [许可证](#-许可证)

## ✨ 功能特性

### ✅ 一期功能（已完成）

#### 🔐 认证系统
- ✅ **Supabase 认证集成**
  - 邮箱/密码注册和登录
  - Google OAuth 登录
  - 邮箱验证流程
  - 密码重置功能
  - 会话管理和安全控制

#### 💾 数据库集成
- ✅ **Supabase PostgreSQL 数据库**
  - RESTful API 数据操作
  - 用户数据管理
  - 自动类型映射（LocalDateTime 等）
  - 错误处理和日志记录

#### 📁 文件存储
- ✅ **Supabase Storage 集成**
  - 文件上传功能
  - 文件删除功能
  - 自动 Content-Type 检测
  - 文件大小验证（最大 10MB）
  - 支持多种文件类型（图片、PDF、文档等）

#### 🎨 前端功能
- ✅ **现代化 UI 设计**
  - 响应式布局（Tailwind CSS）
  - 深色模式支持
  - 组件化 Thymeleaf 模板
  - 动态 FAQ 和客户评价展示
  - 价格方案切换（月付/年付）

#### 🔒 安全特性
- ✅ **安全加固**
  - CSRF 保护（可配置）
  - 登录尝试限制（防止暴力破解）
  - 会话固定攻击防护
  - 输入验证和错误信息统一
  - 敏感信息脱敏日志

### 🚧 二期功能（计划中）

#### 💳 支付集成
- [ ] Stripe 支付集成
- [ ] Cream 支付集成
- [ ] PayPal 支付集成
- [ ] 支付回调处理
- [ ] 订阅管理

### 🚧 三期功能（计划中）

#### 📧 邮件服务
- [ ] Resend 邮件服务集成
- [ ] 欢迎邮件
- [ ] 通知邮件
- [ ] 邮件模板管理

### 🚧 四期功能（计划中）

#### 🤖 AI 大模型集成
- [ ] OpenAI API 集成
- [ ] Anthropic Claude API 集成
- [ ] 多模型支持
- [ ] AI 功能模块

## 🛠 技术栈

### 后端
- **Java 17** - 编程语言
- **Spring Boot 3.2.0** - 应用框架
- **Spring Security** - 安全框架
- **Spring WebFlux** - 响应式 HTTP 客户端
- **Thymeleaf** - 模板引擎
- **Lombok** - 代码简化

### 前端
- **Tailwind CSS** - CSS 框架
- **Font Awesome** - 图标库
- **Vanilla JavaScript** - 原生 JavaScript

### 第三方服务
- **Supabase** - BaaS（数据库、认证、存储）
- **Stripe** - 支付服务（计划中）
- **Resend** - 邮件服务（计划中）

### 开发工具
- **Maven** - 构建工具
- **Spring Boot DevTools** - 开发工具
- **H2 Database** - 本地测试数据库

## 🚀 快速开始

### 📋 前置要求

- ✅ Java 17 或更高版本
- ✅ Maven 3.6+
- ✅ Supabase 账号（[注册地址](https://supabase.com)）

### 5 分钟快速开始

#### 步骤 1: 克隆项目

```bash
git clone https://github.com/Zishawn/java-saas-template.git
cd java-saas-template
```

#### 步骤 2: 创建 Supabase 项目

1. 访问 [Supabase](https://supabase.com) 注册账号
2. 创建新项目
3. 记录以下信息：
   - Project URL
   - Anon Key
   - Service Role Key

#### 步骤 3: 配置环境

```bash
# 复制配置示例
cp src/main/resources/application-local.yml.example src/main/resources/application-local.yml
```

编辑 `application-local.yml`，填入你的 Supabase 配置：

```yaml
supabase:
  url: https://your-project.supabase.co
  anon-key: your-anon-key
  service-key: your-service-key
  storage-url: https://your-project.supabase.co/storage/v1

app:
  base-url: http://localhost:16888
  security:
    csrf-enabled: false  # 本地开发环境可以禁用 CSRF
```

#### 步骤 4: 创建数据库表

在 Supabase SQL Editor 中执行以下 SQL：

```sql
-- 创建用户表
CREATE TABLE IF NOT EXISTS public.user (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    name VARCHAR(255),
    email_verified BOOLEAN DEFAULT false,
    image TEXT,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    role VARCHAR(50),
    banned BOOLEAN DEFAULT false,
    ban_reason TEXT,
    ban_expires TIMESTAMP,
    customer_id VARCHAR(255)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_user_email ON public.user(email);
CREATE INDEX IF NOT EXISTS idx_user_created_at ON public.user(created_at);
```

#### 步骤 5: 配置存储桶

1. 在 Supabase Dashboard 中进入 Storage
2. 创建新存储桶：`user-uploads`
3. 设置为公开访问（如需要）

#### 步骤 6: 运行项目

```bash
mvn spring-boot:run
```

#### 步骤 7: 访问应用

打开浏览器访问：http://localhost:16888

### 🎉 完成！

现在你可以：

- ✅ 注册新用户
- ✅ 登录系统
- ✅ 上传文件
- ✅ 查看控制台

### 📝 下一步

- 配置 Google OAuth（可选）
  1. 在 Google Cloud Console 创建 OAuth 2.0 客户端
  2. 在 Supabase Dashboard 中配置 Google Provider
  3. 设置回调 URL：`http://localhost:16888/auth/callback?provider=google`
- 查看完整功能文档
- 开始贡献代码

### ❓ 遇到问题？

- 查看 [Issues](https://github.com/Zishawn/java-saas-template/issues)
- 查看 [Discussions](https://github.com/Zishawn/java-saas-template/discussions)
- 查看详细文档：[QUICKSTART.md](./QUICKSTART.md)

## 📁 项目结构

```
java-saas-template/
├── src/
│   ├── main/
│   │   ├── java/com/saas/
│   │   │   ├── config/              # 配置类
│   │   │   │   ├── SecurityConfig.java          # Spring Security 配置
│   │   │   │   ├── SupabaseConfig.java          # Supabase 配置
│   │   │   │   ├── SupabaseAuthFilter.java      # 认证过滤器
│   │   │   │   ├── StripeConfig.java            # Stripe 配置
│   │   │   │   ├── ResendConfig.java            # Resend 配置
│   │   │   │   ├── JacksonConfig.java           # JSON 序列化配置
│   │   │   │   └── WebClientConfig.java         # HTTP 客户端配置
│   │   │   ├── controller/          # 控制器
│   │   │   │   ├── AuthController.java          # 认证控制器
│   │   │   │   ├── HomeController.java          # 首页控制器
│   │   │   │   ├── UserController.java          # 用户控制器
│   │   │   │   └── FileUploadController.java    # 文件上传控制器
│   │   │   ├── service/             # 服务层
│   │   │   │   ├── auth/            # 认证服务
│   │   │   │   │   ├── AuthenticationService.java
│   │   │   │   │   └── impl/
│   │   │   │   │       └── SupabaseAuthenticationService.java
│   │   │   │   ├── supabase/         # Supabase 服务
│   │   │   │   │   ├── SupabaseService.java
│   │   │   │   │   └── impl/
│   │   │   │   │       └── SupabaseServiceImpl.java
│   │   │   │   ├── user/            # 用户服务
│   │   │   │   │   ├── UserService.java
│   │   │   │   │   └── impl/
│   │   │   │   │       └── UserServiceImpl.java
│   │   │   │   ├── email/           # 邮件服务（计划中）
│   │   │   │   ├── payment/         # 支付服务（计划中）
│   │   │   │   ├── faq/             # FAQ 服务
│   │   │   │   └── testimonial/     # 客户评价服务
│   │   │   ├── entity/              # 实体类
│   │   │   │   └── User.java        # 用户实体
│   │   │   ├── dto/                 # 数据传输对象
│   │   │   │   ├── AuthRequest.java
│   │   │   │   ├── AuthResponse.java
│   │   │   │   ├── FaqItem.java
│   │   │   │   └── TestimonialItem.java
│   │   │   ├── exception/           # 异常类
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── BusinessException.java
│   │   │   │   └── ...
│   │   │   └── util/                # 工具类
│   │   │       └── SessionUtil.java
│   │   └── resources/
│   │       ├── application.yml      # 主配置文件
│   │       ├── application-local.yml.example  # 本地配置示例
│   │       ├── templates/          # Thymeleaf 模板
│   │       │   ├── index.html       # 首页
│   │       │   ├── auth/           # 认证相关页面
│   │       │   ├── dashboard/      # 控制台页面
│   │       │   ├── payment/        # 支付页面
│   │       │   ├── test/           # 测试页面
│   │       │   └── components/     # 组件模板
│   │       ├── static/             # 静态资源
│   │       │   └── js/             # JavaScript 文件
│   │       └── data/               # 数据文件
│   │           ├── FAQ.json
│   │           └── testimonials.json
│   └── test/                       # 测试代码
├── pom.xml                        # Maven 配置
├── README.md                      # 项目说明
├── LICENSE                        # 许可证
├── CONTRIBUTING.md                # 贡献指南
└── SECURITY.md                    # 安全策略
```

## ⚙️ 配置说明

### 环境变量

项目使用环境变量管理敏感配置，主要配置项：

| 变量名 | 说明 | 必需 |
|--------|------|------|
| `SUPABASE_URL` | Supabase 项目 URL | ✅ |
| `SUPABASE_ANON_KEY` | Supabase 匿名密钥 | ✅ |
| `SUPABASE_SERVICE_KEY` | Supabase 服务密钥 | ✅ |
| `SUPABASE_STORAGE_URL` | Supabase Storage URL | ✅ |
| `STRIPE_API_KEY` | Stripe API 密钥 | ⏳ 二期 |
| `STRIPE_PUBLISHABLE_KEY` | Stripe 公开密钥 | ⏳ 二期 |
| `RESEND_API_KEY` | Resend API 密钥 | ⏳ 三期 |
| `APP_BASE_URL` | 应用基础 URL | ✅ |

### 应用配置

主要配置项在 `application.yml` 中：

- **服务器端口**: 默认 `16888`
- **会话超时**: 30 分钟
- **文件上传限制**: 最大 10MB
- **CSRF 保护**: 开发环境默认关闭，生产环境启用

## 🗺 开发路线图

### 一期 ✅（已完成）
- [x] Supabase 数据库集成
- [x] Supabase 认证集成（邮箱/密码、Google OAuth）
- [x] Supabase Storage 文件存储
- [x] 用户注册/登录/登出
- [x] 邮箱验证流程
- [x] 密码重置功能
- [x] 文件上传/删除
- [x] 安全加固（CSRF、登录限制、会话保护）

### 二期 🚧（计划中）
- [ ] Stripe 支付集成
  - [ ] 支付流程
  - [ ] Webhook 处理
  - [ ] 订阅管理
- [ ] Cream 支付集成
- [ ] PayPal 支付集成
- [ ] 支付历史记录
- [ ] 发票管理

### 三期 🚧（计划中）
- [ ] Resend 邮件服务集成
- [ ] 欢迎邮件模板
- [ ] 通知邮件模板
- [ ] 邮件发送队列
- [ ] 邮件发送日志

### 四期 🚧（计划中）
- [ ] OpenAI API 集成
- [ ] Anthropic Claude API 集成
- [ ] 多模型支持
- [ ] AI 功能模块
- [ ] 对话管理
- [ ] Token 使用统计

## 🔒 安全说明

### 已实现的安全措施

1. **CSRF 保护**: 生产环境自动启用
2. **登录尝试限制**: 5 次失败后锁定 15 分钟
3. **会话固定攻击防护**: 登录后自动重新生成会话 ID
4. **输入验证**: 使用 Bean Validation
5. **错误信息统一**: 防止信息泄露
6. **敏感信息脱敏**: 日志中自动脱敏邮箱等敏感信息

### 安全最佳实践

#### 配置安全

1. **环境变量**
   - ✅ 所有敏感配置使用环境变量
   - ✅ 不要将 `.env` 文件提交到 Git
   - ✅ 使用 `.gitignore` 排除敏感文件

2. **API 密钥**
   - ✅ 使用强密钥
   - ✅ 定期轮换密钥
   - ✅ 不同环境使用不同密钥

3. **数据库安全**
   - ✅ 启用 Supabase Row Level Security (RLS)
   - ✅ 使用最小权限原则
   - ✅ 定期备份数据

#### 代码安全

1. **输入验证**
   - ✅ 所有用户输入必须验证
   - ✅ 使用 Bean Validation
   - ✅ 防止 SQL 注入（使用参数化查询）

2. **认证和授权**
   - ✅ 使用 HTTPS（生产环境）
   - ✅ 启用 CSRF 保护
   - ✅ 实现登录尝试限制
   - ✅ 会话超时设置（30 分钟）

3. **错误处理**
   - ✅ 不暴露敏感信息
   - ✅ 统一错误消息
   - ✅ 记录安全相关事件

#### 依赖安全

1. **依赖更新**
   - ✅ 定期更新依赖
   - ✅ 使用 `mvn dependency:check` 检查漏洞
   - ✅ 关注安全公告

2. **依赖扫描**
   ```bash
   # 使用 OWASP Dependency Check
   mvn org.owasp:dependency-check-maven:check
   ```

### 已知安全问题

#### 已修复

- ✅ 登录尝试限制（P1）
- ✅ 会话固定攻击防护（P1）
- ✅ 用户枚举漏洞（P0）
- ✅ 错误信息泄露（P0）

#### 待修复

目前没有已知的未修复安全问题。

### 报告安全漏洞

我们非常重视项目的安全性。如果您发现了安全漏洞，请**不要**创建公开的 Issue。

**如何报告**：

1. **发送邮件**到：wowlifeaaa@163.com
2. **GitHub Security Advisory**：使用 GitHub 的私有安全报告功能

**报告内容**：

- 漏洞的详细描述
- 复现步骤
- 潜在影响
- 建议的修复方案（如果有）

**响应时间承诺**：

- **24 小时内**确认收到报告
- **72 小时内**提供初步评估
- **7 天内**提供修复方案或更新

更多安全相关信息，请查看 [SECURITY.md](./SECURITY.md)

## 👥 社区准则

### 行为准则

我们致力于为所有参与者提供开放、友好和包容的环境。参与本项目即表示您同意遵守以下准则：

#### ✅ 鼓励的行为

- 使用欢迎和包容的语言
- 尊重不同的观点和经验
- 优雅地接受建设性批评
- 关注对社区最有利的事情
- 对其他社区成员表示同理心

#### ❌ 不可接受的行为

- 使用性化的语言或图像，以及不受欢迎的性关注或性骚扰
- 恶意中伤、侮辱性/贬损性评论，以及个人或政治攻击
- 公开或私下骚扰
- 未经明确许可，发布他人的私人信息
- 其他在专业环境中可能被合理认为不当的行为

#### 📧 报告问题

如果遇到不当行为，请通过以下方式报告：

- **邮箱**: security@your-domain.com（请替换为您的邮箱）
- **GitHub Issues**: 创建私有安全报告

#### 🔒 项目保护

为确保项目安全，我们实施了以下保护措施：

- ✅ **代码审查**: 所有 PR 必须经过审查
- ✅ **自动化检查**: CI/CD 自动检测敏感信息和代码问题
- ✅ **分支保护**: 主分支受保护，需要审批才能合并
- ✅ **依赖安全**: 自动扫描依赖漏洞

详细说明请查看 [PROTECTION.md](./PROTECTION.md)

完整的行为准则请查看 [CODE_OF_CONDUCT.md](./CODE_OF_CONDUCT.md)

## 🤝 贡献指南

我们欢迎所有形式的贡献！请查看 [CONTRIBUTING.md](./CONTRIBUTING.md) 了解详细信息。

### 贡献方式

- 🐛 报告 Bug
- 💡 提出功能建议
- 📝 改进文档
- 🔧 提交代码

### 开发流程

1. Fork 本仓库
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

### 代码规范

- **Java 代码**: 遵循 Google Java Style Guide
- **提交信息**: 使用 [Conventional Commits](https://www.conventionalcommits.org/) 规范
- **测试要求**: 新功能必须包含单元测试
- **文档更新**: 相关文档需要同步更新

### 提交规范

提交信息格式：`<type>(<scope>): <subject>`

**类型 (type)**:
- `feat`: 新功能
- `fix`: Bug 修复
- `docs`: 文档更新
- `style`: 代码格式
- `refactor`: 代码重构
- `test`: 测试相关
- `chore`: 构建/工具相关

**示例**:
```bash
feat(auth): 添加 Google OAuth 登录
fix(upload): 修复文件上传 Content-Type 问题
docs: 更新 README 配置说明
```

详细贡献指南请查看 [CONTRIBUTING.md](./CONTRIBUTING.md)

## 📝 许可证

本项目采用 [MIT License](./LICENSE) 许可证。

## 🙏 致谢

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Supabase](https://supabase.com)
- [Thymeleaf](https://www.thymeleaf.org)
- [Tailwind CSS](https://tailwindcss.com)

## 📞 联系方式

- 📧 **邮箱**: wowlifeaaa@163.com
- 💬 **微信**: 
  
  <img src="https://gudpjjcwjtskgvybhtgo.supabase.co/storage/v1/object/public/ai/WechatIMG87.jpg" alt="微信二维码" width="200" height="200">
  
- 🐛 **项目 Issues**: [GitHub Issues](https://github.com/Zishawn/java-saas-template/issues)
- 💭 **项目 Discussions**: [GitHub Discussions](https://github.com/Zishawn/java-saas-template/discussions)

---

<div align="center">

**如果这个项目对你有帮助，请给一个 ⭐ Star！**

Made with ❤️ by the community

</div>

