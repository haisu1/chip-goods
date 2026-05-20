package com.campus.goodsmarket.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.campus.goodsmarket.entity.Report;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ReportMapper extends BaseMapper<Report> {

    @Select("SELECT r.*, u.real_name as reporter_name, g.title as goods_title " +
            "FROM report r LEFT JOIN t_user u ON r.reporter_id = u.id " +
            "LEFT JOIN goods g ON r.goods_id = g.id " +
            "${ew.customSqlSegment}")
    IPage<Report> selectReportPageWithRelations(IPage<Report> page, @Param(Constants.WRAPPER) Wrapper<Report> wrapper);
}
