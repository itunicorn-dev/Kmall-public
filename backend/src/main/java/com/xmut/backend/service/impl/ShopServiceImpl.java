package com.xmut.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xmut.backend.entity.Shop;
import com.xmut.backend.mapper.ShopMapper;
import com.xmut.backend.service.ShopService;
import org.springframework.stereotype.Service;

/**
 * 商店Service实现类
 */
@Service
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements ShopService {

}
