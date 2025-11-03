package com.springboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients

public class ProjectMembersMicroservice {
    public static void main(String[] args) {
        SpringApplication.run(ProjectMembersMicroservice.class, args);
    }
}