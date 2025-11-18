package com.saas.controller;

import com.saas.entity.User;
import com.saas.service.faq.FaqService;
import com.saas.service.testimonial.TestimonialService;
import com.saas.service.email.EmailService;
import com.saas.service.payment.PaymentService;
import com.saas.util.SessionUtil;
import com.stripe.model.checkout.Session;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 首页控制器
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PaymentService paymentService;
    private final EmailService emailService;
    private final FaqService faqService;
    private final TestimonialService testimonialService;

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        model.addAttribute("pageTitle", "Java SaaS Template - 轻松构建您的 SaaS 产品");
        // 加载 FAQ 数据
        model.addAttribute("faqs", faqService.getAllFaqs());
        // 加载客户评价数据
        model.addAttribute("testimonials", testimonialService.getAllTestimonials());
        // 传递用户信息（用于导航栏显示）
        User user = SessionUtil.getCurrentUser(session);
        model.addAttribute("user", user);
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        User user = SessionUtil.getCurrentUser(session);
        model.addAttribute("title", "控制台");
        model.addAttribute("user", user);
        return "dashboard/dashboard";
    }

    @GetMapping("/checkout")
    public String checkout(
            @RequestParam(required = false) Long amount,
            @RequestParam(required = false, defaultValue = "usd") String currency,
            Model model) {
        
        if (amount == null) {
            amount = 1000L; // 默认 $10.00
        }

        try {
            String clientSecret = paymentService.createPaymentIntent(amount, currency);
            model.addAttribute("clientSecret", clientSecret);
            model.addAttribute("publishableKey", paymentService.getPublishableKey());
            model.addAttribute("amount", amount);
            model.addAttribute("currency", currency);
        } catch (Exception e) {
            log.error("创建支付意图失败", e);
            model.addAttribute("error", "创建支付失败: " + e.getMessage());
        }

        return "payment/checkout";
    }

    @GetMapping("/checkout-session")
    public String checkoutSession(
            @RequestParam(required = false) Long amount,
            @RequestParam(required = false, defaultValue = "usd") String currency,
            Model model) {
        
        if (amount == null) {
            amount = 1000L;
        }

        try {
            String successUrl = "http://localhost:8080/success?session_id={CHECKOUT_SESSION_ID}";
            String cancelUrl = "http://localhost:8080/cancel";
            
            Session session = (Session) paymentService.createOneTimeCheckoutSession(
                    amount, 
                    currency, 
                    "SaaS Subscription",
                    successUrl, 
                    cancelUrl
            );
            
            return "redirect:" + session.getUrl();
        } catch (Exception e) {
            log.error("创建支付会话失败", e);
            model.addAttribute("error", "创建支付会话失败: " + e.getMessage());
            return "error";
        }
    }

    @GetMapping("/success")
    public String success(@RequestParam(required = false) String session_id, Model model) {
        if (session_id != null) {
            try {
                Session session = (Session) paymentService.getCheckoutSession(session_id);
                model.addAttribute("session", session);
            } catch (Exception e) {
                log.error("获取支付会话失败", e);
            }
        }
        return "payment/success";
    }

    @GetMapping("/cancel")
    public String cancel() {
        return "payment/cancel";
    }

    @PostMapping("/webhook/stripe")
    public String handleStripeWebhook(@RequestParam String payload) {
        // TODO: 实现 Stripe Webhook 处理逻辑
        // 需要验证签名，处理各种事件（payment_intent.succeeded, checkout.session.completed 等）
        log.info("收到 Stripe Webhook: {}", payload);
        return "ok";
    }
}

