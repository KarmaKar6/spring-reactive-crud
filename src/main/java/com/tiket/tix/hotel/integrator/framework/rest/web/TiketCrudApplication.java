package main.java.com.tiket.tix.hotel.integrator.framework.rest.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class TiketCrudApplication {
    public static void main(String[] args) {
        SpringApplication.run(TiketCrudApplication.class, args);
    }
}
