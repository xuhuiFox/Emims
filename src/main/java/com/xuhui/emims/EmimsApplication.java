package com.xuhui.emims;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.xuhui.emims.modules.**.mapper")
public class EmimsApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmimsApplication.class, args);
    }

}
