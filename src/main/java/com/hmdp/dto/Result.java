package com.hmdp.dto;

import lombok.Data;
import java.util.HashMap;
import java.util.Map;

@Data
public class Result<T> {
    private Boolean success;
    private String errorMsg;
    private T data;
    private Long total;

    public static <T> Result<T> ok() {
        Result<T> r = new Result<>();
        r.setSuccess(true);
        return r;
    }

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.setSuccess(true);
        r.setData(data);
        return r;
    }

    public static <T> Result<T> ok(T data, Long total) {
        Result<T> r = new Result<>();
        r.setSuccess(true);
        r.setData(data);
        r.setTotal(total);
        return r;
    }

    public static <T> Result<T> fail(String errorMsg) {
        Result<T> r = new Result<>();
        r.setSuccess(false);
        r.setErrorMsg(errorMsg);
        return r;
    }
}
