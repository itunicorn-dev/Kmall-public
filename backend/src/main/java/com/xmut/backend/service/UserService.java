package com.xmut.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xmut.backend.entity.User;

import java.util.List;

public interface UserService extends IService<User> {

    User getByUsername(String username);

    List<User> getByType(Integer type);
}
