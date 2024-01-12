package com.tobie.mesJeux.salon.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Jeu {

    private String name;
    private String image;
    private int nombreJoueur;
    private int nombreJoueurMin;
    private int nombreJoueurMax;
    private String tempsMoyen;
    private List<String> listJoueurJoue;

    public boolean removeListJoueurJoue(String username){
        int index = listJoueurJoue.indexOf(username);
        if (index != -1){
            listJoueurJoue.set(index, null);
            return true;
        }
        return false;
    }

    public void changeListJoueurJoue(int position, String joueur) {
        if (position < listJoueurJoue.size()){
            listJoueurJoue.set(position, joueur);
        }
    }

    public void setNombreJoueur(int nombre){
        if ((nombre >= nombreJoueurMin) & (nombre<=nombreJoueurMax)){
            if(nombre < nombreJoueur){
                for (int i = 0; i < nombreJoueur - nombre; i++){
                    listJoueurJoue.remove(listJoueurJoue.size()-1);
                }
            }else if (nombre > nombreJoueur){
                for (int i = 0; i < nombre - nombreJoueur; i++){
                    listJoueurJoue.add(null);
                }
            }
            nombreJoueur = nombre;
        }
    }

}
