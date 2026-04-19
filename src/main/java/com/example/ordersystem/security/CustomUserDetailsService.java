package com.example.ordersystem.security;

import com.example.ordersystem.entity.User;
import com.example.ordersystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

//用户提交表单（用户名+明文密码）
//        ↓
//UsernamePasswordAuthenticationFilter
//         ↓
//AuthenticationManager (ProviderManager)
//         ↓
//DaoAuthenticationProvider
//         ↓
//调用 CustomUserDetailsService.loadUserByUsername(username)
//         ↓
//从数据库获取 User 实体 → 转换为 UserDetails
//         ↓
//PasswordEncoder.matches(明文密码, UserDetails.getPassword())
//         ↓
//成功 → 创建 Authentication 对象，存入 SecurityContextHolder
//         ↓
//[新增]SecurityContextPersistenceFilter 将 SecurityContext 存入 HttpSession
//         ↓
//[新增]由于 SessionRepositoryFilter 已包装 HttpSession，该存储操作实际由 RedisIndexedSessionRepository 完成，数据写入 Redis
//         ↓
//后续请求中，SessionRepositoryFilter 从 Redis 读取会话，恢复 SecurityContext
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));

        // 返回自定义的 SecurityUser 对象
        return new SecurityUser(user);
    }
}