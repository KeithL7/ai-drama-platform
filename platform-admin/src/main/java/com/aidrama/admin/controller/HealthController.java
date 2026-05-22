package com.aidrama.admin.controller;

import com.aidrama.common.result.ApiResponse;
import com.aidrama.core.health.service.HealthService;
import com.aidrama.core.health.vo.HealthVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查接口.
 *
 * <p>切片 1 唯一对外暴露的业务接口,验证 前端 → 后端 → 数据库 链路通畅.
 */
@Tag(name = "健康检查", description = "切片 1 端到端联调")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HealthController {

    private final HealthService healthService;

    @Operation(summary = "数据库健康检查",
            description = "向 health_check 表插入一条记录,返回数据库当前时间")
    @GetMapping("/health")
    public ApiResponse<HealthVO> health() {
        return ApiResponse.success(healthService.ping());
    }
}
