package com.sky.service;

import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;

public interface UserService {
    /**
     * 微信登录
     * @param userLoginDTO 登录参数
     * @return 用户实体对象
     */
    User wxLogin(UserLoginDTO userLoginDTO);
}