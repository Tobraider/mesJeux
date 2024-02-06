package com.tobie.mesJeux.chakra.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class JoueurSend {

    private final String username;
    private final int pions_actions;
    private final boolean[] pionsVu;
    private final boolean amoi;
    private final PlateauJoueur plateauJoueur;
    private final boolean connect;

    public JoueurSend(Joueur joueur){
        username = joueur.getUsername();
        pions_actions = joueur.getPions_actions();
        pionsVu = new boolean[7];
        int[] intPionsVu = joueur.getPionsVu();
        for (int i = 0; i < 7; i++) {
            if (intPionsVu[i] > 0){
                pionsVu[i] = true;
            }
        }
        amoi = joueur.isAmoi();
        plateauJoueur = joueur.getPlateauJoueur();
        connect = joueur.isConnect();
    }

}
