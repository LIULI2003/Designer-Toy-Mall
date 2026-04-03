package com.toymall;

import com.toymall.service.AdminUserService;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.toymall.mapper")
public class ToyMallApplication implements CommandLineRunner {
    
    public static void main(String[] args) {
        SpringApplication.run(ToyMallApplication.class, args);
    }
    
    private final AdminUserService adminUserService;
    
    public ToyMallApplication(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }
    
    @Override
    public void run(String... args) {
        adminUserService.initAdmin();
    }
}
