package com.eco.volunteer;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.eco.volunteer.mapper")
public class EcoVolunteerApplication {
    public static void main(String[] args) {
        SpringApplication.run(EcoVolunteerApplication.class, args);
    }
}
