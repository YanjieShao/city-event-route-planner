package com.cityroute;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CityRouteApplication {

    public static void main(String[] args) {
        SpringApplication.run(CityRouteApplication.class, args);
    }
}
