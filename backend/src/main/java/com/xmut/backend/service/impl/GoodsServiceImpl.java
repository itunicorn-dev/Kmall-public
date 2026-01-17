package com.xmut.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xmut.backend.entity.Goods;
import com.xmut.backend.mapper.GoodsMapper;
import com.xmut.backend.service.GoodsService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {

    @Override
    public List<Goods> list(String keyword) {
        QueryWrapper<Goods> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(keyword)) {
            queryWrapper.lambda().like(Goods::getName, keyword);
        }
        return this.list(queryWrapper);
    }

    @Override
    public List<Goods> listByShopId(String shopId) {
        QueryWrapper<Goods> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("shop_id", shopId);
        return this.list(queryWrapper);
    }
}
