package com.tobie.mesJeux.salon.models;

import java.util.List;

import com.tobie.mesJeux.chakra.models.Chakra;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class Salon {
    
    private String id;
    private List<String> listeJoueur;
    private Jeu jeu;
    private String chefUsername;
    private boolean canJoin;
    private boolean start;

    public void addListeJoueur(String joueur) {
        if (listeJoueur.isEmpty()){
            chefUsername = joueur;
        }
        listeJoueur.add(joueur);
    }

    public boolean removeJoueur(String username) {
        if (listeJoueur.remove(username)){
            jeu.removeListJoueurJoue(username);
            return true;
        }
        return false;
    }

    public void changeListJoueurJoue(int position, String joueur){
        jeu.changeListJoueurJoue(position, joueur);
    }

    public void changeNombreJoueurs(int nombreJoueur) {
        jeu.setNombreJoueur(nombreJoueur);
    }

    public void startGame() {
        if (!jeu.getListJoueurJoue().contains(null)){
            if (jeu.start()) {
                start = true;
                canJoin = false;
                System.out.println("je passe la aussi c'est bon");
            }
        }
    }

    public void joueurConnect(String username){
        jeu.joueurConnect(username);
    }

    public void init(){
        jeu = new Chakra();
        canJoin = true;
        start = false;
    }

}
