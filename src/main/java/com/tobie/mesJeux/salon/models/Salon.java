package com.tobie.mesJeux.salon.models;

import java.util.ArrayList;
import java.util.List;

import com.tobie.mesJeux.chakra.models.Chakra;
import com.tobie.mesJeux.santiago.models.Santiago;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class Salon {
    
    private String id;
    private List<String> listeJoueur;
    private List<String> connect;
    private List<String> connected;
    private List<String> seReco;
    private Jeu jeu;
    private String chefUsername;
    private boolean canJoin;
    private boolean start;
    private int indexJeu;
    final int nombreDeJeu = 2; 

    public void addListeJoueur(String joueur) {
        if (listeJoueur.isEmpty()){
            chefUsername = joueur;
        }
        System.out.println("je passe la c'est ok");
        System.out.println(seReco);
        if (!seReco.contains(joueur)){
            System.out.println("je passe la c'est ok");
            listeJoueur.add(joueur);
        }else{
            connected.remove(joueur);
            seReco.remove(joueur);
        }
        System.out.println("je passe la c'est ok aussi");
        connect.add(joueur);
    }

    public boolean removeJoueur(String username) {
        if (!seReco.contains(username)){
            if (listeJoueur.remove(username)){
                if (chefUsername.equals(username)){
                    if (!listeJoueur.isEmpty()){
                        chefUsername = listeJoueur.get(0);
                    }
                }
                jeu.removeListJoueurJoue(username);
                if (connected.contains(username)){
                    connected.remove(username);
                }else{
                    connect.remove(username);
                }
                return true;
            }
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
        connected = new ArrayList<>(listeJoueur);
        connect = new ArrayList<>();
    }

    public void addSeReco(String name) {
        seReco.add(name);
    }

    public void changeJeu(int indexAjout){
        indexJeu += indexAjout;
        if (indexJeu == -1){
            indexJeu = nombreDeJeu - 1;
        }else if (indexJeu == nombreDeJeu){
            indexJeu = 0;
        }
        if (indexJeu == 0){
            // CHAKRA
            if (jeu.getNombreJoueur() <= 4){
                jeu = new Chakra(jeu.getNombreJoueur(), jeu.getListJoueurJoue());
            }else{
                jeu = new Chakra();
            }
        }else if (indexJeu == 1){
            // SANTIAGO
            if ((jeu.getNombreJoueur() <= 5) && (jeu.getNombreJoueur() >= 3)){
                jeu = new Santiago(jeu.getNombreJoueur(), jeu.getListJoueurJoue());
            }else{
                jeu = new Santiago();
            }
        }
    }

}
