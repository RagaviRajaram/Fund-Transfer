package com.makerchecker.fundtransfer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = {
        "com.makerchecker.fundtransfer.entity",
        "com.yourcompany.rbac.entity"
})
@EnableJpaRepositories(basePackages = {
        "com.makerchecker.fundtransfer.repository",
        "com.yourcompany.rbac.repository"
})
public class FundTransferApplication {

    public static void main(String[] args) {
        SpringApplication.run(FundTransferApplication.class, args);
    }
}
