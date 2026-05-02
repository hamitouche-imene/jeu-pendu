package com.pendu.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "partie")
public class Partie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "joueur_id")
    private Joueur joueur;

    private String mot;
    private String lettresTrouvees;
    private String lettresEssayees;
    private int erreurs;
    private int niveau;
    private int score;
    private String statut;
    private LocalDateTime dateSauvegarde;

    public Partie() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Joueur getJoueur() { return joueur; }
    public void setJoueur(Joueur joueur) { this.joueur = joueur; }
    public String getMot() { return mot; }
    public void setMot(String mot) { this.mot = mot; }
    public String getLettresTrouvees() { return lettresTrouvees; }
    public void setLettresTrouvees(String lettresTrouvees) { this.lettresTrouvees = lettresTrouvees; }
    public String getLettresEssayees() { return lettresEssayees; }
    public void setLettresEssayees(String lettresEssayees) { this.lettresEssayees = lettresEssayees; }
    public int getErreurs() { return erreurs; }
    public void setErreurs(int erreurs) { this.erreurs = erreurs; }
    public int getNiveau() { return niveau; }
    public void setNiveau(int niveau) { this.niveau = niveau; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public LocalDateTime getDateSauvegarde() { return dateSauvegarde; }
    public void setDateSauvegarde(LocalDateTime dateSauvegarde) { this.dateSauvegarde = dateSauvegarde; }
}
