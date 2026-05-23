package com.aidrama.test.common.config.integration;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TestEntityMapper extends BaseMapper<TestEntity> {
}
