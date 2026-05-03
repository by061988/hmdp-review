package com.hmdp.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmapper.UserMapper;
import com.hmdp.dto.LoginFormDTO;
import com.hmdp.dto.Result;
import com.hmdp.dto.UserDTO;
import com.hmdp.entity.User;
import com.hmdp.service.IUserService;
import com.hmdp.utils.JwtUtils;
import com.hmdp.utils.RedisConstants;
import com.hmdp.utils.UserHolder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<Void> sendCode(String phone) {
        // 校验手机号
        if (StrUtil.isBlank(phone)) {
            return Result.fail("手机号不能为空");
        }
        // 生成 6 位验证码
        String code = RandomUtil.randomNumbers(6);
        // 保存到 Redis
        stringRedisTemplate.opsForValue().set(
                RedisConstants.LOGIN_CODE_KEY + phone,
                code,
                RedisConstants.LOGIN_CODE_TTL,
                TimeUnit.MINUTES
        );
        // 模拟发送（实际接入短信 SDK，此处打印到控制台）
        System.out.println("【街巷点评】向手机 " + phone + " 发送验证码：" + code);
        return Result.ok();
    }

    @Override
    public Result<String> login(LoginFormDTO loginForm) {
        String phone = loginForm.getPhone();
        if (StrUtil.isBlank(phone)) {
            return Result.fail("手机号不能为空");
        }
        // 校验验证码
        String cacheCode = stringRedisTemplate.opsForValue()
                .get(RedisConstants.LOGIN_CODE_KEY + phone);
        if (cacheCode == null || !cacheCode.equals(loginForm.getCode())) {
            return Result.fail("验证码错误");
        }
        // 查找或创建用户
        User user = lambdaQuery().eq(User::getPhone, phone).one();
        if (user == null) {
            user = createUserWithPhone(phone);
        }
        // 生成 Token 并缓存到 Redis
        return cacheAndReturnToken(user);
    }

    @Override
    public Result<String> loginByPassword(LoginFormDTO loginForm) {
        String phone = loginForm.getPhone();
        String password = loginForm.getPassword();
        if (StrUtil.isBlank(phone) || StrUtil.isBlank(password)) {
            return Result.fail("手机号或密码不能为空");
        }
        User user = lambdaQuery().eq(User::getPhone, phone).one();
        if (user == null || !BCrypt.checkpw(password, user.getPassword())) {
            return Result.fail("手机号或密码错误");
        }
        return cacheAndReturnToken(user);
    }

    @Override
    public Result<User> getMe() {
        UserDTO userDTO = UserHolder.getUser();
        if (userDTO == null) {
            return Result.fail("未登录");
        }
        User user = getById(userDTO.getId());
        if (user == null) {
            return Result.fail("用户不存在");
        }
        user.setPassword(null); // 脱敏
        return Result.ok(user);
    }

    @Override
    public Result<User> getUserById(Long id) {
        User user = getById(id);
        if (user == null) {
            return Result.fail("用户不存在");
        }
        user.setPassword(null);
        return Result.ok(user);
    }

    // ==================== 私有方法 ====================

    private User createUserWithPhone(String phone) {
        User user = new User();
        user.setPhone(phone);
        user.setNickName("用户" + RandomUtil.randomString(6));
        user.setPassword(BCrypt.hashpw("123456")); // 默认密码
        save(user);
        return user;
    }

    private Result<String> cacheAndReturnToken(User user) {
        String token = JwtUtils.createToken(user.getId());
        // 存储用户信息到 Redis Hash
        Map<String, String> userMap = new HashMap<>();
        userMap.put("id", user.getId().toString());
        userMap.put("nickName", user.getNickName());
        userMap.put("icon", user.getIcon() != null ? user.getIcon() : "");
        stringRedisTemplate.opsForHash().putAll(
                RedisConstants.LOGIN_USER_KEY + token, userMap
        );
        stringRedisTemplate.expire(
                RedisConstants.LOGIN_USER_KEY + token,
                RedisConstants.LOGIN_USER_TTL,
                TimeUnit.MINUTES
        );
        return Result.ok(token);
    }
}
