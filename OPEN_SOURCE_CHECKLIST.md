# 开源准备清单

在将项目开源到 GitHub 之前，请完成以下检查清单。

## ✅ 文档准备

- [x] README.md - 项目主文档
- [x] LICENSE - MIT 许可证
- [x] CONTRIBUTING.md - 贡献指南
- [x] SECURITY.md - 安全策略
- [x] CODE_OF_CONDUCT.md - 行为准则
- [x] PROTECTION.md - 项目保护指南
- [x] QUICKSTART.md - 快速开始指南

## ⚙️ 配置文件

- [x] .github/workflows/ci.yml - CI/CD 配置
- [x] .github/workflows/codeql.yml - 安全扫描
- [x] .github/dependabot.yml - 依赖更新
- [x] .github/CODEOWNERS - 代码所有者

## 🔒 安全检查

### 敏感信息检查

- [ ] 检查所有代码文件，确保没有硬编码的 API 密钥
- [ ] 检查配置文件，确保没有敏感信息
- [ ] 确认 `.gitignore` 正确配置
- [ ] 检查 Git 历史，确保没有提交敏感信息

```bash
# 检查敏感信息
grep -r "sk_live\|sk_test\|eyJ.*eyJ.*eyJ" --include="*.java" --include="*.yml" src/
```

### 环境变量

- [ ] 确认所有敏感配置使用环境变量
- [ ] 提供 `application-local.yml.example` 示例文件
- [ ] 在 README 中说明如何配置环境变量

## 📝 需要手动替换的内容

### 1. GitHub 用户名

在以下文件中替换 `YOUR_USERNAME`：

- README.md
- CONTRIBUTING.md
- QUICKSTART.md
- .github/dependabot.yml
- .github/CODEOWNERS

### 2. 邮箱地址

在以下文件中替换邮箱：

- SECURITY.md: `security@your-domain.com`
- CODE_OF_CONDUCT.md: `security@your-domain.com`

### 3. 项目描述

- [ ] 更新 `pom.xml` 中的项目描述（如果需要）
- [ ] 更新 README.md 中的项目描述

## 🚀 GitHub 仓库设置

### 仓库设置

1. [ ] 创建 GitHub 仓库
2. [ ] 设置仓库描述和标签
3. [ ] 添加仓库主题（topics）
4. [ ] 设置仓库可见性（Public）

### 分支保护

1. [ ] 进入 Settings > Branches
2. [ ] 添加 `main` 分支保护规则：
   - [ ] Require a pull request before merging
   - [ ] Require approvals (至少 1 个)
   - [ ] Require status checks to pass
   - [ ] Require branches to be up to date
   - [ ] Do not allow bypassing

### GitHub Actions

1. [ ] 确认 Actions 已启用
2. [ ] 检查 CI 工作流是否正常运行
3. [ ] 检查 CodeQL 分析是否正常运行

### Dependabot

1. [ ] 确认 Dependabot 已启用
2. [ ] 检查依赖更新配置

### 安全设置

1. [ ] 启用 Security Advisories
2. [ ] 配置安全策略
3. [ ] 设置安全联系方式

## 📦 首次提交

### 准备提交

```bash
# 检查状态
git status

# 添加所有文件
git add .

# 提交
git commit -m "docs: 初始开源版本

- 添加完整的项目文档
- 配置 CI/CD 流程
- 添加安全保护措施
- 配置代码审查流程"

# 推送到 GitHub
git push origin main
```

### 创建 Release

1. [ ] 创建第一个 Release (v1.0.0)
2. [ ] 添加 Release Notes
3. [ ] 上传构建的 JAR 文件（可选）

## 🎯 开源后工作

### 社区建设

- [ ] 创建 Issue 模板
- [ ] 创建 Pull Request 模板
- [ ] 设置 Discussions
- [ ] 创建项目 Wiki（可选）

### 推广

- [ ] 在 README 中添加 Star 徽章
- [ ] 在社交媒体分享
- [ ] 在相关社区推广
- [ ] 添加到 Awesome 列表（如适用）

### 维护

- [ ] 定期审查 Issues
- [ ] 及时回复 PR
- [ ] 定期更新依赖
- [ ] 发布更新日志

## 🔍 最终检查

在公开仓库之前，请确认：

- [ ] 所有文档完整且准确
- [ ] 没有敏感信息泄露
- [ ] CI/CD 流程正常
- [ ] 代码可以正常编译运行
- [ ] 所有链接正确
- [ ] 许可证文件存在

## 📚 相关资源

- [GitHub Open Source Guide](https://opensource.guide/)
- [Choose a License](https://choosealicense.com/)
- [Semantic Versioning](https://semver.org/)

---

**完成所有检查后，你的项目就可以安全地开源了！** 🎉

