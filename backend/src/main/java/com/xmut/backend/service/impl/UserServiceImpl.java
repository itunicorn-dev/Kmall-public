package com.xmut.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xmut.backend.entity.User;
import com.xmut.backend.mapper.UserMapper;
import com.xmut.backend.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户对象
     */
    @Override
    public User getByUsername(String username) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        return getOne(wrapper);
    }

    /**
     * 根据用户类型查询用户列表
     * @param type 用户类型
     * @return 用户列表
     */
    @Override
    public List<User> getByType(Integer type) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("type", type);
        return list(wrapper);
    }
}
