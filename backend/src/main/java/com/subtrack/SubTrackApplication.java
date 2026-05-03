package com.subtrack;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@MapperScan("com.subtrack.**")
@ConfigurationPropertiesScan
@SpringBootApplication
public class SubTrackApplication {
    public static void main(String[] args) {
        SpringApplication.run(SubTrackApplication.class, args);
    }
}
