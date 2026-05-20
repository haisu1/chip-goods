package com.campus.goodsmarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.goodsmarket.dto.LoginDTO;
import com.campus.goodsmarket.dto.RegisterDTO;
import com.campus.goodsmarket.entity.User;

public interface UserService extends IService<User> {

    User login(LoginDTO loginDTO);

    boolean register(RegisterDTO registerDTO);

    User getByUsername(String username);
}
