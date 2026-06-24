package com.minzu;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 少数民族文化资源智能检索系统 - 启动类
 */
@SpringBootApplication
@MapperScan({"com.minzu.auth.mapper", "com.minzu.resource.mapper"})
public class MinZuCultureApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(MinZuCultureApplication.class, args);
    }
}
