package com.example.ordersystem.config;

import com.example.ordersystem.security.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // 公开访问的路径
                        .requestMatchers("/", "/welcome", "/login", "/css/**", "/js/**", "/error").permitAll()
                        // 其余所有请求都需要认证
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")          // 自定义登录页面 URL
                        .loginProcessingUrl("/login") // 登录表单提交的 URL（POST）
                        // 第二个参数 true 表示总是使用此 URL，忽略保存的请求
                        .defaultSuccessUrl("/orders", true) // 登录成功后跳转
                        .failureUrl("/login?error")   // 登录失败跳转
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/welcome")
                        .permitAll()
                        //.logoutRequestMatcher(new AntPathRequestMatcher("/logout", "GET"))  // 允许 GET
                )
                .sessionManagement(session -> session
                        .sessionFixation().migrateSession() // 登录后创建新 session，防止会话固定攻击
                );

        return http.build();
    }
}