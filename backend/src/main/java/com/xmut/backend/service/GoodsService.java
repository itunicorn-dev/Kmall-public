package com.xmut.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xmut.backend.entity.Goods;

import java.util.List;

public interface GoodsService extends IService<Goods> {
    List<Goods> list(String keyword);
    List<Goods> listByShopId(String shopId);
}
