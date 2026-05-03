package com.hmdp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hmdp.dto.LoginFormDTO;
import com.hmdp.dto.Result;
import com.hmdp.entity.User;

public interface IUserService extends IService<User> {

    /**
     * 发送短信验证码
     */
    Result<Void> sendCode(String phone);

    /**
     * 短信登录
     */
    Result<String> login(LoginFormDTO loginForm);

    /**
     * 密码登录
     */
    Result<String> loginByPassword(LoginFormDTO loginForm);

    /**
     * 获取当前登录用户信息
     */
    Result<User> getMe();

    /**
     * 根据 id 查询用户
     */
    Result<User> getUserById(Long id);
}
