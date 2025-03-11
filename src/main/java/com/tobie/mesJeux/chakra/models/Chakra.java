package com.tobie.mesJeux.chakra.models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.tobie.mesJeux.salon.models.Jeu;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Builder
public class Chakra extends Jeu {

    private List<Integer> sac;
    private boolean piocheInSac; // a mettre a false s'il ne reste plus de jeton or noir dans le sac
    private PlateauCentrale plateauCentrale;
    private List<Joueur> listJoueurs;
    private Map<String, Integer> ou;
    private int[] nombreRestant;
    private boolean gameStart;
    private PlateauCentrale plateauCentraleSave;
    private Joueur joueurSave;
    private boolean lastTour;
    private Random random;

    public Chakra() {
        super("chakra", "/img/chakra/gameBox.png", 4, 1, 4, "30 minutes", new ArrayList<String>(){{add(null); add(null); add(null); add(null);}});
        sac = new ArrayList<Integer>();
        piocheInSac = true;
        plateauCentrale = new PlateauCentrale(null, null);
        listJoueurs = new ArrayList<Joueur>();
        random = new Random();
        ou = new HashMap<String, Integer>();
        nombreRestant = new int[7];
        lastTour = false;
        plateauCentraleSave = new PlateauCentrale(null, null);
        joueurSave = new Joueur(null, 0, null, false, null, false, null, false, 0, false, -1, null, null, false);
    }

    public Chakra(int nombreJoueur, List<String> listJoueurJoue) {
        super("chakra", "/img/chakra/gameBox.png", nombreJoueur, 1, 4, "30 minutes", listJoueurJoue);
        sac = new ArrayList<Integer>();
        piocheInSac = true;
        plateauCentrale = new PlateauCentrale(null, null);
        listJoueurs = new ArrayList<Joueur>();
        random = new Random();
        ou = new HashMap<String, Integer>();
        nombreRestant = new int[7];
        lastTour = false;
        plateauCentraleSave = new PlateauCentrale(null, null);
        joueurSave = new Joueur(null, 0, null, false, null, false, null, false, 0, false, -1, null, null, false);
    }

    public Chakra(List<Integer> sac, boolean piocheInSac ,PlateauCentrale plateauCentrale, List<Joueur> listJoueurs, Map<String, Integer> ou, int[] nombreRestant, boolean gameStart, PlateauCentrale plateauCentraleSave, Joueur joueurSave, boolean lastTour, Random random) {
        super("chakra", "/img/chakra/gameBox.png", 4, 1, 4, "30 minutes", new ArrayList<String>(){{add(null); add(null); add(null); add(null);}});
        this.sac = sac;
        this.piocheInSac = piocheInSac;
        this.plateauCentrale = plateauCentrale;
        this.listJoueurs = listJoueurs;
        this.ou = ou;
        this.nombreRestant = nombreRestant;
        this.gameStart = gameStart;
        this.plateauCentraleSave = plateauCentraleSave;
        this.joueurSave = joueurSave;
        this.lastTour = lastTour;
        this.random = random;
    }

    private void initSac(){
        for (int i = 0; i < 8; i++){
            for (int j = 0; j < nombreJoueur * 3; j++){
                sac.add(i);
            }
        }
        nombreRestant = new int[7];
        for (int i = 0; i < 7; i++){
            nombreRestant[i] = nombreJoueur * 3;
        }
    }

    private void initPlateauCentrale(){
        List<Integer> pointsTrier = new ArrayList<Integer>();
        List<Integer> points = new ArrayList<Integer>();
        for (int i = 1; i <= 4; i++){
            for (int j = 0; j < 2; j++){
                pointsTrier.add(i);
            }
        }
        for (int i = 0; i < 7; i++){
            points.add(pointsTrier.remove(random.nextInt(pointsTrier.size())));
        }
        plateauCentrale = new PlateauCentrale(points, new Integer[3][3]);
        addPionsPlateauCentrale(0);
        addPionsPlateauCentrale(1);
        addPionsPlateauCentrale(2);
    }

    private void initJoueur(){
        List<String> listJoueurName = new ArrayList<>(listJoueurJoue);
        List<Integer> listColor = new ArrayList<Integer>(){{add(0); add(1); add(2); add(3);}};
        for (int i = 0; i < nombreJoueur; i++){
            Joueur joueur = Joueur.builder()
            .username(listJoueurName.remove(random.nextInt(listJoueurName.size())))
            .pions_actions(5)
            .pionsVu(new int[7])
            .amoi(false)
            .plateauJoueur(
                PlateauJoueur.builder()
                .champs(new Integer[8][3])
                .champNoir(0)
                .champsLock(new boolean[7]) // peut sauter le champ
                .pionsChamps(new boolean[7]) // true si un pion noir est placer pour placer direct ses pions ici
                .actions(new boolean[8])
                .color(listColor.remove(random.nextInt(listColor.size())))
                .nbPeutPrendre(new int[]{3, 3, 3, 3, 3, 3, 3})
                .build()
            )
            .connect(false)
            .actionPossible(ActionPossible.builder()
                .deuxUneMonte(DeuxUneMonte.builder().possible(false).build())
                .doubleEtUneDescente(DoubleEtUneDescente.builder().possible(false).build())
                .doubleMonte(DoubleMonte.builder().possible(false).build())
                .monteDescend(MonteDescend.builder().possible(false).build())
                .monteOuDescend(MonteOuDescend.builder().possible(false).build())
                .switchChakra(SwitchChakra.builder().possible(false).build())
                .tripleDescente(TripleDescente.builder().possible(false).build())
                .tripleUneDescente(TripleUneDescente.builder().possible(false).build())
                .build())
            .attenteValide(false)
            .actionsFaitesTour(0)
            .alui(false)
            .actionChoisi(-1)
            .pionJouerDepart(new ArrayList<>())
            .pionJouerArriver(new ArrayList<>())
            .medite(false)
            .build();
            int pionVu = random.nextInt(7);
            joueur.getPionsVu()[pionVu] = plateauCentrale.getPoints().get(pionVu);
            listJoueurs.add(joueur);
            ou.put(joueur.getUsername(), i);
        }
    }

    private void addPionsPlateauCentrale(int ligne){
        for (int i = 0; i < 3; i++){
            if (plateauCentrale.getPions()[ligne][i] == null){
                if (sac.size() > 0){
                    int pionsRemove = sac.remove(random.nextInt(sac.size()));
                    plateauCentrale.setPions(ligne, i, pionsRemove);
                    if (pionsRemove < 7){
                        nombreRestant[pionsRemove] += -1;
                        if (nombreRestant[pionsRemove] == 0){
                            piocheInSac = false;
                            for (int j = 0; j < 7; j++){
                                if (nombreRestant[j] > 0){
                                    piocheInSac = true;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public void prendPionCentrale(int ligne, int pion){
        plateauCentrale.setPions(ligne, pion, null);
    }

    public void checkPlateauCentrale(){
        for (int i = 0; i < 3; i++){
            addPionsPlateauCentrale(i);
        }
    }

    @Override
    public boolean start() {
        initSac();
        initPlateauCentrale();
        initJoueur();
        lastTour = false;
        return true;
    }

    public List<JoueurSend> getListJoueurSend(){
        List<JoueurSend> listJoueurSend = new ArrayList<JoueurSend>();
        for (Joueur joueur : listJoueurs) {
            listJoueurSend.add(new JoueurSend(joueur));
        }
        return listJoueurSend;
    }

    @Override
    public void joueurConnect(String username) {
        if(ou.keySet().contains(username)){
            listJoueurs.get(ou.get(username)).setConnect(true);
        }
    }

    public boolean[] peutPrendreQuoi() {
        boolean[] result = new boolean[7];
        for (int i = 0; i < 7; i++){
            if (nombreRestant[i] > 0){
                result[i] = true;
            }else{
                result[i] = false;
            }
        }
        return result;
    }

    public void retireSac(int pion) {
        sac.remove(sac.indexOf(pion));
        nombreRestant[pion] += -1;
        if (nombreRestant[pion] == 0){
            piocheInSac = false;
            for (int j = 0; j < 7; j++){
                if (nombreRestant[j] > 0){
                    piocheInSac = true;
                }
            }
        }
    }

}