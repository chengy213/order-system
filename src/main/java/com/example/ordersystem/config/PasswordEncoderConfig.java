package com.example.ordersystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordEncoderConfig {

//在 Spring Security 中，PasswordEncoder 的常用实现是 BCryptPasswordEncoder，它使用的是 BCrypt 算法，单向哈希（不可逆）！！！
//
//算法类型：单向哈希（不可逆），并非加密（可逆）。BCrypt 内部结合了 加盐（salt） 和 多次迭代，生成固定长度（60 字符）的哈希值。
//
//为什么不可逆：哈希函数是单向的，无法从哈希值反推出原始密码。验证时，将用户输入的明文密码与存储的哈希值进行比对（通过相同的算法和盐重新计算哈希，再比较），而不是解密。
//
//安全性：BCrypt 内置了盐和可调节的工作因子（成本因子），有效抵御彩虹表攻击和暴力破解。即使数据库泄露，攻击者也难以还原密码。
    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt 强度默认 10，可根据需要调整
        return new BCryptPasswordEncoder();
    }
}