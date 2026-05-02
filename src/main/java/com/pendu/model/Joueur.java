package com.pendu.model;

import jakarta.persistence.*;

@Entity
@Table(name = "joueur")
public class Joueur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    private int scoreTotal = 0;
    private int partiesGagnees = 0;
    private int partiesJouees = 0;

    public Joueur() {}
    public Joueur(String nom) { this.nom = nom; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public int getScoreTotal() { return scoreTotal; }
    public void setScoreTotal(int scoreTotal) { this.scoreTotal = scoreTotal; }
    public int getPartiesGagnees() { return partiesGagnees; }
    public void setPartiesGagnees(int partiesGagnees) { this.partiesGagnees = partiesGagnees; }
    public int getPartiesJouees() { return partiesJouees; }
    public void setPartiesJouees(int partiesJouees) { this.partiesJouees = partiesJouees; }
}
