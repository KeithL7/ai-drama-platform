package com.aidrama.core.health.service;

import com.aidrama.core.health.vo.HealthVO;

public interface HealthService {

    /**
     * 健康检查:插入一条 health_check 记录,返回当前数据库时间.
     */
    HealthVO ping();
}
