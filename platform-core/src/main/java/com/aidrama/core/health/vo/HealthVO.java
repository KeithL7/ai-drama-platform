package com.aidrama.core.health.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "健康检查响应")
public class HealthVO {

    @Schema(description = "状态(OK 表示数据库连接正常)")
    private String status;

    @Schema(description = "数据库当前时间")
    private LocalDateTime dbTime;

    @Schema(description = "本次健康检查记录的数据库 ID")
    private Long recordId;
}
