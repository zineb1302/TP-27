package com.example.bookservice.domain;

import jakarta.persistence.*;

/**
 * Entite representant un ouvrage litteraire dans le systeme
 * @author Zineb - TP27 Tests de Charge et Observabilite
 * @version 2.0
 */
@Entity
@Table(name = "livres_catalogue")
public class Book {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "livre_id")
    private Long id;
    
    @Column(name = "titre_ouvrage", nullable = false, length = 200)
    private String title;
    
    @Column(name = "nom_auteur", nullable = false, length = 150)
    private String author;
    
    @Column(name = "quantite_disponible")
    private int stock;

    /** Constructeur par defaut requis par JPA */
    public Book() {}
    
    /** Constructeur avec parametres pour creation rapide */
    public Book(String title, String author, int stock) {
        this.title = title; 
        this.author = author; 
        this.stock = stock;
    }
    
    // ===== ACCESSEURS ET MUTATEURS =====
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    /**
     * Decremente le stock lors d'un emprunt
     * @throws IllegalStateException si aucun exemplaire disponible
     */
    public void decrementerStock() {
        if (stock <= 0) {
            throw new IllegalStateException("Rupture de stock - Aucun exemplaire disponible pour cet ouvrage");
        }
        stock--;
    }
    
    /** Verifie si l'ouvrage est disponible */
    public boolean estDisponible() {
        return stock > 0;
    }
    
    @Override
    public String toString() {
        return String.format("Livre[id=%d, titre='%s', auteur='%s', stock=%d]", 
            id, title, author, stock);
    }
}
