package com.hmdp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmapper.VoucherMapper;
import com.hmapper.VoucherStockMapper;
import com.hmapper.VoucherOrderMapper;
import com.hmdp.dto.Result;
import com.hmdp.dto.UserDTO;
import com.hmdp.entity.Voucher;
import com.hmdp.entity.VoucherOrder;
import com.hmdp.entity.VoucherStock;
import com.hmdp.service.IVoucherService;
import com.hmdp.utils.RedisConstants;
import com.hmdp.utils.UserHolder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class VoucherServiceImpl extends ServiceImpl<VoucherMapper, Voucher> implements IVoucherService {

    @Resource
    private VoucherStockMapper voucherStockMapper;

    @Resource
    private VoucherOrderMapper voucherOrderMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<List<Voucher>> queryVoucherOfShop(Long shopId) {
        List<Voucher> vouchers = lambdaQuery()
                .eq(Voucher::getShopId, shopId)
                .eq(Voucher::getStatus, 1)
                .list();
        return Result.ok(vouchers);
    }

    @Override
    @Transactional
    public Result<Void> addSeckillVoucher(Voucher voucher) {
        // 保存优惠券
        save(voucher);
        // 保存库存
        VoucherStock stock = new VoucherStock();
        stock.setVoucherId(voucher.getId());
        stock.setStock(voucher.getComments()); // comments 字段暂存库存
        stock.setBeginTime(voucher.getUpdateTime());
        stock.setEndTime(voucher.getUpdateTime().plusDays(30));
        voucherStockMapper.insert(stock);
        // 缓存库存到 Redis
        stringRedisTemplate.opsForValue().set(
                RedisConstants.SECKILL_STOCK_KEY + voucher.getId(),
                stock.getStock().toString()
        );
        return Result.ok();
    }

    @Override
    @Transactional
    public Result<Void> seckillVoucher(Long voucherId) {
        // 1. 查询优惠券
        Voucher voucher = getById(voucherId);
        if (voucher == null) {
            return Result.fail("优惠券不存在");
        }
        // 2. 判断时间
        VoucherStock stock = voucherStockMapper.selectById(voucherId);
        if (stock.getBeginTime().isAfter(LocalDateTime.now())) {
            return Result.fail("秒杀尚未开始");
        }
        if (stock.getEndTime().isBefore(LocalDateTime.now())) {
            return Result.fail("秒杀已经结束");
        }
        // 3. 判断库存（Redis 预扣库存）
        String stockKey = RedisConstants.SECKILL_STOCK_KEY + voucherId;
        Integer remain = Integer.parseInt(
                stringRedisTemplate.opsForValue().get(stockKey));
        if (remain == null || remain <= 0) {
            return Result.fail("库存不足");
        }
        // 4. 判断是否已抢购
        UserDTO user = UserHolder.getUser();
        String orderKey = RedisConstants.SECKILL_ORDER_KEY + voucherId;
        Boolean isMember = stringRedisTemplate.opsForSet().isMember(orderKey, user.getId().toString());
        if (Boolean.TRUE.equals(isMember)) {
            return Result.fail("每人限购一张");
        }
        // 5. 扣减 Redis 库存
        stringRedisTemplate.opsForValue().decrement(stockKey);
        // 6. 记录已抢购
        stringRedisTemplate.opsForSet().add(orderKey, user.getId().toString());
        // 7. 创建订单（同步写数据库，生产环境建议异步消息队列）
        VoucherOrder order = new VoucherOrder();
        order.setUserId(user.getId());
        order.setVoucherId(voucherId);
        order.setPayType(1);
        order.setStatus(1);
        order.setCreateTime(LocalDateTime.now());
        voucherOrderMapper.insert(order);
        return Result.ok();
    }
}
