package com.example.bookservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application principale du service de gestion de livres
 * Demonstre les tests de charge et l'observabilite
 * @author Zineb - TP27 Test de charge & Observabilite
 */
@SpringBootApplication
public class BookServiceApplication {

    public static void main(String[] args) {
        System.out.println("=== Lancement du Service Livre ===");
        SpringApplication.run(BookServiceApplication.class, args);
        System.out.println("=== Service Livre demarre avec succes ===");
    }
}
