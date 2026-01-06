package com.example.pricingservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Service de tarification pour la gestion des prix des ouvrages
 * @author Zineb - TP27 Tests de Charge et Observabilite
 * @version 2.0
 */
@SpringBootApplication
public class PricingServiceApplication {

    private static final Logger LOGGER = LoggerFactory.getLogger(PricingServiceApplication.class);

    public static void main(String[] args) {
        LOGGER.info("=======================================================");
        LOGGER.info("   DEMARRAGE SERVICE TARIFICATION - TP27 ZINEB");
        LOGGER.info("=======================================================");
        SpringApplication.run(PricingServiceApplication.class, args);
        LOGGER.info(">>> Service de tarification operationnel <<<");
    }
}
