package com.aidrama.core.health.mapper;

import com.aidrama.core.health.entity.HealthCheckEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

@Mapper
public interface HealthCheckMapper extends BaseMapper<HealthCheckEntity> {

    /**
     * 直接向数据库要当前时间,用于验证 JDBC 连接活着.
     */
    @Select("SELECT LOCALTIMESTAMP")
    LocalDateTime selectDatabaseNow();
}
