package com.lalit.fintechlending;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Fintech Digital Lending API Service.
 * <p>
 * Boots the embedded server and initializes the Spring context, wiring
 * together the loan origination, credit decisioning, and disbursement
 * modules.
 */
@SpringBootApplication
public class FintechLendingApplication {

    public static void main(String[] args) {
        SpringApplication.run(FintechLendingApplication.class, args);
    }
}
