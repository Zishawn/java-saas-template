package com.saas.controller;

import com.saas.dto.AuthResponse;
import com.saas.entity.User;
import com.saas.service.auth.LoginAttemptService;
import com.saas.service.email.EmailService;
import com.saas.service.auth.AuthenticationService;
import com.saas.service.user.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 认证控制器
 * 使用 Supabase 认证处理登录、注册等功能
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;
    private final EmailService emailService;
    private final UserService userService;
    private final LoginAttemptService loginAttemptService;
    
    @Value("${app.base-url:http://localhost:16888}")
    private String appBaseUrl;

    private static final String SESSION_USER = "user";
    private static final String SESSION_ACCESS_TOKEN = "accessToken";
    private static final String SESSION_REFRESH_TOKEN = "refreshToken";

    @GetMapping("/login")
    public String login(
            @RequestParam(required = false) String error,
            Model model, 
            HttpSession session) {
        // 如果已登录，重定向到控制台
        if (session.getAttribute(SESSION_USER) != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("title", "登录");
        
        // 处理 URL 参数中的 error
        if (error != null && !error.isEmpty()) {
            model.addAttribute("error", error);
        }
        
        // 生成 Google OAuth 登录 URL
        try {
            String googleOAuthUrl = authenticationService.getOAuthUrl(
                "google",
                getBaseUrl() + "/auth/callback?provider=google"
            );
            model.addAttribute("googleOAuthUrl", googleOAuthUrl);
        } catch (Exception e) {
            log.warn("生成 Google OAuth URL 失败: {}", e.getMessage());
            // 不阻止页面加载，只是不显示 Google 登录按钮
        }
        
        // 检查是否有来自注册页面的提示信息
        if (model.containsAttribute("info")) {
            // info 属性已设置，直接返回
        }
        return "auth/login";
    }
    
    /**
     * 获取应用基础 URL（用于构建回调地址）
     */
    private String getBaseUrl() {
        // 从配置中获取，如果没有配置则使用默认值
        // 实际应该从 HttpServletRequest 中获取，但这里简化处理
        return System.getenv().getOrDefault("APP_BASE_URL", "http://localhost:16888");
    }

    @PostMapping("/login")
    public String processLogin(
            @RequestParam @NotBlank(message = "邮箱不能为空") @Email(message = "邮箱格式不正确") String email,
            @RequestParam @NotBlank(message = "密码不能为空") @Size(min = 6, message = "密码长度至少6位") String password,
            Model model,
            HttpSession session,
            jakarta.servlet.http.HttpServletRequest request) {
        
        try {
            // 注意：不记录完整邮箱，避免日志泄露敏感信息
            log.info("用户尝试登录: {}", maskEmail(email));
            
            // P1 安全修复：检查登录尝试限制
            if (loginAttemptService.isBlocked(email)) {
                long remainingMinutes = loginAttemptService.getRemainingLockoutMinutes(email);
                log.warn("登录被阻止：账户已被锁定: {} (剩余时间: {} 分钟)", maskEmail(email), remainingMinutes);
                model.addAttribute("error", 
                    String.format("登录失败次数过多，账户已被临时锁定。请 %d 分钟后再试。", remainingMinutes));
                return "auth/login";
            }
            
            // 安全修复：先调用 Supabase 认证，避免用户枚举漏洞
            // 无论用户是否存在，都先尝试认证，统一错误信息
            AuthResponse authResponse;
            try {
                authResponse = authenticationService.signIn(email, password);
                // 登录成功，清除失败记录
                loginAttemptService.recordLoginSuccess(email);
            } catch (Exception e) {
                // 认证失败，记录失败尝试
                loginAttemptService.recordLoginFailure(email);
                
                // P0 安全修复：登录失败后清除可能存在的旧会话
                if (session != null) {
                    try {
                        org.springframework.security.core.context.SecurityContextHolder.clearContext();
                        session.invalidate();
                        log.debug("登录失败，已清除旧会话");
                    } catch (Exception ex) {
                        log.debug("清除旧会话失败", ex);
                    }
                }
                
                // 检查是否因为失败次数过多而被锁定
                if (loginAttemptService.isBlocked(email)) {
                    long remainingMinutes = loginAttemptService.getRemainingLockoutMinutes(email);
                    log.warn("登录失败次数过多，账户已被锁定: {} (剩余时间: {} 分钟)", maskEmail(email), remainingMinutes);
                    model.addAttribute("error", 
                        String.format("登录失败次数过多，账户已被临时锁定。请 %d 分钟后再试。", remainingMinutes));
                    return "auth/login";
                }
                
                // 认证失败，统一返回通用错误信息，不泄露用户是否存在
                log.warn("登录认证失败: {}", maskEmail(email));
                model.addAttribute("error", "邮箱或密码错误，请检查后重试。");
                return "auth/login";
            }
            
            // 认证成功后，再查询数据库获取业务信息
            User dbUser = null;
            try {
                dbUser = userService.getUserByEmail(email);
                log.debug("数据库查询结果: {}", dbUser != null ? "找到用户" : "未找到用户");
            } catch (Exception e) {
                // 查询失败（可能是表不存在），记录错误但不影响登录流程
                log.error("登录时查询用户数据失败: {}", e.getMessage(), e);
                if (e.getMessage() != null && e.getMessage().contains("不存在")) {
                    log.warn("数据库表不存在，继续登录流程。建议创建 user 表。");
                } else {
                    log.warn("数据库查询失败，继续登录流程，但建议检查数据库连接");
                }
            }
            
            // 如果数据库中没有用户记录，说明用户未完成注册流程
            // 但认证已成功，允许登录，只是提示完成注册
            if (dbUser == null) {
                log.warn("登录成功但数据库中没有用户记录，用户可能未完成注册: {}", maskEmail(email));
                // 使用认证返回的用户信息
                dbUser = authResponse.getUser();
            }
            
            log.debug("登录响应 - User: {}, AccessToken: {}", 
                authResponse.getUser() != null ? "存在" : "null",
                authResponse.getAccessToken() != null ? "存在" : "null");
            
            if (authResponse.getUser() != null && authResponse.getAccessToken() != null) {
                User authUser = authResponse.getUser();
                
                // 检查邮箱是否已验证
                if (authUser.getEmailVerified() == null || !authUser.getEmailVerified()) {
                    // 邮箱未验证，提示用户验证
                    log.warn("用户尝试登录但邮箱未验证: {}", maskEmail(email));
                    model.addAttribute("email", email);
                    model.addAttribute("title", "需要验证邮箱");
                    model.addAttribute("error", "您的邮箱尚未验证，请查收邮件并点击验证链接。");
                    return "auth/email-verification-pending";
                }
                
                // 使用数据库中的用户信息（可能包含更多业务字段）
                User user = dbUser;
                
                // P1 安全修复：防止会话固定攻击 - 登录成功后重新生成会话
                String oldSessionId = session.getId();
                session.invalidate(); // 使旧会话失效
                session = request.getSession(true); // 创建新会话
                log.debug("会话已重新生成: {} -> {}", oldSessionId, session.getId());
                
                // 保存用户信息和令牌到新会话
                session.setAttribute(SESSION_USER, user);
                session.setAttribute(SESSION_ACCESS_TOKEN, authResponse.getAccessToken());
                if (authResponse.getRefreshToken() != null) {
                    session.setAttribute(SESSION_REFRESH_TOKEN, authResponse.getRefreshToken());
                }
                
                // P1 安全修复：登录成功后立即设置 Spring Security 认证上下文
                // 确保重定向后的第一个请求就能通过认证检查
                org.springframework.security.authentication.UsernamePasswordAuthenticationToken authentication = 
                    new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        user,
                        authResponse.getAccessToken(),
                        java.util.Collections.singletonList(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER"))
                    );
                org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(authentication);
                log.debug("登录成功后已设置 Spring Security 认证上下文");
                
                log.info("用户登录成功: {}", maskEmail(email));
                return "redirect:/dashboard";
            } else {
                // 响应无效
                log.error("登录响应无效 - User: {}, AccessToken: {}", 
                    authResponse.getUser() != null, authResponse.getAccessToken() != null);
                // 使用通用错误信息，不泄露具体原因
                model.addAttribute("error", "登录失败，请稍后重试。");
                return "auth/login";
            }
        } catch (Exception e) {
            // 安全修复：不泄露具体错误信息，统一返回通用错误
            log.error("登录失败，email: {}", maskEmail(email), e);
            
            // 检查是否是邮箱未验证的错误
            String errorMessage = e.getMessage();
            if (errorMessage != null && (errorMessage.contains("Email not confirmed") 
                    || errorMessage.contains("email_not_confirmed"))) {
                model.addAttribute("email", email);
                model.addAttribute("title", "需要验证邮箱");
                model.addAttribute("error", "您的邮箱尚未验证，请查收邮件并点击验证链接。");
                return "auth/email-verification-pending";
            }
            
            // 统一返回通用错误信息，不泄露具体错误原因
            model.addAttribute("error", "登录失败，请检查邮箱和密码后重试。");
            return "auth/login";
        }
    }
    
    /**
     * 隐藏邮箱的部分字符，用于日志记录，避免泄露敏感信息
     * 例如：user@example.com -> u***@example.com
     */
    private String maskEmail(String email) {
        if (email == null || email.isEmpty()) {
            return "***";
        }
        int atIndex = email.indexOf('@');
        if (atIndex > 0) {
            String localPart = email.substring(0, atIndex);
            String domain = email.substring(atIndex);
            if (localPart.length() > 2) {
                return localPart.charAt(0) + "***" + domain;
            } else {
                return "***" + domain;
            }
        }
        return "***";
    }

    @GetMapping("/register")
    public String register(Model model, HttpSession session) {
        // 如果已登录，重定向到控制台
        if (session.getAttribute(SESSION_USER) != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("title", "注册");
        
        // 生成 Google OAuth 登录 URL
        try {
            String googleOAuthUrl = authenticationService.getOAuthUrl(
                "google",
                getBaseUrl() + "/auth/callback?provider=google"
            );
            model.addAttribute("googleOAuthUrl", googleOAuthUrl);
        } catch (Exception e) {
            log.warn("生成 Google OAuth URL 失败: {}", e.getMessage());
            // 不阻止页面加载，只是不显示 Google 登录按钮
        }
        
        return "auth/register";
    }

    @PostMapping("/register")
    public String processRegister(
            @RequestParam @NotBlank(message = "邮箱不能为空") @Email(message = "邮箱格式不正确") String email,
            @RequestParam @NotBlank(message = "密码不能为空") @Size(min = 6, message = "密码长度至少6位") String password,
            @RequestParam @NotBlank(message = "姓名不能为空") @Size(max = 100, message = "姓名长度不能超过100个字符") String name,
            Model model,
            HttpSession session,
            jakarta.servlet.http.HttpServletRequest request) {
        
        try {
            // 安全修复：不先查询数据库，直接尝试注册
            // 如果用户已存在，Supabase 会返回错误，避免用户枚举漏洞
            // 调用 Supabase 注册服务
            AuthResponse authResponse;
            try {
                authResponse = authenticationService.signUp(email, password, name);
            } catch (Exception e) {
                // 注册失败，检查是否是用户已存在的错误
                String errorMessage = e.getMessage();
                if (errorMessage != null && (errorMessage.contains("User already registered") 
                        || errorMessage.contains("already registered") 
                        || errorMessage.contains("already exists"))) {
                    // 用户已存在，统一提示信息
                    log.info("注册失败：用户已存在: {}", maskEmail(email));
                    model.addAttribute("info", "该邮箱已注册，请直接登录。");
                    return "auth/login";
                }
                // 其他错误，统一返回通用错误信息
                log.error("注册失败: {}", maskEmail(email), e);
                model.addAttribute("error", "注册失败，请稍后重试。");
                return "auth/register";
            }
            
            log.debug("注册响应 - User: {}, AccessToken: {}", 
                authResponse.getUser() != null ? "存在" : "null",
                authResponse.getAccessToken() != null ? "存在" : "不存在");
            
            // 检查用户信息是否有效（至少要有 id 或 email）
            User user = authResponse.getUser();
            boolean hasValidUser = user != null && (user.getId() != null || user.getEmail() != null);
            
            if (hasValidUser) {
                // 注意：此时不保存到数据库，只有邮箱验证成功后才保存
                // 如果用户不验证邮箱，相当于没有完成注册，不会在业务表中创建记录
                
                // 检查邮箱是否已验证
                boolean emailVerified = user.getEmailVerified() != null && user.getEmailVerified();
                
                if (authResponse.getAccessToken() != null && emailVerified) {
                    // 注册成功且邮箱已验证
                    // P1 安全修复：防止会话固定攻击 - 重新生成会话
                    String oldSessionId = session.getId();
                    session.invalidate();
                    session = request.getSession(true);
                    log.debug("注册后会话已重新生成: {} -> {}", oldSessionId, session.getId());
                    
                    // 保存会话并跳转到控制台
                    session.setAttribute(SESSION_USER, user);
                    session.setAttribute(SESSION_ACCESS_TOKEN, authResponse.getAccessToken());
                    if (authResponse.getRefreshToken() != null) {
                        session.setAttribute(SESSION_REFRESH_TOKEN, authResponse.getRefreshToken());
                    }
                    
                    // P1 安全修复：注册成功后立即设置 Spring Security 认证上下文
                    org.springframework.security.authentication.UsernamePasswordAuthenticationToken authentication = 
                        new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                            user,
                            authResponse.getAccessToken(),
                            java.util.Collections.singletonList(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER"))
                        );
                    org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(authentication);
                    log.debug("注册成功后已设置 Spring Security 认证上下文");
                    
                    log.info("用户注册并自动登录成功（邮箱已验证）: {}", maskEmail(email));
                    return "redirect:/dashboard";
                } else {
                    // 需要邮箱验证（无论是否有 access_token，只要邮箱未验证就需要验证）
                    // Supabase 配置了需要邮箱验证时，通常不会返回 access_token
                    // 但即使返回了 access_token，如果邮箱未验证，也应该先验证邮箱
                    log.info("用户注册成功，需要邮箱验证: {} (邮箱已验证: {})", 
                        maskEmail(email),
                        emailVerified);
                    log.info("Supabase 应该已自动发送验证邮件到: {}", email);
                    log.warn("如果未收到邮件，请检查 Supabase 控制台：1) Authentication > Providers > Email 是否启用 2) Authentication > Emails 是否配置了 SMTP");
                    
                    // 跳转到等待验证页面，提供更好的用户体验
                    model.addAttribute("email", email);
                    model.addAttribute("title", "等待邮箱验证");
                    return "auth/email-verification-pending";
                }
            } else {
                // 用户信息无效，但可能注册已经成功（只是响应解析失败）
                // 在这种情况下，提示用户检查邮箱
                log.warn("注册响应中用户信息无效，但可能注册已成功");
                model.addAttribute("success", 
                    "注册请求已提交！如果这是您第一次注册，请查收邮件验证您的邮箱。如果已注册过，请直接登录。");
                return "auth/login";
            }
        } catch (Exception e) {
            // 安全修复：不泄露具体错误信息
            log.error("注册失败: {}", maskEmail(email), e);
            // 统一返回通用错误信息
            model.addAttribute("error", "注册失败，请检查输入信息后重试。");
            return "auth/register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        try {
            String accessToken = (String) session.getAttribute(SESSION_ACCESS_TOKEN);
            if (accessToken != null) {
                authenticationService.signOut(accessToken);
            }
        } catch (Exception e) {
            log.warn("登出时调用 Supabase API 失败", e);
        } finally {
            // P0 安全修复：清除 Spring Security 认证上下文
            org.springframework.security.core.context.SecurityContextHolder.clearContext();
            // 清除会话
            session.invalidate();
            log.debug("用户已登出，会话和认证上下文已清除");
        }
        return "redirect:/login?logout";
    }

    @GetMapping("/forgot-password")
    public String forgotPassword(Model model) {
        model.addAttribute("title", "忘记密码");
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(
            @RequestParam @NotBlank(message = "邮箱不能为空") @Email(message = "邮箱格式不正确") String email,
            Model model) {
        try {
            authenticationService.resetPassword(email);
            // 安全修复：无论邮箱是否存在，都返回成功信息，避免用户枚举
            model.addAttribute("success", "如果该邮箱已注册，密码重置邮件已发送，请查收您的邮箱。");
        } catch (Exception e) {
            // 安全修复：不泄露具体错误信息
            log.error("发送密码重置邮件失败: {}", maskEmail(email), e);
            // 统一返回成功信息，避免用户枚举
            model.addAttribute("success", "如果该邮箱已注册，密码重置邮件已发送，请查收您的邮箱。");
        }
        return "auth/forgot-password";
    }

    /**
     * 处理认证回调（邮箱验证和 OAuth 登录）
     * Supabase 邮箱验证或 OAuth 登录后会重定向到这里，URL 中包含 access_token 等参数
     * 例如: /auth/callback#access_token=xxx&refresh_token=xxx&type=signup
     * 或: /auth/callback?access_token=xxx&refresh_token=xxx&provider=google
     */
    @GetMapping("/auth/callback")
    public String handleAuthCallback(
            @RequestParam(required = false) String access_token,
            @RequestParam(required = false) String refresh_token,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String provider,
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String error_description,
            HttpSession session,
            Model model,
            jakarta.servlet.http.HttpServletRequest request) {
        
        // 处理错误情况
        if (error != null) {
            log.error("认证回调错误: {} - {} (provider: {})", error, error_description, provider);
            // 安全修复：使用通用错误信息
            String errorMsg = "google".equalsIgnoreCase(provider) 
                ? "Google 登录失败，请重试或联系管理员。" 
                : "邮箱验证失败，请重试或联系管理员。";
            model.addAttribute("error", errorMsg);
            return "auth/login";
        }
        
        // 从 URL fragment 中提取参数（如果参数在 # 后面）
        // 注意：Spring MVC 无法直接获取 fragment，需要前端 JavaScript 处理
        // 这里先处理 query parameter 的情况
        
        // 判断是 OAuth 登录还是邮箱验证（优先使用 provider 参数）
        boolean isOAuth = provider != null && !provider.isEmpty();
        boolean isEmailVerification = !isOAuth && ("signup".equals(type) || "email".equals(type));
        
        if (access_token != null && !access_token.isEmpty()) {
            try {
                // P1 安全修复：验证 token 的有效性
                // 通过调用 getUser 来验证 token 是否有效
                // 如果 token 无效或已过期，getUser 会抛出异常
                User user = authenticationService.getUser(access_token);
                
                // 验证 token 是否有效（如果 getUser 成功，说明 token 有效）
                if (user == null) {
                    String errorMsg = isOAuth 
                        ? "OAuth 登录失败：无法从 token 获取用户信息" 
                        : "邮箱验证失败：无法从 token 获取用户信息";
                    log.error("认证回调：{}", errorMsg);
                    model.addAttribute("error", isOAuth 
                        ? "登录失败：无效的访问令牌。" 
                        : "邮箱验证失败：无效的验证令牌。");
                    return "auth/login";
                }
                
                // Token 有效，继续处理认证成功后的逻辑
                // OAuth 登录或邮箱验证成功后，保存用户数据到数据库
                // 只有验证成功后才保存，未验证的用户不会在业务表中创建记录
                try {
                    // 确保用户数据完整
                    if (user.getCreatedAt() == null) {
                        user.setCreatedAt(java.time.LocalDateTime.now());
                    }
                    if (user.getUpdatedAt() == null) {
                        user.setUpdatedAt(java.time.LocalDateTime.now());
                    }
                    // 邮箱已验证
                    user.setEmailVerified(true);
                    
                    // 检查用户是否已存在（可能之前验证过或登录过）
                    User existingUser = userService.getUserByEmail(user.getEmail());
                    if (existingUser != null) {
                        // 更新现有用户信息（标记为已验证）
                        existingUser.setEmailVerified(true);
                        existingUser.setName(user.getName());
                        existingUser.setUpdatedAt(java.time.LocalDateTime.now());
                        userService.updateUser(existingUser.getId(), existingUser);
                        if (isOAuth) {
                            log.info("OAuth 登录成功，更新数据库记录: {} (provider: {})", existingUser.getId(), provider);
                        } else {
                            log.info("用户邮箱验证成功，更新数据库记录: {}", existingUser.getId());
                        }
                        user = existingUser; // 使用更新后的用户信息
                    } else {
                        // 创建新用户记录
                        User savedUser = userService.createUser(user);
                        if (isOAuth) {
                            log.info("OAuth 登录成功，保存到数据库: {} (provider: {})", savedUser.getId(), provider);
                        } else {
                            log.info("用户邮箱验证成功，保存到数据库: {}", savedUser.getId());
                        }
                        user = savedUser; // 使用保存后的用户信息
                    }
                } catch (Exception e) {
                    // 保存失败不影响登录流程，但记录错误
                    log.error("保存用户数据到数据库失败: {}", e.getMessage(), e);
                    // 继续登录流程，但提示用户可能需要联系管理员
                }
                
                // P1 安全修复：防止会话固定攻击 - 重新生成会话
                String oldSessionId = session.getId();
                session.invalidate();
                session = request.getSession(true);
                if (isOAuth) {
                    log.debug("OAuth 登录后会话已重新生成: {} -> {}", oldSessionId, session.getId());
                } else {
                    log.debug("邮箱验证后会话已重新生成: {} -> {}", oldSessionId, session.getId());
                }
                
                // 保存用户信息和令牌到新会话
                session.setAttribute(SESSION_USER, user);
                session.setAttribute(SESSION_ACCESS_TOKEN, access_token);
                if (refresh_token != null && !refresh_token.isEmpty()) {
                    session.setAttribute(SESSION_REFRESH_TOKEN, refresh_token);
                }
                
                // 根据认证类型设置成功消息和日志
                if (isOAuth) {
                    log.info("OAuth 登录成功: {} (provider: {})", maskEmail(user.getEmail()), provider);
                    model.addAttribute("success", "登录成功！欢迎回来！");
                } else if (isEmailVerification) {
                    log.info("邮箱验证成功，用户自动登录: {} (类型: {})", maskEmail(user.getEmail()), type);
                    if ("signup".equals(type)) {
                        model.addAttribute("success", "邮箱验证成功！欢迎加入！");
                    } else {
                        model.addAttribute("success", "邮箱验证成功！");
                    }
                } else {
                    log.info("认证成功，用户自动登录: {}", maskEmail(user.getEmail()));
                    model.addAttribute("success", "登录成功！");
                }
                
                return "redirect:/dashboard";
            } catch (Exception e) {
                // 安全修复：不泄露具体错误信息
                String logMsg = isOAuth 
                    ? "处理 OAuth 登录回调失败 (provider: {})" 
                    : "处理邮箱验证回调失败";
                log.error(logMsg, isOAuth ? provider : "", e);
                
                // 检查是否是 token 无效的错误
                String errorMessage = e.getMessage();
                if (errorMessage != null && (errorMessage.contains("Invalid") 
                        || errorMessage.contains("expired") 
                        || errorMessage.contains("invalid_token"))) {
                    String errorMsg = isOAuth 
                        ? "登录失败：访问令牌已过期或无效，请重新登录。" 
                        : "邮箱验证失败：验证链接已过期或无效，请重新请求验证邮件。";
                    model.addAttribute("error", errorMsg);
                } else {
                    String errorMsg = isOAuth 
                        ? "登录失败，请重试或联系管理员。" 
                        : "邮箱验证失败，请重试或联系管理员。";
                    model.addAttribute("error", errorMsg);
                }
                return "auth/login";
            }
        } else {
            // 如果没有 access_token，可能是通过 fragment 传递的，需要前端处理
            String logMsg = isOAuth 
                ? "OAuth 登录回调中没有 access_token 参数，可能需要前端 JavaScript 处理 (provider: {})" 
                : "邮箱验证回调中没有 access_token 参数，可能需要前端 JavaScript 处理";
            log.warn(logMsg, isOAuth ? provider : "");
            model.addAttribute("title", isOAuth ? "OAuth 登录" : "邮箱验证");
            // 将 provider 参数传递给前端页面
            if (isOAuth) {
                model.addAttribute("provider", provider);
            }
            return "auth/auth-callback";
        }
    }

    /**
     * 重新发送验证邮件（已禁用）
     * 注意：Supabase 没有直接的重新发送验证邮件 API
     * 如果需要此功能，可以通过重新注册（如果用户不存在）或使用其他方式实现
     */
    // @PostMapping("/auth/resend-verification")
    // public String resendVerificationEmail(
    //         @RequestParam String email,
    //         Model model) {
    //     try {
    //         // 尝试重新注册（如果用户已存在，Supabase 会返回错误，但可能会发送邮件）
    //         // 或者提示用户检查邮箱
    //         log.info("用户请求重新发送验证邮件: {}", email);
    //         
    //         // 注意：Supabase 可能没有直接的重新发送验证邮件 API
    //         // 这里提供一个提示
    //         model.addAttribute("email", email);
    //         model.addAttribute("title", "重新发送验证邮件");
    //         model.addAttribute("info", 
    //             "如果您的邮箱未验证，请检查您的收件箱（包括垃圾邮件文件夹）。" +
    //             "如果仍未收到，可以尝试重新注册或联系管理员。");
    //         return "auth/email-verification-pending";
    //     } catch (Exception e) {
    //         log.error("重新发送验证邮件失败，email: {}", email, e);
    //         model.addAttribute("error", "操作失败: " + e.getMessage());
    //         return "auth/email-verification-pending";
    //     }
    // }
}

