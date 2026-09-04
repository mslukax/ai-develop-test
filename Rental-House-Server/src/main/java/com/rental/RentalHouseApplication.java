package com.rental;

import cn.hutool.crypto.digest.BCrypt;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.rental.module.**.mapper")
@EnableScheduling
public class RentalHouseApplication {
    public static void main(String[] args) {
        SpringApplication.run(RentalHouseApplication.class, args);
    }
}
