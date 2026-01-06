package com.example.bookservice.repo;

import com.example.bookservice.domain.Book;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository JPA pour l'acces aux donnees des ouvrages
 * Implemente le verrouillage pessimiste pour gerer la concurrence
 * @author Zineb - TP27 Tests de Charge et Observabilite
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * Recherche un ouvrage avec verrouillage exclusif (PESSIMISTIC_WRITE)
     * Utilise pour les operations d'emprunt concurrentes
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Book o WHERE o.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Long id);

    /** Recherche par nom d'auteur (partiel, insensible a la casse) */
    List<Book> findByAuthorContainingIgnoreCase(String auteur);

    /** Recherche par titre exact (insensible a la casse) */
    Optional<Book> findByTitleIgnoreCase(String titre);
    
    /** Compte les ouvrages disponibles (stock > 0) */
    @Query("SELECT COUNT(o) FROM Book o WHERE o.stock > 0")
    long compterOuvragesDisponibles();
}
