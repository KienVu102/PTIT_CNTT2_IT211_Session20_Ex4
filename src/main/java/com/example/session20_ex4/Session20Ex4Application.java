package com.example.session20_ex4;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class Session20Ex4Application {

    public static void main(String[] args) {
        SpringApplication.run(Session20Ex4Application.class, args);
    }

}
