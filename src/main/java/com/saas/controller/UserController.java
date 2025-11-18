package com.saas.controller;

import com.saas.entity.User;
import com.saas.service.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 * 提供用户相关的 Web 接口
 */
@Slf4j
@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 获取用户列表页面
     */
    @GetMapping
    public String listUsers(Model model) {
        try {
            List<User> users = userService.getAllUsers();
            model.addAttribute("users", users);
            return "users/list";
        } catch (Exception e) {
            log.error("获取用户列表失败", e);
            model.addAttribute("error", "获取用户列表失败: " + e.getMessage());
            return "error";
        }
    }

    /**
     * 获取用户详情页面
     */
    @GetMapping("/{id}")
    public String getUser(@PathVariable String id, Model model) {
        try {
            User user = userService.getUserById(id);
            model.addAttribute("user", user);
            return "users/detail";
        } catch (Exception e) {
            log.error("获取用户失败，ID: {}", id, e);
            model.addAttribute("error", "获取用户失败: " + e.getMessage());
            return "error";
        }
    }

    /**
     * 创建用户页面
     */
    @GetMapping("/create")
    public String createUserForm(Model model) {
        model.addAttribute("user", new User());
        return "users/create";
    }

    /**
     * 处理创建用户
     */
    @PostMapping
    public String createUser(@ModelAttribute User user, Model model) {
        try {
            User createdUser = userService.createUser(user);
            return "redirect:/users/" + createdUser.getId();
        } catch (Exception e) {
            log.error("创建用户失败", e);
            model.addAttribute("error", "创建用户失败: " + e.getMessage());
            model.addAttribute("user", user);
            return "users/create";
        }
    }

    /**
     * REST API: 获取所有用户（JSON）
     */
    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<List<User>> getAllUsersApi() {
        try {
            List<User> users = userService.getAllUsers();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            log.error("获取用户列表失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * REST API: 根据 ID 获取用户（JSON）
     */
    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<User> getUserApi(@PathVariable String id) {
        try {
            User user = userService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            log.error("获取用户失败，ID: {}", id, e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * REST API: 创建用户（JSON）
     */
    @PostMapping("/api")
    @ResponseBody
    public ResponseEntity<User> createUserApi(@RequestBody User user) {
        try {
            User createdUser = userService.createUser(user);
            return ResponseEntity.ok(createdUser);
        } catch (Exception e) {
            log.error("创建用户失败", e);
            return ResponseEntity.badRequest().build();
        }
    }
}

