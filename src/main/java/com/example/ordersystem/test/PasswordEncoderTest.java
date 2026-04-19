package com.example.ordersystem.test;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordEncoderTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println(encoder.encode("123456"));
        System.out.println(encoder.encode("test123"));
    }
}

//"""
//一、Cookie 值与 Redis Key 的映射关系
//1. 浏览器 Cookie
//你看到的名称为 SESSION，值为：
//text
//        ZmU3MjZjNmQtNjg4NS00OGE1LTllMmMtOWQ3MmUwYmJhNjBi
//这个字符串实际上是 session id 的 Base64 编码。
//        2. 解码得到原始 session id
//将上述字符串进行 Base64 解码：
//text
//echo "ZmU3MjZjNmQtNjg4NS00OGE1LTllMmMtOWQ3MmUwYmJhNjBi" | base64 -d
//输出结果为：
//text
//fe726c6d-6885-48a5-9e2c-9d72e0bba60b
//这正是你在 Redis 中看到的 key 的末尾部分：
//text
//order:session:sessions:fe726c6d-6885-48a5-9e2c-9d72e0bba60b
//3. Redis Key 的构成规则
//Spring Session 使用 RedisIndexedSessionRepository 存储会话，key 的默认模式为：
//text
//        <namespace>:sessions:<session-id>
//        • <namespace> 由配置项 spring.session.redis.namespace 指定，你的配置是 order:session。
//        • sessions 是固定段。
//        • <session-id> 是原始的 UUID 格式 session id。
//因此，完整 key 为：order:session:sessions:fe726c6d-6885-48a5-9e2c-9d72e0bba60b。
//"""