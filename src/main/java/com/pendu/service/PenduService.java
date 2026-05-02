package com.pendu.service;

import com.pendu.model.Joueur;
import com.pendu.model.Partie;
import com.pendu.repository.JoueurRepository;
import com.pendu.repository.PartieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class PenduService {

    public static final int MAX_ERREURS = 6;

    private static final Map<Integer, List<String>> MOTS = new HashMap<>();
    static {
        MOTS.put(1, Arrays.asList("CHAT", "CHIEN", "MAISON", "ARBRE", "LIVRE",
                "TABLE", "SOLEIL", "LUNE", "FLEUR", "POMME"));
        MOTS.put(2, Arrays.asList("ORDINATEUR", "TELEPHONE", "VOITURE", "JARDIN",
                "MONTAGNE", "CHOCOLAT", "MUSIQUE", "HISTOIRE", "JOURNAUX", "PRINTEMPS"));
        MOTS.put(3, Arrays.asList("ARCHITECTURE", "PHILOSOPHIE", "MATHEMATIQUES",
                "BIBLIOTHEQUE", "EXTRAORDINAIRE", "COMMUNICATION", "DEVELOPPEMENT",
                "INTELLIGENCE", "GOUVERNEMENT", "INFORMATIQUE"));
    }

    @Autowired private JoueurRepository joueurRepository;
    @Autowired private PartieRepository partieRepository;

    public Joueur getOuCreerJoueur(String nom) {
        return joueurRepository.findByNom(nom.toUpperCase())
                .orElseGet(() -> joueurRepository.save(new Joueur(nom.toUpperCase())));
    }

    public List<Joueur> getClassement() {
        return joueurRepository.findAllByOrderByScoreTotalDesc();
    }

    public Partie nouvellePartie(Joueur joueur, int niveau) {
        List<String> mots = MOTS.get(niveau);
        String mot = mots.get(new Random().nextInt(mots.size()));

        Partie p = new Partie();
        p.setJoueur(joueur);
        p.setMot(mot);
        p.setLettresTrouvees(initialiserMasque(mot));
        p.setLettresEssayees("");
        p.setErreurs(0);
        p.setNiveau(niveau);
        p.setScore(0);
        p.setStatut("EN_COURS");
        p.setDateSauvegarde(LocalDateTime.now());
        return partieRepository.save(p);
    }

    private String initialiserMasque(String mot) {
        StringBuilder sb = new StringBuilder();
        for (char c : mot.toCharArray()) sb.append('_');
        return sb.toString();
    }

    public Partie jouerLettre(Long partieId, char lettre) {
        Partie partie = partieRepository.findById(partieId)
                .orElseThrow(() -> new RuntimeException("Partie introuvable"));
        if (!"EN_COURS".equals(partie.getStatut())) return partie;

        lettre = Character.toUpperCase(lettre);
        String essayees = partie.getLettresEssayees();
        if (essayees.contains(String.valueOf(lettre))) return partie;

        essayees = essayees.isEmpty() ? String.valueOf(lettre) : essayees + "," + lettre;
        partie.setLettresEssayees(essayees);

        String mot = partie.getMot();
        String masque = partie.getLettresTrouvees();

        if (mot.indexOf(lettre) >= 0) {
            char[] arr = masque.toCharArray();
            for (int i = 0; i < mot.length(); i++)
                if (mot.charAt(i) == lettre) arr[i] = lettre;
            masque = new String(arr);
            partie.setLettresTrouvees(masque);
        } else {
            partie.setErreurs(partie.getErreurs() + 1);
        }

        if (!masque.contains("_")) terminerPartie(partie, true);
        else if (partie.getErreurs() >= MAX_ERREURS) terminerPartie(partie, false);

        partie.setDateSauvegarde(LocalDateTime.now());
        return partieRepository.save(partie);
    }

    private void terminerPartie(Partie partie, boolean gagnee) {
        partie.setStatut(gagnee ? "GAGNEE" : "PERDUE");
        Joueur joueur = partie.getJoueur();
        joueur.setPartiesJouees(joueur.getPartiesJouees() + 1);
        if (gagnee) {
            int score = (partie.getNiveau() * 100) + ((MAX_ERREURS - partie.getErreurs()) * 20);
            partie.setScore(score);
            joueur.setScoreTotal(joueur.getScoreTotal() + score);
            joueur.setPartiesGagnees(joueur.getPartiesGagnees() + 1);
        }
        joueurRepository.save(joueur);
    }

    public Partie sauvegarderPartie(Long id) {
        Partie p = partieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Partie introuvable"));
        p.setDateSauvegarde(LocalDateTime.now());
        return partieRepository.save(p);
    }

    public Optional<Partie> reprendrePartie(Joueur joueur) {
        return partieRepository
                .findTopByJoueurAndStatutOrderByDateSauvegardeDesc(joueur, "EN_COURS");
    }

    public Partie getPartie(Long id) {
        return partieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Partie introuvable"));
    }

    public List<Character> getLettresEssayees(Partie partie) {
        List<Character> list = new ArrayList<>();
        if (partie.getLettresEssayees() != null && !partie.getLettresEssayees().isEmpty())
            for (String s : partie.getLettresEssayees().split(","))
                if (!s.isEmpty()) list.add(s.charAt(0));
        return list;
    }

    public List<Character> getLettresRatees(Partie partie) {
        List<Character> ratees = new ArrayList<>();
        for (char c : getLettresEssayees(partie))
            if (!partie.getMot().contains(String.valueOf(c))) ratees.add(c);
        return ratees;
    }

    public String getNomNiveau(int niveau) {
        return switch (niveau) { case 1 -> "Facile"; case 2 -> "Moyen"; case 3 -> "Difficile"; default -> "?"; };
    }
}
