package com.shouzu;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.shouzu.mapper")
public class ShouzuApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShouzuApplication.class, args);
    }
}
