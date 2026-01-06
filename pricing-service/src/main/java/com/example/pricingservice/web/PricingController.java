package com.example.pricingservice.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Controleur REST pour la gestion des tarifs
 * Simule un service instable pour tester la resilience
 * @author Zineb - TP27 Tests de Charge et Observabilite
 */
@RestController
@RequestMapping("/api/prices")
@CrossOrigin(origins = "*")
public class PricingController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PricingController.class);
    
    // Configuration du taux d'echec (25%)
    private static final int TAUX_ECHEC_POURCENT = 25;
    // Prix de base en euros
    private static final double PRIX_BASE = 45.0;

    /**
     * Recupere le tarif pour un ouvrage specifique
     * @param bookId identifiant du livre
     * @param fail force une panne si true
     * @return le tarif calcule
     */
    @GetMapping("/{bookId}")
    public double calculerTarif(@PathVariable long bookId, 
                                @RequestParam(name = "fail", defaultValue = "false") boolean fail) {
        
        LOGGER.info(">>> Requete tarif pour ouvrage id: {}", bookId);
        
        // Simulation panne forcee pour tests
        if (fail) {
            LOGGER.error("!!! Panne forcee activee !!!");
            throw new IllegalStateException("Service tarification indisponible (panne forcee)");
        }

        // Simulation instabilite aleatoire pour tester Resilience4j
        int aleatoire = ThreadLocalRandom.current().nextInt(100);
        if (aleatoire < TAUX_ECHEC_POURCENT) {
            LOGGER.warn("!!! Echec aleatoire - Service instable ({}%) !!!", TAUX_ECHEC_POURCENT);
            throw new IllegalStateException("Erreur temporaire - Service de tarification instable");
        }

        // Calcul du tarif dynamique base sur l'ID
        double tarif = PRIX_BASE + (bookId % 8) * 7.5;
        LOGGER.info("<<< Tarif calcule: {} EUR pour ouvrage {}", tarif, bookId);
        
        return tarif;
    }
    
    /** Endpoint de verification du service */
    @GetMapping("/status")
    public String verifierStatus() {
        LOGGER.info("Verification status service tarification");
        return "Service de tarification actif - TP27 Zineb";
    }
}
