package com.amms;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.amms.module.**.mapper")
public class AmmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AmmsApplication.class, args);
    }
}
