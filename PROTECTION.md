# 开源项目保护指南

本文档说明如何保护开源项目免受恶意修改。

## 🛡️ 保护措施

### 1. Git 提交签名

使用 GPG 签名你的提交，确保提交的真实性。

#### 设置 GPG 密钥

```bash
# 生成 GPG 密钥
gpg --full-generate-key

# 列出密钥
gpg --list-secret-keys --keyid-format LONG

# 配置 Git 使用 GPG
git config --global user.signingkey YOUR_KEY_ID
git config --global commit.gpgsign true
```

#### 在 GitHub 添加 GPG 密钥

1. 导出公钥：`gpg --armor --export YOUR_KEY_ID`
2. 在 GitHub Settings > SSH and GPG keys 中添加

### 2. 分支保护规则

在 GitHub 仓库设置中启用分支保护：

1. 进入 Settings > Branches
2. 添加规则保护 `main` 分支：
   - ✅ Require a pull request before merging
   - ✅ Require approvals (至少 1 个)
   - ✅ Require status checks to pass before merging
   - ✅ Require branches to be up to date before merging
   - ✅ Require conversation resolution before merging
   - ✅ Do not allow bypassing the above settings

### 3. CI/CD 安全检查

项目已配置 GitHub Actions 进行自动检查：

- **敏感信息检查**: 检测代码中是否包含 API 密钥等敏感信息
- **代码质量检查**: 运行测试和代码风格检查
- **依赖安全检查**: 使用 OWASP Dependency Check 扫描漏洞
- **CodeQL 分析**: GitHub 自动安全扫描

### 4. 代码审查要求

- 所有 PR 必须经过至少 1 位维护者审查
- 使用 CODEOWNERS 文件指定代码所有者
- 启用 "Require review from code owners"

### 5. 依赖更新管理

- 使用 Dependabot 自动更新依赖
- 定期审查依赖更新
- 使用 `mvn dependency:check` 检查安全漏洞

### 6. 敏感信息保护

#### .gitignore 配置

确保以下文件不被提交：

```
application-local.yml
application-secret.yml
.env
*.key
*.pem
```

#### 预提交检查

在 CI 中检查敏感信息：

```yaml
- name: Verify no sensitive data
  run: |
    if grep -r "sk_live\|sk_test\|eyJ.*eyJ.*eyJ" src/; then
      echo "❌ 发现敏感信息"
      exit 1
    fi
```

### 7. 访问控制

- 限制仓库写入权限
- 使用团队管理协作者
- 定期审查协作者权限
- 启用 2FA（双因素认证）

### 8. 安全公告

- 使用 GitHub Security Advisories 管理安全漏洞
- 及时发布安全更新
- 维护安全更新日志

## 🔍 检测恶意修改

### 1. 代码审查检查清单

审查 PR 时注意：

- [ ] 代码是否包含后门或恶意逻辑
- [ ] 是否引入新的依赖（检查依赖安全性）
- [ ] 是否修改了安全相关配置
- [ ] 是否包含硬编码的密钥或密码
- [ ] 是否修改了认证/授权逻辑
- [ ] 是否引入了新的外部 API 调用

### 2. 自动化检查

项目配置了以下自动化检查：

```yaml
# .github/workflows/ci.yml
- 敏感信息检测
- 代码编译检查
- 单元测试
- 依赖安全检查
```

### 3. 定期审计

- 每月审查一次依赖更新
- 每季度审查一次代码变更
- 定期运行安全扫描工具

## 📋 最佳实践

### 对于维护者

1. **代码审查**
   - 仔细审查所有 PR
   - 特别关注安全相关代码
   - 要求充分的测试覆盖

2. **依赖管理**
   - 只使用可信的依赖源
   - 定期更新依赖
   - 审查依赖的许可证

3. **文档维护**
   - 保持文档更新
   - 记录安全最佳实践
   - 提供清晰的贡献指南

### 对于贡献者

1. **提交代码前**
   - 运行所有测试
   - 检查代码风格
   - 确保没有敏感信息

2. **提交信息**
   - 使用清晰的提交信息
   - 遵循 Conventional Commits
   - 关联相关 Issue

3. **安全考虑**
   - 不要提交敏感信息
   - 遵循安全最佳实践
   - 报告发现的安全问题

## 🚨 发现恶意代码怎么办

如果发现恶意代码：

1. **立即行动**
   - 不要合并可疑的 PR
   - 标记为安全相关 Issue
   - 通知所有维护者

2. **调查**
   - 检查提交历史
   - 审查相关代码
   - 检查依赖变更

3. **修复**
   - 回滚恶意提交
   - 修复安全问题
   - 发布安全公告

4. **预防**
   - 加强审查流程
   - 更新保护规则
   - 改进检测机制

## 📚 相关资源

- [GitHub Security Best Practices](https://docs.github.com/en/code-security)
- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [Git Signing Guide](https://docs.github.com/en/authentication/managing-commit-signature-verification)

## 🔗 相关文档

- [SECURITY.md](./SECURITY.md) - 安全策略
- [CONTRIBUTING.md](./CONTRIBUTING.md) - 贡献指南
- [CODE_OF_CONDUCT.md](./CODE_OF_CONDUCT.md) - 行为准则

---

**记住**: 开源项目的安全是所有人的责任。保持警惕，及时报告问题。

