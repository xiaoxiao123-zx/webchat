package com.xuan.qqwebchat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class QQwebchatApplication {

    public static void main(String[] args) {
        SpringApplication.run(QQwebchatApplication.class, args);
    }

}
