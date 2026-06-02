package com.catmall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.catmall.entity.Checkin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

@Mapper
public interface CheckinMapper extends BaseMapper<Checkin> {

    @Select("SELECT * FROM t_checkin WHERE user_id = #{userId} AND checkin_date = #{date}")
    Checkin selectByUserIdAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);
}
