package com.example.ordersystem.service;

import com.example.ordersystem.entity.Order;
import com.example.ordersystem.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_KEY_PREFIX = "orders:user:";

    // 获取用户订单列表（带缓存）
    public List<Order> getOrdersByUserId(Long userId) {
        String cacheKey = CACHE_KEY_PREFIX + userId;
        // 1. 从 Redis 缓存中取
        List<Order> cachedOrders = (List<Order>) redisTemplate.opsForValue().get(cacheKey);
        if (cachedOrders != null) {
            return cachedOrders;
        }
        // 2. 缓存未命中，查数据库
        List<Order> orders = orderRepository.findByUserIdOrderByCreateTimeDesc(userId);
        // 3. 存入 Redis，过期时间 1 小时
        redisTemplate.opsForValue().set(cacheKey, orders, 1, TimeUnit.HOURS);
        return orders;
    }

    // 下单
    public Order createOrder(Long userId, String productName, Integer quantity) {
        Order order = new Order();
        order.setOrderNo(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        order.setUserId(userId);
        order.setProductName(productName);
        order.setQuantity(quantity);
        order.setStatus(0); // 正常
        order.setCreateTime(LocalDateTime.now());
        Order saved = orderRepository.save(order);
        // 清除该用户的订单缓存
        clearUserOrderCache(userId);
        return saved;
    }

    // 取消订单
    public boolean cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null || !order.getUserId().equals(userId) || order.getStatus() == 1) {
            return false;
        }
        order.setStatus(1);
        orderRepository.save(order);
        // 清除该用户的订单缓存
        clearUserOrderCache(userId);
        return true;
    }

    // 清除缓存
    private void clearUserOrderCache(Long userId) {
        String cacheKey = CACHE_KEY_PREFIX + userId;
        redisTemplate.delete(cacheKey);
    }
}