package com.example.ordersystem.controller;

import com.example.ordersystem.entity.Order;
import com.example.ordersystem.security.SecurityUser;
import com.example.ordersystem.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class OrderController {

    @Autowired
    private OrderService orderService;

    // 获取当前登录用户的 userId，这是其中一种方法，但我们目前可以直接使用@AuthenticationPrincipal 注解
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof SecurityUser securityUser) {
            return securityUser.getUserId();
        }
        throw new IllegalStateException("当前用户未登录");
    }

    @GetMapping("/orders")
    public String ordersPage(@AuthenticationPrincipal SecurityUser user, Model model) {
        Long userId = user.getUserId();
        List<Order> orders = orderService.getOrdersByUserId(userId);
        model.addAttribute("orders", orders);
        model.addAttribute("username", user.getUsername());
        return "orders";
    }

    @PostMapping("/order/create")
    public String createOrder(@RequestParam String productName,
                              @RequestParam Integer quantity,
                              @AuthenticationPrincipal SecurityUser user,
                              RedirectAttributes redirectAttributes) {
        Long userId = user.getUserId();
        try {
            orderService.createOrder(userId, productName, quantity);
            redirectAttributes.addFlashAttribute("success", "下单成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "下单失败");
        }
        return "redirect:/orders";
    }

    @PostMapping("/order/cancel/{orderId}")
    public String cancelOrder(@PathVariable Long orderId,
                              @AuthenticationPrincipal SecurityUser user,
                              RedirectAttributes redirectAttributes) {
        Long userId = user.getUserId();
        boolean success = orderService.cancelOrder(orderId, userId);
        if (success) {
            redirectAttributes.addFlashAttribute("success", "订单已取消");
        } else {
            redirectAttributes.addFlashAttribute("error", "取消失败");
        }
        return "redirect:/orders";
    }
}