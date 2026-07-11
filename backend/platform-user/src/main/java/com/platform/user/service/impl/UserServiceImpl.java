package com.platform.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.util.CacheUtil;
import com.platform.user.entity.User;
import com.platform.user.mapper.UserMapper;
import com.platform.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final CacheUtil cacheUtil;

    public User getUserById(Long id) {
        // 1. 先从缓存获取
        String cacheKey = CacheUtil.userKey(id);
        User cachedUser = cacheUtil.get(cacheKey, User.class);
        if (cachedUser != null) {
            return cachedUser;
        }

        // 2. 缓存未命中，从数据库查询
        User user = baseMapper.selectById(id);
        if (user != null) {
            // 3. 存入缓存（1小时）
            cacheUtil.set(cacheKey, user, 3600);
        }
        return user;
    }

    public boolean updateUserById(User user) {
        boolean result = baseMapper.updateById(user) > 0;
        if (result) {
            cacheUtil.delete(CacheUtil.userKey(user.getId()));
            cacheUtil.delete(CacheUtil.userListKey());
        }
        return result;
    }

    public boolean deleteUserById(Long id) {
        boolean result = baseMapper.deleteById(id) > 0;
        if (result) {
            cacheUtil.delete(CacheUtil.userKey(id));
            cacheUtil.delete(CacheUtil.userListKey());
        }
        return result;
    }

    public List<User> getListWithCache() {
        // 1. 先从缓存获取用户列表
        String cacheKey = CacheUtil.userListKey();
        @SuppressWarnings("unchecked")
        List<User> cachedList = cacheUtil.get(cacheKey, List.class);
        if (cachedList != null) {
            return cachedList;
        }

        // 2. 缓存未命中，从数据库查询
        List<User> list = baseMapper.selectList(null);
        if (list != null && !list.isEmpty()) {
            // 3. 存入缓存（10分钟）
            cacheUtil.set(cacheKey, list, 600);
        }
        return list;
    }
}