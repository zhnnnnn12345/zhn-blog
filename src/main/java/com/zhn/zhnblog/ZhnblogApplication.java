package com.zhn.zhnblog;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;


@SpringBootApplication
@EnableAspectJAutoProxy
@MapperScan("com.zhn.zhnblog.mapper")
public class ZhnblogApplication {

	public static void main(String[] args) {
		SpringApplication.run(ZhnblogApplication.class, args);
	}

}
