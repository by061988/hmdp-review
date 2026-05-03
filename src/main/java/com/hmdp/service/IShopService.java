package com.hmdp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hmdp.dto.Result;
import com.hmdp.entity.Shop;

public interface IShopService extends IService<Shop> {

    /**
     * 根据 id 查询商户（带 Redis 缓存）
     */
    Result<Shop> queryById(Long id);

    /**
     * 更新商户信息
     */
    Result<Void> updateShop(Shop shop);
}
