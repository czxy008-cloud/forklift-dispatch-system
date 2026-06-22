package com.warehouse.forklift;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.warehouse.forklift.mapper")
@EnableScheduling
public class ForkliftDispatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(ForkliftDispatchApplication.class, args);
    }
}
