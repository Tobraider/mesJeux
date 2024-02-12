package com.tobie.mesJeux.chakra.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class Joueur implements java.io.Serializable {

    private final String username;
    private int pions_actions;
    private final int[] pionsVu;
    private boolean amoi;
    private final PlateauJoueur plateauJoueur;
    private boolean connect;
    private ActionPossible actionPossible;
    private boolean attenteValide;
    private int actionsFaitesTour;
    private boolean alui;
    private int actionChoisi;
    private List<List<Integer>> pionJouerDepart;
    private List<List<Integer>> pionJouerArriver;
    private boolean medite;

    public void bougePion(int champDepart, int placeDepart, int champArriver, int placeArriver){
        if (champArriver == 8){
            if (plateauJoueur.getChamps()[champDepart][placeDepart] == 7){
                plateauJoueur.setChampNoir(plateauJoueur.getChampNoir() + 1);
                plateauJoueur.getChamps()[champDepart][placeDepart] = null;
            }
        }else{
            if (champDepart > 0){
                if (plateauJoueur.getChampsLock()[champDepart - 1]){
                    plateauJoueur.getChampsLock()[champDepart - 1] = false;
                }
            }
            plateauJoueur.getChamps()[champArriver][placeArriver] = plateauJoueur.getChamps()[champDepart][placeDepart];
            plateauJoueur.getChamps()[champDepart][placeDepart] = null;
            if (plateauJoueur.getChamps()[champArriver][placeArriver] == champArriver - 1){
                boolean lock = true;
                for (int i = 0; i < 3; i++){
                    if (plateauJoueur.getChamps()[champArriver][i] != null){
                        if (plateauJoueur.getChamps()[champArriver][i] != champArriver - 1){
                            lock = false;
                        }
                    }
                    else{
                        lock = false;
                    }
                }
                plateauJoueur.getChampsLock()[champArriver - 1] = lock;
                if (lock){
                    if (plateauJoueur.getPionsChamps()[champArriver - 1]){
                        plateauJoueur.getPionsChamps()[champArriver - 1] = false;
                        pions_actions += 1;
                    }
                }
            }
        }
    }

    public boolean canAction(int action) {
        if (action == 0){
            return actionPossible.getTripleDescente().isPossible();
        }else if (action == 1){
            return actionPossible.getTripleUneDescente().isPossible();
        }else if (action == 2){
            return actionPossible.getDoubleEtUneDescente().isPossible();
        }else if (action == 3){
            return actionPossible.getDoubleMonte().isPossible();
        }else if (action == 4){
            return actionPossible.getDeuxUneMonte().isPossible();
        }else if (action == 5){
            return actionPossible.getMonteDescend().isPossible();
        }else if (action == 6){
            return actionPossible.getMonteOuDescend().isPossible();
        }else if (action == 7){
            return actionPossible.getSwitchChakra().isPossible();
        }else{
            return false;
        }
    }

    public void setPionsVu(List<Integer> pionVuCentrale){
        for (int i = 0; i < 7; i++){
            pionsVu[i] = pionVuCentrale.get(i);
        }
    }

    public int getNombreChampBasComplet() {
        boolean fini = false;
        int resultat = 0;
        for (int i = 6; i > -1 && !fini; i--){
            if (plateauJoueur.getChampsLock()[i]){
                resultat += 1;
            }else{
                fini = true;
            }
        }
        return resultat;
    }

}
