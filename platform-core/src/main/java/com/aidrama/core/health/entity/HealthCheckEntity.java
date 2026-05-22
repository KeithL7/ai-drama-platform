package com.aidrama.core.health.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 健康检查记录(切片 1 用于跑通端到端链路).
 */
@Data
@TableName("health_check")
public class HealthCheckEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String status;

    @TableField("checked_at")
    private LocalDateTime checkedAt;
}
