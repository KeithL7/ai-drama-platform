package com.aidrama.core.health.service.impl;

import com.aidrama.core.health.entity.HealthCheckEntity;
import com.aidrama.core.health.mapper.HealthCheckMapper;
import com.aidrama.core.health.service.HealthService;
import com.aidrama.core.health.vo.HealthVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthServiceImpl implements HealthService {

    private final HealthCheckMapper healthCheckMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public HealthVO ping() {
        LocalDateTime dbNow = healthCheckMapper.selectDatabaseNow();

        HealthCheckEntity record = new HealthCheckEntity();
        record.setStatus("OK");
        record.setCheckedAt(dbNow);
        healthCheckMapper.insert(record);

        log.info("health ping OK, dbNow={}", dbNow);

        HealthVO vo = new HealthVO();
        vo.setStatus("OK");
        vo.setDbTime(dbNow);
        vo.setRecordId(record.getId());
        return vo;
    }
}
