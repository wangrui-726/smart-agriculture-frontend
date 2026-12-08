package com.wangrui.agri.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("智慧农业综合管理平台接口")
                .description("PC 管理端、可视化大屏、农户移动端与消费者溯源 H5 的统一后端接口")
                .version("1.0.0"));
    }
}
