package com.demo.bank;

import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BankApplication {
    public static void main(String[] args) {
        SpringApplication.run(BankApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(AccountRepository accounts) {
        return args -> {
            if (accounts.count() > 0) return;
            accounts.save(new Account("Asha (Savings)", new BigDecimal("50000.00")));
            accounts.save(new Account("Ravi (Savings)", new BigDecimal("20000.00")));
            accounts.save(new Account("Meena (Current)", new BigDecimal("75000.00")));
        };
    }
}
