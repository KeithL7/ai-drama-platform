package com.aidrama.test;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.aidrama.common", "com.aidrama.test"})
@MapperScan("com.aidrama.test.common.config.integration")
public class TestApplication {
}
