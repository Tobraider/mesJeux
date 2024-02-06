package com.tobie.mesJeux.salon.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Jeu {

    protected String name;
    protected String image;
    protected int nombreJoueur;
    protected int nombreJoueurMin;
    protected int nombreJoueurMax;
    protected String tempsMoyen;
    protected List<String> listJoueurJoue;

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

    public boolean start(){
        return false;
    }

    public void joueurConnect(String username){
        
    }

}
