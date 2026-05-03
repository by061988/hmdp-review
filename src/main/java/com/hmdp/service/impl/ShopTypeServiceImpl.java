package com.hmdp.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmapper.ShopTypeMapper;
import com.hmdp.dto.Result;
import com.hmdp.entity.ShopType;
import com.hmdp.service.IShopTypeService;
import com.hmdp.utils.RedisConstants;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<List<ShopType>> queryList() {
        String key = RedisConstants.CACHE_SHOP_TYPE_KEY + "list";
        // 从 Redis 查缓存
        String json = stringRedisTemplate.opsForValue().get(key);
        if (json != null) {
            List<ShopType> types = JSONUtil.toList(json, ShopType.class);
            return Result.ok(types);
        }
        // 查数据库
        List<ShopType> types = lambdaQuery().orderByAsc(ShopType::getSort).list();
        if (types.isEmpty()) {
            return Result.ok(types);
        }
        // 写入缓存
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(types),
                RedisConstants.CACHE_SHOP_TYPE_TTL, TimeUnit.MINUTES);
        return Result.ok(types);
    }
}
