package com.liubohua0525.rag;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@MapperScan("com.liubohua0525.rag.**.mapper")
public class RagCoreApplication {
    public static void main(String[] args) {
        SpringApplication.run(RagCoreApplication.class, args);
    }
}
