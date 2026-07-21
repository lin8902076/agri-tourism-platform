package com.example.agritourism;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 农文旅基地信息服务平台 - 启动类
 */
@SpringBootApplication
public class AgriTourismApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgriTourismApplication.class, args);
        System.out.println("========================================");
        System.out.println("  农文旅基地信息服务平台 启动成功！");
        System.out.println("  访问地址: http://localhost:8080");
        System.out.println("========================================");
    }
}
