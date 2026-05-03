package com.hmdp.dto;

import lombok.Data;
import javax.validation.constraints.Pattern;

@Data
public class LoginFormDTO {
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Pattern(regexp = "^\\d{4,6}$", message = "验证码格式不正确")
    private String code;

    private String password;
}
