package com.example.bookservice.service;

import com.example.bookservice.domain.Book;
import com.example.bookservice.repo.BookRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Service metier pour la gestion des ouvrages
 * @author Zineb - TP27 Tests de Charge et Observabilite
 */
@Service
public class BookService {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(BookService.class);
    
    private final BookRepository repositoryOuvrages;
    private final PricingClient clientTarification;

    public BookService(BookRepository repo, PricingClient pricing) {
        this.repositoryOuvrages = repo;
        this.clientTarification = pricing;
        LOGGER.info("=== BookService initialise avec succes ===");
    }

    /**
     * Initialisation de la base de donnees avec des livres de test
     */
    @Transactional
    public void initialiserBaseDeDonnees() {
        if(repositoryOuvrages.count() == 0) {
            LOGGER.info("Initialisation des donnees de test...");
            repositoryOuvrages.save(new Book("Les Miserables", "Victor Hugo", 15));
            repositoryOuvrages.save(new Book("Le Petit Prince", "Saint-Exupery", 8));
            repositoryOuvrages.save(new Book("Germinal", "Emile Zola", 5));
            LOGGER.info("Base de donnees initialisee avec 3 ouvrages");
        }
    }

    /** Recupere tous les ouvrages du catalogue */
    public List<Book> recupererTousLesLivres() { 
        LOGGER.debug("Recuperation de tous les livres");
        return repositoryOuvrages.findAll(); 
    }

    /** Recherche un ouvrage par son identifiant */
    public Book rechercherParId(long id) {
        LOGGER.debug("Recherche du livre avec id: {}", id);
        return repositoryOuvrages.findById(id)
                .orElseThrow(() -> {
                    LOGGER.warn("Livre non trouve: {}", id);
                    return new IllegalArgumentException("Ouvrage introuvable avec identifiant: " + id);
                });
    }

    /** Enregistre un nouvel ouvrage ou met a jour un existant */
    @Transactional
    public Book enregistrer(Book book) {
        LOGGER.info("Enregistrement ouvrage: {}", book.getTitle());
        return repositoryOuvrages.save(book);
    }

    /** Supprime un ouvrage du catalogue */
    @Transactional
    public void supprimer(long id) {
        LOGGER.info("Suppression ouvrage id: {}", id);
        repositoryOuvrages.deleteById(id);
    }

    /**
     * Traite un emprunt de livre avec verrouillage pessimiste
     * Utilise Resilience4j pour la recuperation des tarifs
     */
    @Transactional
    public ResultatEmprunt emprunterOuvrage(long id) {
        LOGGER.info(">>> Debut emprunt pour livre id: {}", id);
        
        // Verrouillage pessimiste au niveau DB
        Book livre = repositoryOuvrages.findByIdForUpdate(id)
                .orElseThrow(() -> new IllegalArgumentException("Ouvrage non trouve pour emprunt"));
        
        livre.decrementerStock();
        LOGGER.info("Stock decremente pour: {} - Reste: {}", livre.getTitle(), livre.getStock());
        
        // Appel service tarification avec Resilience4j
        double tarif = clientTarification.recupererTarif(id);
        
        LOGGER.info("<<< Emprunt termine - Prix: {} EUR", tarif);
        return new ResultatEmprunt(livre.getTitle(), livre.getStock(), tarif);
    }

    /** Record pour encapsuler le resultat d'un emprunt */
    public record ResultatEmprunt(String titreOuvrage, int stockRestant, double tarif) {}
}
