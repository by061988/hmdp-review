package com.hmdp.controller;

import com.hmdp.dto.LoginFormDTO;
import com.hmdp.dto.Result;
import com.hmdp.entity.User;
import com.hmdp.service.IUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private IUserService userService;

    /**
     * 发送短信验证码
     */
    @PostMapping("/code")
    public Result<Void> sendCode(@RequestParam("phone") String phone) {
        return userService.sendCode(phone);
    }

    /**
     * 短信登录
     */
    @PostMapping("/login")
    public Result<String> login(@Valid @RequestBody LoginFormDTO loginForm) {
        return userService.login(loginForm);
    }

    /**
     * 密码登录
     */
    @PostMapping("/login/password")
    public Result<String> loginByPassword(@Valid @RequestBody LoginFormDTO loginForm) {
        return userService.loginByPassword(loginForm);
    }

    /**
     * 获取当前登录用户
     */
    @GetMapping("/me")
    public Result<User> me() {
        return userService.getMe();
    }

    /**
     * 根据 id 查用户
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable("id") Long id) {
        return userService.getUserById(id);
    }
}
