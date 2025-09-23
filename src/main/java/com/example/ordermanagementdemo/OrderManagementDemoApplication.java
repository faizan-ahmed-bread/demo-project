package com.example.ordermanagementdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OrderManagementDemoApplication {

    public static void main(String[] args) {
        System.out.println("java main class");
        System.out.println("Another java main class");
        SpringApplication.run(OrderManagementDemoApplication.class, args);
    }

}
