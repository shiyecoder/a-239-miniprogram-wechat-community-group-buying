package com.community;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 保定市莲池区社区团购系统启动类
 */
@SpringBootApplication
@EnableScheduling
@MapperScan("com.community.mapper")
public class CommunityGroupBuyApplication {
    public static void main(String[] args) {
        SpringApplication.run(CommunityGroupBuyApplication.class, args);
        System.out.println("==========================================");
        System.out.println("  保定市莲池区社区团购系统启动成功！端口：8081");
        System.out.println("==========================================");
    }
}
