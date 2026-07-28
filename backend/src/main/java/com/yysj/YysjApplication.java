package com.yysj;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@MapperScan("com.yysj.modules.**.dao")
@EnableAsync
public class YysjApplication {

    public static void main(String[] args) {
        SpringApplication.run(YysjApplication.class, args);
    }
}
