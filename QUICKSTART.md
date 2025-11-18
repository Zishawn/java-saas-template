# 快速开始指南

本文档提供快速上手指南，帮助你在 5 分钟内运行项目。

## 📋 前置要求

- ✅ Java 17+
- ✅ Maven 3.6+
- ✅ Supabase 账号

## 🚀 5 分钟快速开始

### 步骤 1: 克隆项目

```bash
git clone https://github.com/YOUR_USERNAME/java-saas-template.git
cd java-saas-template
```

### 步骤 2: 创建 Supabase 项目

1. 访问 [Supabase](https://supabase.com) 注册账号
2. 创建新项目
3. 记录以下信息：
   - Project URL
   - Anon Key
   - Service Role Key

### 步骤 3: 配置环境

```bash
# 复制配置示例
cp src/main/resources/application-local.yml.example src/main/resources/application-local.yml

# 编辑配置文件，填入 Supabase 信息
# 使用你喜欢的编辑器打开 application-local.yml
```

### 步骤 4: 创建数据库表

在 Supabase SQL Editor 中执行：

```sql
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

CREATE INDEX IF NOT EXISTS idx_user_email ON public.user(email);
```

### 步骤 5: 配置存储桶

1. 在 Supabase Dashboard 中进入 Storage
2. 创建新存储桶：`user-uploads`
3. 设置为公开访问（如需要）

### 步骤 6: 运行项目

```bash
mvn spring-boot:run
```

### 步骤 7: 访问应用

打开浏览器访问：http://localhost:16888

## 🎉 完成！

现在你可以：

- ✅ 注册新用户
- ✅ 登录系统
- ✅ 上传文件
- ✅ 查看控制台

## 📝 下一步

- 查看 [README.md](./README.md) 了解完整功能
- 查看 [CONTRIBUTING.md](./CONTRIBUTING.md) 开始贡献代码
- 配置 Google OAuth（可选）

## ❓ 遇到问题？

- 查看 [Issues](https://github.com/YOUR_USERNAME/java-saas-template/issues)
- 查看 [Discussions](https://github.com/YOUR_USERNAME/java-saas-template/discussions)

