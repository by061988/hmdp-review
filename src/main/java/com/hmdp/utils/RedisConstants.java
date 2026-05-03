package com.hmdp.utils;

/**
 * Redis Key 常量
 */
public class RedisConstants {

    /** 登录验证码前缀 */
    public static final String LOGIN_CODE_KEY = "login:code:";
    /** 验证码有效期 2 分钟 */
    public static final Long LOGIN_CODE_TTL = 2L;

    /** 登录 Token 前缀 */
    public static final String LOGIN_USER_KEY = "login:token:";
    /** Token 有效期 30 分钟 */
    public static final Long LOGIN_USER_TTL = 30L;

    /** 商户缓存前缀 */
    public static final String CACHE_SHOP_KEY = "cache:shop:";
    /** 商户缓存 TTL 30 分钟 */
    public static final Long CACHE_SHOP_TTL = 30L;

    /** 空值缓存 TTL 2 分钟（防穿透） */
    public static final Long CACHE_NULL_TTL = 2L;

    /** 商户类型缓存前缀 */
    public static final String CACHE_SHOP_TYPE_KEY = "cache:shop:type:";
    public static final Long CACHE_SHOP_TYPE_TTL = 30L;

    /** 秒杀券库存前缀 */
    public static final String SECKILL_STOCK_KEY = "seckill:stock:";
    /** 秒杀订单前缀（set） */
    public static final String SECKILL_ORDER_KEY = "seckill:order:";

    /** 点赞笔记 Set 前缀 */
    public static final String BLOG_LIKED_KEY = "blog:liked:";
    /** 关注用户前缀 */
    public static final String FOLLOW_USER_KEY = "follow:user:";
}
