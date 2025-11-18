# 贡献指南

感谢您对 Java SaaS Template 项目的关注！我们欢迎所有形式的贡献。

## 📋 目录

- [行为准则](#行为准则)
- [如何贡献](#如何贡献)
- [开发环境设置](#开发环境设置)
- [代码规范](#代码规范)
- [提交规范](#提交规范)
- [Pull Request 流程](#pull-request-流程)

## 行为准则

本项目遵循 [Contributor Covenant Code of Conduct](https://www.contributor-covenant.org/)。参与本项目即表示您同意遵守此准则。

## 如何贡献

### 报告 Bug

如果您发现了 Bug，请：

1. 检查 [Issues](https://github.com/your-username/java-saas-template/issues) 中是否已有相关问题
2. 如果没有，请创建新的 Issue，包含：
   - 清晰的标题和描述
   - 复现步骤
   - 预期行为
   - 实际行为
   - 环境信息（Java 版本、操作系统等）
   - 相关日志或截图

### 提出功能建议

我们欢迎新功能建议！请：

1. 检查 [Issues](https://github.com/your-username/java-saas-template/issues) 中是否已有类似建议
2. 创建新的 Feature Request Issue，包含：
   - 功能描述
   - 使用场景
   - 可能的实现方案（可选）

### 改进文档

文档改进同样重要！包括：

- 修复拼写错误
- 澄清模糊的描述
- 添加缺失的文档
- 改进示例代码

### 提交代码

1. Fork 本仓库
2. 创建功能分支
3. 编写代码并添加测试
4. 确保所有测试通过
5. 提交 Pull Request

## 开发环境设置

### 1. Fork 和克隆

```bash
# Fork 仓库后，克隆你的 Fork
git clone https://github.com/YOUR_USERNAME/java-saas-template.git
cd java-saas-template

# 添加上游仓库
git remote add upstream https://github.com/ORIGINAL_OWNER/java-saas-template.git
```

### 2. 配置环境

按照 [README.md](./README.md) 中的快速开始指南配置环境。

### 3. 创建分支

```bash
# 从 main 分支创建新分支
git checkout -b feature/your-feature-name

# 或修复 Bug
git checkout -b fix/your-bug-fix
```

## 代码规范

### Java 代码规范

- 遵循 [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- 使用 4 个空格缩进（不是 Tab）
- 类名使用 PascalCase
- 方法名和变量名使用 camelCase
- 常量使用 UPPER_SNAKE_CASE

### 代码示例

```java
/**
 * 用户服务接口
 */
public interface UserService {
    /**
     * 根据邮箱获取用户
     *
     * @param email 用户邮箱
     * @return 用户对象，如果不存在返回 null
     */
    User getUserByEmail(String email);
}
```

### 注释规范

- 所有公共类和方法必须有 JavaDoc 注释
- 复杂逻辑必须有行内注释
- 使用中文注释（项目主要面向中文用户）

### 测试要求

- 新功能必须包含单元测试
- 测试覆盖率不应低于 70%
- 使用有意义的测试方法名

## 提交规范

我们使用 [Conventional Commits](https://www.conventionalcommits.org/) 规范：

### 提交类型

- `feat`: 新功能
- `fix`: Bug 修复
- `docs`: 文档更新
- `style`: 代码格式（不影响功能）
- `refactor`: 代码重构
- `test`: 测试相关
- `chore`: 构建/工具相关

### 提交示例

```bash
feat: 添加 Stripe 支付集成
fix: 修复文件上传 Content-Type 问题
docs: 更新 README 配置说明
refactor: 重构认证服务层
```

### 提交信息格式

```
<type>(<scope>): <subject>

<body>

<footer>
```

示例：

```
feat(auth): 添加 Google OAuth 登录

- 集成 Supabase Google Provider
- 添加 OAuth 回调处理
- 更新登录页面 UI

Closes #123
```

## Pull Request 流程

### 1. 准备 PR

- 确保代码通过所有测试
- 更新相关文档
- 遵循代码规范
- 提交信息清晰

### 2. 创建 PR

1. 推送到你的 Fork：
   ```bash
   git push origin feature/your-feature-name
   ```

2. 在 GitHub 上创建 Pull Request：
   - 标题清晰描述更改内容
   - 描述中包含：
     - 更改的目的
     - 相关 Issue 编号
     - 测试说明
     - 截图（如果是 UI 更改）

### 3. PR 审查

- 维护者会审查你的 PR
- 可能需要修改，请及时响应
- 所有反馈解决后，PR 会被合并

### 4. 保持同步

在 PR 审查期间，保持与上游仓库同步：

```bash
git fetch upstream
git rebase upstream/main
git push origin feature/your-feature-name --force-with-lease
```

## 代码审查清单

提交 PR 前，请确认：

- [ ] 代码遵循项目规范
- [ ] 所有测试通过
- [ ] 添加了必要的测试
- [ ] 更新了相关文档
- [ ] 提交信息清晰
- [ ] 没有敏感信息泄露
- [ ] 代码已格式化

## 获取帮助

如果您在贡献过程中遇到问题：

1. 查看 [Issues](https://github.com/YOUR_USERNAME/java-saas-template/issues)
2. 查看 [Discussions](https://github.com/YOUR_USERNAME/java-saas-template/discussions)
3. 创建新的 Issue 询问

感谢您的贡献！🎉

