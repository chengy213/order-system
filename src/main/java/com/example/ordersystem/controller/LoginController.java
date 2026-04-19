package com.example.ordersystem.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    /**
     * 显示登录页面（仅做自定义登录页面展示）
     * Spring Security 会自动处理认证，如果已经登录，会重定向到 /orders
     */
    @GetMapping("/login")
    public String loginPage() {
        //已经完全由com.example.ordersystem.config.SecurityConfig.filterChain的实现托管
        return "login";
    }

    // 此方法仅用于展示，实际不会被执行，因为 /logout 已被安全配置覆盖
//    @GetMapping("/logout")
//    public String logout() {
//        // 实际登出由 Spring Security 的 /logout 处理
//        // 此方法仅用于展示，实际不会被执行，因为 /logout 已被安全配置覆盖
//        return "redirect:/welcome";
//    }
}