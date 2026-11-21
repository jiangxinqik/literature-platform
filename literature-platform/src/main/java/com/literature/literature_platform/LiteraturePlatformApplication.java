package com.literature.literature_platform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@MapperScan("com.literature.literature_platform.mapper")
@ComponentScan(basePackages = "com.literature.literature_platform")  // ⭐ 加上这行
public class LiteraturePlatformApplication {
	public static void main(String[] args) {
		SpringApplication.run(LiteraturePlatformApplication.class, args);
	}
}