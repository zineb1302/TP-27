package com.example.bookservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Client HTTP resilient pour le service de tarification
 * Implementation avec Retry + CircuitBreaker + Fallback (Resilience4j)
 * @author Zineb - TP27 Tests de Charge et Observabilite
 */
@Component
public class PricingClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(PricingClient.class);
    private static final double TARIF_DEFAUT = 29.99;

    private final RestTemplate templateHttp;
    private final String urlServiceTarification;

    public PricingClient(RestTemplate rest, @Value("${tarification.url-base}") String urlBase) {
        this.templateHttp = rest;
        this.urlServiceTarification = urlBase;
        LOGGER.info("=== PricingClient configure avec URL: {} ===", urlBase);
    }

    /**
     * Recupere le tarif depuis le service de tarification
     * Applique Retry et CircuitBreaker automatiquement
     */
    @Retry(name = "tarification")
    @CircuitBreaker(name = "tarification", fallbackMethod = "tarifParDefaut")
    public double recupererTarif(long livreId) {
        String urlComplete = urlServiceTarification + "/api/prices/" + livreId;
        LOGGER.debug(">>> Appel service tarification: {}", urlComplete);
        Double tarif = templateHttp.getForObject(urlComplete, Double.class);
        LOGGER.debug("<<< Tarif recu: {} EUR", tarif);
        return tarif != null ? tarif : TARIF_DEFAUT;
    }

    /**
     * Methode de repli retournant un tarif par defaut
     * Appelee automatiquement si le service est indisponible
     */
    public double tarifParDefaut(long livreId, Throwable ex) {
        LOGGER.warn("!!! FALLBACK actif pour livre {} - Tarif par defaut: {} EUR", livreId, TARIF_DEFAUT);
        LOGGER.warn("    Raison: {}", ex.getMessage());
        return TARIF_DEFAUT;
    }
}
