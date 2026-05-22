package com.aidrama.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 运营后台启动类.
 *
 * <p>扫描 com.aidrama 下的所有 bean(common + core + admin),
 * 并把 platform-core 的 Mapper 接口都纳入 MyBatis 扫描.
 */
@SpringBootApplication(scanBasePackages = "com.aidrama")
@MapperScan("com.aidrama.core.**.mapper")
public class AdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdminApplication.class, args);
    }
}
