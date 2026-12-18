package com.rookie.portal;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@Slf4j
@MapperScan("com.rookie.**.mapper")
@EnableFeignClients(basePackages = {"com.rookie.**.feign"})
@SpringBootApplication
public class BitePortalServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(BitePortalServiceApplication.class, args);
        log.info("门户服务启动成功");
    }
}