package com.example.bookservice.web;

import com.example.bookservice.domain.Book;
import com.example.bookservice.service.BookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * Controleur REST pour la gestion du catalogue de livres
 * @author Zineb - TP27 Tests de Charge et Observabilite
 */
@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookController {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(BookController.class);
    
    private final BookService serviceOuvrages;

    public BookController(BookService service) { 
        this.serviceOuvrages = service; 
        LOGGER.info("=== BookController pret ===");
    }

    /** Liste tous les ouvrages du catalogue */
    @GetMapping
    public List<Book> listerTousLesOuvrages() { 
        LOGGER.info("GET /api/books - Liste tous les ouvrages");
        return serviceOuvrages.recupererTousLesLivres(); 
    }

    /** Recupere un ouvrage par son ID */
    @GetMapping("/{id}")
    public Book recupererOuvrageParId(@PathVariable long id) {
        LOGGER.info("GET /api/books/{} - Recuperation ouvrage", id);
        return serviceOuvrages.rechercherParId(id);
    }

    /** Cree un nouvel ouvrage dans le catalogue */
    @PostMapping
    public Book creerOuvrage(@RequestBody Book book) {
        LOGGER.info("POST /api/books - Creation: {}", book.getTitle());
        return serviceOuvrages.enregistrer(book);
    }

    /** Met a jour un ouvrage existant */
    @PutMapping("/{id}")
    public Book mettreAJourOuvrage(@PathVariable long id, @RequestBody Book book) {
        LOGGER.info("PUT /api/books/{} - Mise a jour", id);
        book.setId(id);
        return serviceOuvrages.enregistrer(book);
    }

    /** Supprime un ouvrage du catalogue */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerOuvrage(@PathVariable long id) {
        LOGGER.info("DELETE /api/books/{} - Suppression", id);
        serviceOuvrages.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    /** Endpoint d'initialisation des donnees de test */
    @PostMapping("/initialiser")
    public ResponseEntity<String> initialiserDonnees() { 
        LOGGER.info("POST /api/books/initialiser - Init DB");
        serviceOuvrages.initialiserBaseDeDonnees(); 
        return ResponseEntity.ok("Base de donnees initialisee avec succes");
    }

    /** 
     * Endpoint d'emprunt avec gestion resiliente
     * Utilise le verrouillage pessimiste et Resilience4j
     */
    @PostMapping("/{id}/emprunter")
    public BookService.ResultatEmprunt traiterEmprunt(@PathVariable long id) {
        LOGGER.info("POST /api/books/{}/emprunter - Traitement emprunt", id);
        return serviceOuvrages.emprunterOuvrage(id);
    }

    /** Gestionnaire d'exception pour stock epuise */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> gererErreurStock(IllegalStateException ex) {
        LOGGER.error("Erreur stock: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of(
                    "erreur", ex.getMessage(),
                    "code", "STOCK_EPUISE"
                ));
    }
    
    /** Gestionnaire d'exception pour ouvrage non trouve */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> gererOuvrageNonTrouve(IllegalArgumentException ex) {
        LOGGER.error("Ouvrage non trouve: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                    "erreur", ex.getMessage(),
                    "code", "NON_TROUVE"
                ));
    }
}
