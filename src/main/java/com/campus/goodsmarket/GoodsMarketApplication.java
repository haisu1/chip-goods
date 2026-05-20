package com.campus.goodsmarket;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@SpringBootApplication
@MapperScan("com.campus.goodsmarket.mapper")
@EnableSwagger2
public class GoodsMarketApplication {

    public static void main(String[] args) {
        SpringApplication.run(GoodsMarketApplication.class, args);
    }
}
