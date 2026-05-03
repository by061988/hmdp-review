package com.hmdp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hmdp.dto.Result;
import com.hmdp.entity.Voucher;

import java.util.List;

public interface IVoucherService extends IService<Voucher> {

    /**
     * 查询商户的优惠券列表
     */
    Result<List<Voucher>> queryVoucherOfShop(Long shopId);

    /**
     * 新增秒杀券
     */
    Result<Void> addSeckillVoucher(Voucher voucher);

    /**
     * 秒杀抢购
     */
    Result<Void> seckillVoucher(Long voucherId);
}
