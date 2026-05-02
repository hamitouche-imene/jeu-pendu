package com.pendu.controller;

import com.pendu.model.Joueur;
import com.pendu.model.Partie;
import com.pendu.service.PenduService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/jeu")
public class GameController {

    @Autowired
    private PenduService penduService;

    @GetMapping("/niveau")
    public String choisirNiveau(HttpSession session, Model model) {
        Joueur joueur = (Joueur) session.getAttribute("joueur");
        if (joueur == null) return "redirect:/";
        model.addAttribute("joueur", joueur);
        return "game/niveau";
    }

    @PostMapping("/nouvelle")
    public String nouvellePartie(@RequestParam("niveau") int niveau, HttpSession session) {
        Joueur joueur = (Joueur) session.getAttribute("joueur");
        if (joueur == null) return "redirect:/";
        Partie partie = penduService.nouvellePartie(joueur, niveau);
        return "redirect:/jeu/jouer/" + partie.getId();
    }

    @GetMapping("/jouer/{id}")
    public String jouer(@PathVariable("id") Long id, HttpSession session, Model model) {
        Joueur joueur = (Joueur) session.getAttribute("joueur");
        if (joueur == null) return "redirect:/";
        chargerModele(model, penduService.getPartie(id), joueur);
        return "game/jouer";
    }

    @PostMapping("/lettre/{id}")
    public String soumettreLettre(@PathVariable("id") Long id,
                                  @RequestParam("lettre") String lettre,
                                  HttpSession session) {
        if (session.getAttribute("joueur") == null) return "redirect:/";
        if (lettre != null && !lettre.trim().isEmpty())
            penduService.jouerLettre(id, lettre.trim().charAt(0));
        return "redirect:/jeu/jouer/" + id;
    }

    @PostMapping("/sauvegarder/{id}")
    public String sauvegarder(@PathVariable("id") Long id, HttpSession session) {
        if (session.getAttribute("joueur") == null) return "redirect:/";
        penduService.sauvegarderPartie(id);
        return "redirect:/menu";
    }

    @GetMapping("/reprendre")
    public String reprendre(HttpSession session) {
        Joueur joueur = (Joueur) session.getAttribute("joueur");
        if (joueur == null) return "redirect:/";
        Optional<Partie> partie = penduService.reprendrePartie(joueur);
        return partie.map(p -> "redirect:/jeu/jouer/" + p.getId())
                     .orElse("redirect:/menu?noSave=true");
    }

    private void chargerModele(Model model, Partie partie, Joueur joueur) {
        model.addAttribute("partie", partie);
        model.addAttribute("joueur", joueur);
        model.addAttribute("lettresEssayees", penduService.getLettresEssayees(partie));
        model.addAttribute("lettresRatees", penduService.getLettresRatees(partie));
        model.addAttribute("nomNiveau", penduService.getNomNiveau(partie.getNiveau()));
        model.addAttribute("masque", partie.getLettresTrouvees().toCharArray());
        model.addAttribute("maxErreurs", PenduService.MAX_ERREURS);
        model.addAttribute("partieTerminee", !"EN_COURS".equals(partie.getStatut()));
    }
}
