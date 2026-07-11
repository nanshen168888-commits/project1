package com.platform.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.user.entity.User;

import java.util.List;

public interface UserService extends IService<User> {

    /**
     * 根据ID获取用户（带缓存）
     */
    User getUserById(Long id);

    /**
     * 更新用户（清除缓存）
     */
    boolean updateUserById(User user);

    /**
     * 删除用户（清除缓存）
     */
    boolean deleteUserById(Long id);

    /**
     * 获取用户列表（带缓存）
     */
    List<User> getListWithCache();
}