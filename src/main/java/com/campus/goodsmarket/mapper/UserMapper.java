package com.campus.goodsmarket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.goodsmarket.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
