package com.hmdp.interceptor;

import com.hmdp.dto.UserDTO;
import com.hmdp.utils.JwtUtils;
import com.hmdp.utils.UserHolder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * Token 刷新拦截器（第一个，拦截所有请求）
 */
public class RefreshTokenInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate stringRedisTemplate;

    public RefreshTokenInterceptor(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        // 获取 Authorization 头
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            return true; // 放行，由第二个拦截器判断是否需要登录
        }
        token = token.substring(7);

        // 解析 token
        Long userId = JwtUtils.parseToken(token);
        if (userId == null) {
            return true;
        }

        // 从 Redis 获取用户信息
        String key = "login:token:" + token;
        Map<Object, Object> userMap = stringRedisTemplate.opsForHash().entries(key);
        if (userMap.isEmpty()) {
            return true;
        }

        // 存入 ThreadLocal
        UserDTO userDTO = new UserDTO();
        userDTO.setId(userId);
        userDTO.setNickName((String) userMap.get("nickName"));
        userDTO.setIcon((String) userMap.get("icon"));
        UserHolder.saveUser(userDTO);

        // 刷新 token 过期时间
        stringRedisTemplate.expire(key, java.util.concurrent.TimeUnit.MINUTES.toSeconds(30));

        return true;
    }
}
