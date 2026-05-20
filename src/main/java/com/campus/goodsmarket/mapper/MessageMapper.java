package com.campus.goodsmarket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.goodsmarket.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    @Select("SELECT m.*, s.real_name as sender_name, r.real_name as receiver_name, g.title as goods_title " +
            "FROM message m LEFT JOIN t_user s ON m.sender_id = s.id " +
            "LEFT JOIN t_user r ON m.receiver_id = r.id " +
            "LEFT JOIN goods g ON m.goods_id = g.id " +
            "WHERE (m.sender_id = #{userId} AND m.receiver_id = #{otherUserId}) " +
            "OR (m.sender_id = #{otherUserId} AND m.receiver_id = #{userId}) " +
            "ORDER BY m.create_time ASC")
    List<Message> selectConversation(@Param("userId") Long userId, @Param("otherUserId") Long otherUserId);

    @Select("SELECT DISTINCT CASE WHEN m.sender_id = #{userId} THEN m.receiver_id ELSE m.sender_id END as other_user_id " +
            "FROM message m WHERE m.sender_id = #{userId} OR m.receiver_id = #{userId}")
    List<Long> selectContactUserIds(@Param("userId") Long userId);
}
