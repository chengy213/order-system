package com.example.ordersystem.controller;

import com.example.ordersystem.security.SecurityUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WelcomeController {

    @GetMapping({"/", "/welcome"})
    public String home() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // 如果用户已认证且不是匿名用户，则重定向到订单页
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getPrincipal())) {
            //用户已经认证或登录
            SecurityUser user = (SecurityUser) authentication.getPrincipal();
            System.out.println("[allen] user id="+user.getUserId()+" already login, redirect to orders page");
            return "redirect:/orders";
        }
        return "welcome";
    }
}