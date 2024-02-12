package com.tobie.mesJeux.chakra.services;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.springframework.stereotype.Service;

import com.tobie.mesJeux.chakra.models.ActionPossible;
import com.tobie.mesJeux.chakra.models.BougePionRequest;
import com.tobie.mesJeux.chakra.models.Chakra;
import com.tobie.mesJeux.chakra.models.ChakraSend;
import com.tobie.mesJeux.chakra.models.ChakraSendAll;
import com.tobie.mesJeux.chakra.models.DeuxUneMonte;
import com.tobie.mesJeux.chakra.models.DoubleEtUneDescente;
import com.tobie.mesJeux.chakra.models.DoubleMonte;
import com.tobie.mesJeux.chakra.models.InfoPossible;
import com.tobie.mesJeux.chakra.models.Joueur;
import com.tobie.mesJeux.chakra.models.JoueurScore;
import com.tobie.mesJeux.chakra.models.MonteDescend;
import com.tobie.mesJeux.chakra.models.MonteOuDescend;
import com.tobie.mesJeux.chakra.models.PlacePionsRequest;
import com.tobie.mesJeux.chakra.models.PossibiliteBouge;
import com.tobie.mesJeux.chakra.models.SalonChakra;
import com.tobie.mesJeux.chakra.models.SelectPionSCRequest;
import com.tobie.mesJeux.chakra.models.SwitchChakra;
import com.tobie.mesJeux.chakra.models.TripleDescente;
import com.tobie.mesJeux.chakra.models.TripleUneDescente;
import com.tobie.mesJeux.chakra.models.VoirLuiRequest;
import com.tobie.mesJeux.chakra.models.FuturePossibilite;
import com.tobie.mesJeux.salon.models.Salon;
import com.tobie.mesJeux.services.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChakraService {

    private final Map<String, SalonChakra> listSalonChakra;
    private final UserService userService;
    private final boolean debug = false;

    public SalonChakra getSalon(String id) {
        System.out.println("liste salon");
        System.out.println(listSalonChakra);
        System.out.println("id");
        System.out.println(id);
        return listSalonChakra.get(id);
    }

    public void addSalon(Salon salon){
        listSalonChakra.put(salon.getId(), SalonChakra.builder().salon(salon).chakra((Chakra) salon.getJeu()).build());
    }

    private ChakraSend convert(SalonChakra salon, String username){
        Chakra chakra = salon.getChakra();
        return ChakraSend.builder()
        .id(salon.getSalon().getId())
        .chakraSendAll(ChakraSendAll.builder().pionsCentral(chakra.getPlateauCentrale().getPions()).listJoueurs(chakra.getListJoueurSend()).fini(false).build())
        .joueur(chakra.getListJoueurs().get(chakra.getOu().get(username)))
        .joueurs(new ArrayList<>())
        .build();
    }

    private ChakraSend convert(SalonChakra salon, String username, boolean fini){
        Chakra chakra = salon.getChakra();
        List<JoueurScore> resultat = new ArrayList<>(); 
        if (fini){
            Integer combien;
            boolean placer;
            int combienMax = 0;
            List<String> qui = new ArrayList<>();
            int combienLui = 0;
            Map<String, JoueurScore> resultatNonTrier = new HashMap<>();
            for (Joueur joueur : chakra.getListJoueurs()) {
                combien = 0;
                for (int i = 0; i < 7; i++){
                    if (joueur.getPlateauJoueur().getChampsLock()[i]){
                        combien += chakra.getPlateauCentrale().getPoints().get(i);
                    }
                }
                combien += joueur.getPlateauJoueur().getChampNoir();
                combienLui = joueur.getNombreChampBasComplet();
                if (combienMax == combienLui){
                    qui.add(joueur.getUsername());
                }else if (combienMax < combienLui){
                    qui = new ArrayList<>();
                    qui.add(joueur.getUsername());
                    combienMax = combienLui;
                }
                resultatNonTrier.put(joueur.getUsername(), JoueurScore.builder().username(joueur.getUsername()).score(combien).build());
            }
            for(String joueurUsername : qui){
                resultatNonTrier.get(joueurUsername).setScore(resultatNonTrier.get(joueurUsername).getScore() + 2);
            }
            for (Entry<String, JoueurScore> entry : resultatNonTrier.entrySet()){
                JoueurScore joueur = entry.getValue();
                placer = false;
                for (int i = 0; i < resultat.size() && !placer; i++){
                    if (resultat.get(i).getScore() < joueur.getScore()){
                        resultat.add(i, joueur);
                        placer = true;
                    }
                }
                if (!placer){
                    resultat.add(joueur);
                }
            }
        }
        System.out.println("j'arrive la au moins donc c'est ailleur en legende");
        return ChakraSend.builder()
        .id(salon.getSalon().getId())
        .chakraSendAll(ChakraSendAll.builder().pionsCentral(chakra.getPlateauCentrale().getPions()).listJoueurs(chakra.getListJoueurSend()).fini(fini).resultat(resultat).build())
        .joueur(chakra.getListJoueurs().get(chakra.getOu().get(username)))
        .joueurs(chakra.getListJoueurs())
        .build();
    }

    public ChakraSend getSalonUser(String username) {
        String salonId = userService.getSalonIdByUsername(username);
        return convert(getSalon(salonId), username);
    }

    public Joueur setActionPossible(String username){
        Chakra chakra = getSalon(userService.getSalonIdByUsername(username)).getChakra();
        Joueur joueur = chakra.getListJoueurs().get(chakra.getOu().get(username));
        System.out.println("je passe la ok ?");
        joueur.setActionPossible(calculActionPossible(joueur, chakra));
        System.out.println("je passe la pas ok ?");
        if (joueur.isAlui()){
            joueur.setAmoi(true);
            joueur.setMedite(false);
            joueur.setAlui(false);
            joueur.setActionChoisi(-1);
            joueur.setPionJouerDepart(new ArrayList<>());
            joueur.setPionJouerArriver(new ArrayList<>());
            joueur.getActionPossible().getSwitchChakra().setPossible(false);
            if (joueur.getPlateauJoueur().getChampNoir() > 0 && chakra.isPiocheInSac() && joueur.getPions_actions() > 0){
                boolean place = false;
                for(Integer pion : joueur.getPlateauJoueur().getChamps()[0]){
                    if (pion == null){
                        place = true;
                    }
                }
                if (place){
                    joueur.getActionPossible().getSwitchChakra().setQuoi(chakra.peutPrendreQuoi());
                    for (int i = 0; i < 7; i++){
                        if (joueur.getPlateauJoueur().getNbPeutPrendre()[i] == 0){
                            joueur.getActionPossible().getSwitchChakra().getQuoi()[i] = false;
                        }else{
                            if (joueur.getActionPossible().getSwitchChakra().getQuoi()[i] == true){
                                joueur.getActionPossible().getSwitchChakra().setPossible(true);
                            }
                        }
                    }
                }
            }
            try{
                chakra.setPlateauCentraleSave(deepCopy(chakra.getPlateauCentrale()));
                chakra.setJoueurSave(deepCopy(joueur));
            }catch(IOException | ClassNotFoundException e){
                e.printStackTrace();
            }
        }
        return joueur;
    }

    private ActionPossible calculActionPossible(Joueur joueur, Chakra chakra) {
        System.out.println("je passe la ok ? 1");
        if (joueur.getPions_actions() == 0){
            return ActionPossible.builder()
                .deuxUneMonte(DeuxUneMonte.builder().possible(false).build())
                .doubleEtUneDescente(DoubleEtUneDescente.builder().possible(false).build())
                .doubleMonte(DoubleMonte.builder().possible(false).build())
                .monteDescend(MonteDescend.builder().possible(false).build())
                .monteOuDescend(MonteOuDescend.builder().possible(false).build())
                .switchChakra(SwitchChakra.builder().possible(false).build())
                .tripleDescente(TripleDescente.builder().possible(false).build())
                .tripleUneDescente(TripleUneDescente.builder().possible(false).build())
                .build();
        }
        else{
            List<PossibiliteBouge> posInit = testChamp(joueur.getPlateauJoueur().getChampsLock(), joueur.getPlateauJoueur().getChamps(), 2, 3, new ArrayList<>());
            ActionPossible result = ActionPossible.builder()
                .tripleDescente(tripleDescenteCrea(posInit.get(0)))
                .doubleMonte(doubleMonteCrea(posInit.get(4)))
                .monteOuDescend(monteOuDescendCrea(posInit.get(2), posInit.get(3)))
                .switchChakra(SwitchChakra.builder().possible(false).quoi(null).build())
                .build();
            result = lesDescenteCrea(result ,posInit, joueur.getPlateauJoueur().getChampsLock(), joueur.getPlateauJoueur().getChamps());
            result = lesMonteCrea(result ,posInit, joueur.getPlateauJoueur().getChampsLock(), joueur.getPlateauJoueur().getChamps());
            return result;
        }
    }

    private ActionPossible lesMonteCrea(ActionPossible result, List<PossibiliteBouge> posInit, boolean[] champsLock, Integer[][] champs) {
        System.out.println("je passe la ok ? 2");
        DeuxUneMonte deuxUneMonte =  DeuxUneMonte.builder().possibilite(new HashMap<>()).possible(false).build();
        MonteDescend monteDescend = result.getMonteDescend();
        Map<List<Integer>, FuturePossibilite> possibilitesUneMonte = faitAction(posInit.get(3), champsLock, champs, 1, 1, false, new ArrayList<>());
        if (possibilitesUneMonte != null){
            for (Entry<List<Integer>, FuturePossibilite> entry : possibilitesUneMonte.entrySet()){
                if (entry.getValue().getPos().get(1).getPossible().getQui().size() > 0){
                    deuxUneMonte.setPossible(true);
                    deuxUneMonte.getPossibilite().put(entry.getKey(), entry.getValue().getPos().get(1).getPossible().getQui());
                }
                if (entry.getValue().getPos().get(0).getPossible().getQui().size() > 0 | entry.getValue().getPos().get(0).getPionNoir().getQui().size() > 0){
                    monteDescend.setPossible(true);
                    List<Integer> possibiliteApres = new ArrayList<>();
                    possibiliteApres.addAll(entry.getValue().getPos().get(0).getPossible().getQui());
                    possibiliteApres.addAll(entry.getValue().getPos().get(0).getPionNoir().getQui());
                    monteDescend.getMonteDescend().put(entry.getKey(), possibiliteApres);
                }
            }
        }
        result.setDeuxUneMonte(deuxUneMonte);
        result.setMonteDescend(monteDescend);
        return result;
    }

    private ActionPossible lesDescenteCrea(ActionPossible result, List<PossibiliteBouge> posInit, boolean[] champsLock, Integer[][] champs) {
        System.out.println("je passe la ok ? 3");
        TripleUneDescente tripleUneDescente = TripleUneDescente.builder().possible(false).possibilite(new HashMap<>()).build();
        DoubleEtUneDescente doubleEtUneDescente = DoubleEtUneDescente.builder().possible(false).deuxPuisUneDescente(new HashMap<>()).unePuisDeuxDescente(new HashMap<>()).build();
        MonteDescend monteDescend = MonteDescend.builder().possible(false).monteDescend(new HashMap<>()).descendMonte(new HashMap<>()).build();
        Map<List<Integer>, FuturePossibilite> possibilitesUneDescente = faitAction(posInit.get(2), champsLock, champs, 2, 1, true, new ArrayList<>());
        System.out.println("####################################################################");
        System.out.println(possibilitesUneDescente);
        System.out.println("####################################################################");
        Map<List<Integer>, FuturePossibilite> possibilitesDeuxDescente = faitAction(posInit.get(1), champsLock, champs, 1, 0, false, new ArrayList<>());
        if (possibilitesUneDescente != null){
            for (Entry<List<Integer>, FuturePossibilite> entry : possibilitesUneDescente.entrySet()) {
                if (entry.getValue().getPasApres() != null){
                    tripleUneDescente.setPossible(true);
                    Map<List<Integer>, List<Integer>> pas2 = new HashMap<>();
                    for (Entry<List<Integer>, FuturePossibilite> entry2: entry.getValue().getPasApres().entrySet()){
                        List<Integer> pas3 = new ArrayList<>();
                        for (PossibiliteBouge possibiliteBouge : entry2.getValue().getPos()){
                            // faire en sorte sur le front et check sur le back que le dernier champ affiche que les noir car pas de diff entre noir et pas noir
                            pas3.addAll(possibiliteBouge.getPossible().getQui());
                            pas3.addAll(possibiliteBouge.getPionNoir().getQui());
                        }
                        pas2.put(entry2.getKey(), pas3);
                    }
                    tripleUneDescente.getPossibilite().put(entry.getKey(), pas2);
                }
                if (entry.getValue().getPos().get(0).getPossible().getQui().size() > 0 | entry.getValue().getPos().get(0).getPionNoir().getQui().size() > 0){
                    doubleEtUneDescente.setPossible(true);
                    List<Integer> possibiliteApres = new ArrayList<>();
                    possibiliteApres.addAll(entry.getValue().getPos().get(0).getPossible().getQui());
                    possibiliteApres.addAll(entry.getValue().getPos().get(0).getPionNoir().getQui());
                    doubleEtUneDescente.getUnePuisDeuxDescente().put(entry.getKey(), possibiliteApres);
                }
                if (entry.getValue().getPos().get(2).getPossible().getQui().size() > 0){
                    monteDescend.setPossible(true);
                    monteDescend.getDescendMonte().put(entry.getKey(), entry.getValue().getPos().get(2).getPossible().getQui());
                }
            }
        }
        if (possibilitesDeuxDescente != null){
            for (Entry<List<Integer>, FuturePossibilite> entry: possibilitesDeuxDescente.entrySet()){
                // if (entry.getValue().getPos().get(0).getPossible().getQui().size() > 0 | entry.getValue().getPos().get(0).getPionNoir().getQui().size() > 0){
                doubleEtUneDescente.setPossible(true);
                List<Integer> possibiliteApres = new ArrayList<>();
                possibiliteApres.addAll(entry.getValue().getPos().get(0).getPossible().getQui());
                possibiliteApres.addAll(entry.getValue().getPos().get(0).getPionNoir().getQui());
                doubleEtUneDescente.getDeuxPuisUneDescente().put(entry.getKey(), possibiliteApres);
                // }
            }
        }
        result.setTripleUneDescente(tripleUneDescente);
        result.setDoubleEtUneDescente(doubleEtUneDescente);
        result.setMonteDescend(monteDescend);
        return result;
    }

    private Map<List<Integer>, FuturePossibilite> faitAction(PossibiliteBouge possibilite, boolean[] champsLock, Integer[][] champs, int descenteMax, int monteMax, boolean recursive, List<List<Integer>> dejaBouger){
        System.out.println("je passe la ok ? 4");
        Map<List<Integer>, FuturePossibilite> futurePossibilites = new HashMap<>();
        InfoPossible possible = possibilite.getPossible();
        InfoPossible pionNoir = possibilite.getPionNoir();
        boolean pas = false;
        System.out.println("j'arrive la au moins ? 5");
        boolean lock;
        boolean[] champsLockTest;
        boolean haveSolution;
        int arriveLa;
        int depart;
        Integer[][] champsTest;
        int i;
        int j;
        int k;
        List<List<Integer>> newDejaBouger;
        for(i = 0; i < possible.getQui().size(); i++){
            depart = possible.getQui().get(i);
            for (j = 0; j < 3; j++){
                champsTest = null;
                champsLockTest = null;
                if (champs[depart][j] != null && !dejaBouger.contains(Arrays.asList(depart, j))){
                    newDejaBouger = new ArrayList<>(dejaBouger);
                    haveSolution = false;
                    champsTest = copieChamps(champs);
                    champsLockTest = champsLock.clone();
                    k = 0;
                    lock = true;
                    arriveLa = possible.getArriveLa().get(i);
                    boolean placer = false; 
                    System.out.println("j'arrive la au moins ? 1");
                    while (k < 3){
                        if (champsTest[arriveLa][k] == null && !placer){
                            newDejaBouger.add(Arrays.asList(arriveLa, k));
                            placer = true;
                            champsTest[arriveLa][k] = champsTest[depart][j];
                            champsTest[depart][j] = null;
                            if (champsTest[arriveLa][k] != arriveLa-1){
                                k = 3;
                                lock = false;
                            }
                        }else if(champsTest[arriveLa][k] != null){
                            if(champsTest[arriveLa][k] != arriveLa-1){
                                lock = false;
                            }
                        }
                        k++;
                    }
                    if (lock){
                        champsLockTest[arriveLa-1] = true;
                    }
                    System.out.println("j'arrive la au moins ? 2");
                    if (depart-1 >= 0){
                        if (champsLockTest[depart-1]){
                            champsLockTest[depart-1] = false;
                        }
                    }
                    List<PossibiliteBouge>newPossibilites = testChamp(champsLockTest, champsTest, monteMax, descenteMax, newDejaBouger);
                    // List<PossibiliteBouge>newPossibilites = testChamp(champsLockTest, champsTest, monteMax, descenteMax, dejaBouger);
                    newPossibilites.removeAll(Collections.singleton(null)); // pour le premier pas donne du coup donne [deuxDescente, uneDescente, uneMonte] et le pas deux [uneDescente]
                    System.out.println(newPossibilites);
                    for (PossibiliteBouge possibiliteBouge : newPossibilites) {
                        System.out.println("j'arrive la au moins ?");
                        if (possibiliteBouge.getPossible().getQui().size() > 0 | possibilite.getPionNoir().getQui().size() > 0){
                            haveSolution = true;
                        }
                    }
                    if (haveSolution){
                        pas = true;
                        if (recursive){
                            futurePossibilites.put(Arrays.asList(depart,j), FuturePossibilite.builder()
                            .pas(1)
                            .champs(champsTest)
                            .champsLock(champsLockTest)
                            .pos(newPossibilites)
                            .pasApres(faitAction(newPossibilites.get(1), champsLockTest, champsTest, 1, 0, false, newDejaBouger))
                            .dejaBouger(newDejaBouger)
                            .build());
                        }else{
                            futurePossibilites.put(Arrays.asList(depart,j), FuturePossibilite.builder()
                            .pas(1)
                            .champs(champsTest)
                            .champsLock(champsLockTest)
                            .pos(newPossibilites)
                            .dejaBouger(newDejaBouger)
                            .build());
                        }
                    }
                }
            }
        }
        for(i = 0; i < pionNoir.getQui().size(); i++){
            depart = pionNoir.getQui().get(i);
            for (j = 0; j < 3; j++){
                champsTest = null;
                champsLockTest = null;
                if(champs[depart][j] != null){
                    if (champs[depart][j] == 7 && !dejaBouger.contains(Arrays.asList(depart, j))){
                        newDejaBouger = new ArrayList<>(dejaBouger);
                        haveSolution = false;
                        champsTest = copieChamps(champs);
                        champsLockTest = champsLock.clone();
                        champsTest[depart][j] = null;//je fais ca parce que le pion sera dans champNoir donc invisible pour les calcule en legende
                        // ceci va demande qu'au moment ou je fais l'action la elle soit calculer sur le serveur pour mettre a jour le plateau joueur avec le pions noir au bon endroit (+1 a champNoir)
                        List<PossibiliteBouge>newPossibilites = testChamp(champsLockTest, champsTest, monteMax, descenteMax, newDejaBouger);
                        // List<PossibiliteBouge>newPossibilites = testChamp(champsLockTest, champsTest, monteMax, descenteMax, dejaBouger);
                        newPossibilites.removeAll(Collections.singleton(null)); // pour le premier pas donne du coup donne [deuxDescente, uneDescente, uneMonte] et le pas deux [uneDescente]
                        for (PossibiliteBouge possibiliteBouge : newPossibilites) {
                            System.out.println("j'arrive la au moins ? ou la");
                            if (possibiliteBouge.getPossible().getQui().size() > 0){
                                haveSolution = true;
                            }
                        }
                        if (haveSolution){
                            pas = true;
                            if (recursive){
                                futurePossibilites.put(Arrays.asList(depart,j),FuturePossibilite.builder()
                                .pas(1)
                                .champs(champsTest)
                                .champsLock(champsLockTest)
                                .pos(newPossibilites)
                                .pasApres(faitAction(newPossibilites.get(1), champsLockTest, champsTest, 1, 0, false, newDejaBouger))
                                .dejaBouger(newDejaBouger)
                                .build());
                            }else{
                                futurePossibilites.put(Arrays.asList(depart,j),FuturePossibilite.builder()
                                .pas(1)
                                .champs(champsTest)
                                .champsLock(champsLockTest)
                                .pos(newPossibilites)
                                .dejaBouger(newDejaBouger)
                                .build());
                            }
                        }
                    }
                }
            }
        }
        if (pas){
            return futurePossibilites;
        }
        return null;
    }

    private Integer[][] copieChamps(Integer[][] champs) {
        System.out.println("je passe la ok ? 5");
        Integer[][] result = new Integer[8][3];
        for (int i = 0; i < 8; i++){
            for (int j = 0; j < 3; j++){
                result[i][j] = champs[i][j];
            }
        }
        return result;
    }

    private List<PossibiliteBouge> testChamp(boolean[] champsLock, Integer[][] champs, int monteMax, int descenteMax, List<List<Integer>> dejaBouger) {
        // List<PossibiliteBouge> result = new ArrayList<PossibiliteBouge>(){{
        //     add(PossibiliteBouge.builder().possible(InfoPossible.builder().qui(new ArrayList<Integer>()).arriveLa(new ArrayList<Integer>()).build()).pionNoir(InfoPossible.builder().qui(new ArrayList<Integer>()).arriveLa(new ArrayList<Integer>()).build()).build());    //trois descente
        //     add(PossibiliteBouge.builder().possible(InfoPossible.builder().qui(new ArrayList<Integer>()).arriveLa(new ArrayList<Integer>()).build()).pionNoir(InfoPossible.builder().qui(new ArrayList<Integer>()).arriveLa(new ArrayList<Integer>()).build()).build());    //deux descente
        //     add(PossibiliteBouge.builder().possible(InfoPossible.builder().qui(new ArrayList<Integer>()).arriveLa(new ArrayList<Integer>()).build()).pionNoir(InfoPossible.builder().qui(new ArrayList<Integer>()).arriveLa(new ArrayList<Integer>()).build()).build());    //une descente
        //     add(PossibiliteBouge.builder().possible(InfoPossible.builder().qui(new ArrayList<Integer>()).arriveLa(new ArrayList<Integer>()).build()).pionNoir(InfoPossible.builder().qui(new ArrayList<Integer>()).arriveLa(new ArrayList<Integer>()).build()).build());    //une monte
        //     add(PossibiliteBouge.builder().possible(InfoPossible.builder().qui(new ArrayList<Integer>()).arriveLa(new ArrayList<Integer>()).build()).pionNoir(InfoPossible.builder().qui(new ArrayList<Integer>()).arriveLa(new ArrayList<Integer>()).build()).build());    //deux monte
        // }};
        System.out.println("je passe la ok ? 6");
        List<PossibiliteBouge> result = new ArrayList<PossibiliteBouge>();
        boolean possibleLa;
        int posFinal;
        boolean havePionNoir;
        int j;
        int k;
        boolean lock;
        boolean aFaire;
        for (int i = 0; i < 3; i++){
            if (i < descenteMax ){
                result.add(0, PossibiliteBouge.builder()
                    .possible(InfoPossible.builder()
                        .qui(new ArrayList<Integer>())
                        .arriveLa(new ArrayList<Integer>())
                        .build())
                    .pionNoir(InfoPossible.builder()
                        .qui(new ArrayList<Integer>())
                        .arriveLa(new ArrayList<Integer>())
                        .build())
                    .build()
                );
            }else{
                result.add(0,null);
            }
        }
        for (int i = 0; i < 2; i++){
            if (i < monteMax ){
                result.add(PossibiliteBouge.builder()
                    .possible(InfoPossible.builder()
                        .qui(new ArrayList<Integer>())
                        .arriveLa(new ArrayList<Integer>())
                        .build())
                    .pionNoir(InfoPossible.builder()
                        .qui(new ArrayList<Integer>())
                        .arriveLa(new ArrayList<Integer>())
                        .build())
                    .build()
                );
            }else{
                result.add(null);
            }
        }
        for(int i = 0; i < 8; i++){
            System.out.println("premiere boucle ");
            aFaire = false;
            posFinal = i;
            havePionNoir = false;
            possibleLa = true;
            // possibleLa = false;
            // if(i==0){
            //     possibleLa = false;
            // }
            // else if(!champsLock[i-1]){
            //     possibleLa = true;
            // }
            if (possibleLa){
                System.out.println("possible la");
                j = 0;
                while(j<3){
                    System.out.println("possible la le j");
                    if (champs[i][j]!=null && !dejaBouger.contains(Arrays.asList(i, j))){
                        aFaire = true;
                        if (champs[i][j]==7){
                            havePionNoir=true;
                            j=2;
                        }
                    }
                    j++;
                }
            }
            if (aFaire){
                System.out.println("a faire");
                k = 0;
                for(j = 2; j >= 0; j--){
                    System.out.println("a faire boucle 1");
                    if (j>=3-descenteMax){
                        System.out.println("a faire 1");
                        // result.add(0, PossibiliteBouge.builder()
                        //     .possible(InfoPossible.builder()
                        //         .qui(new ArrayList<Integer>())
                        //         .arriveLa(new ArrayList<Integer>())
                        //         .build())
                        //     .pionNoir(InfoPossible.builder()
                        //         .qui(new ArrayList<Integer>())
                        //         .arriveLa(new ArrayList<Integer>())
                        //         .build())
                        //     .build()
                        // );
                        posFinal += 1;
                        if (posFinal == 8 && havePionNoir){
                            System.out.println("a faire 2");
                            result.get(j).getPionNoir().getQui().add(i);
                            result.get(j).getPionNoir().getArriveLa().add(posFinal);
                        }else if (posFinal < 8){
                            System.out.println("a faire 3");
                            lock = false;
                            if (posFinal - 1 < champsLock.length){
                                lock = champsLock[posFinal - 1];
                            }
                            while (lock){
                                System.out.println("a faire test lock");
                                posFinal += 1;
                                lock = false;
                                if (posFinal-1 < champsLock.length){
                                    lock = champsLock[posFinal - 1];
                                }
                            }
                            if (posFinal-1 == champsLock.length && havePionNoir){
                                System.out.println("a faire 4");
                                result.get(j).getPionNoir().getQui().add(i);
                                result.get(j).getPionNoir().getArriveLa().add(posFinal);
                            }else if(posFinal-1 < champsLock.length){
                                System.out.println("a faire 6");
                                if (k<5){
                                    System.out.println("a faire 7");
                                    k = 0;
                                    while (k < 3){
                                        System.out.println("a faire 8");
                                        if (champs[posFinal][k] == null){
                                            System.out.println("a faire 9");
                                            k = 3;
                                            result.get(j).getPossible().getQui().add(i);
                                            result.get(j).getPossible().getArriveLa().add(posFinal);
                                        }
                                        k++;
                                    }
                                    if (k==3){
                                        k = 5;
                                    }
                                }
                            }
                        }
                    }
                    // else{
                    //     System.out.println("a faire fezoifhez");
                    //     result.add(0, null);
                    // }
                }
                System.out.println(result);
                posFinal = i;
                k = 0;
                System.out.println("je passe au test de la monter");
                for (j = 3; j < 5; j++){
                    System.out.println("je passe au test de la monter 1");
                    if (j <= 2+monteMax){
                        System.out.println("je passe au test de la monter 2");
                        // result.add(PossibiliteBouge.builder()
                        //     .possible(InfoPossible.builder()
                        //         .qui(new ArrayList<Integer>())
                        //         .arriveLa(new ArrayList<Integer>())
                        //         .build())
                        //     .pionNoir(InfoPossible.builder()
                        //         .qui(new ArrayList<Integer>())
                        //         .arriveLa(new ArrayList<Integer>())
                        //         .build())
                        //     .build()
                        // );
                        posFinal += -1;
                        if (posFinal > 0){
                            lock = false;
                            if (posFinal - 1 > -1){
                                lock = champsLock[posFinal - 1];
                            }
                            while (lock){
                                posFinal += -1;
                                lock = false;
                                if (posFinal-1 > -1){
                                    lock = champsLock[posFinal - 1];
                                }
                            }
                            if (posFinal > 0){
                                System.out.println("je passe au test de la monter 5");
                                if (k<5){
                                    k = 0;
                                    while (k < 3){
                                        if (champs[posFinal][k] == null){
                                            System.out.println("je passe au test de la monter 4");
                                            k = 3;
                                            System.out.println(result.get(j));
                                            result.get(j).getPossible().getQui().add(i);
                                            result.get(j).getPossible().getArriveLa().add(posFinal);
                                        }
                                        k++;
                                    }
                                    if (k == 3){
                                        k = 5;
                                    }
                                }
                            }
                        }
                    }
                    // else{
                    //     result.add(null);
                    // }
                }
            }
        }
        System.out.println("je sort la ok ? 6");
        return result;
    }

    private TripleDescente tripleDescenteCrea(PossibiliteBouge pos){
        System.out.println("je passe la ok ? 7");
        TripleDescente tripleDescente = TripleDescente.builder().actions(new Integer[8]).actionNoir(new Integer[8]).build();
        if (pos.getPossible().getQui().size() > 0){
            tripleDescente.setPossible(true);
            for(int i = 0; i < pos.getPossible().getQui().size(); i++){
                tripleDescente.getActions()[pos.getPossible().getQui().get(i)] = pos.getPossible().getArriveLa().get(i);
            }
        }
        if(pos.getPionNoir().getQui().size() > 0){
            tripleDescente.setPossible(true);
            tripleDescente.setPionNoir(true);
            for (int i = 0; i < pos.getPionNoir().getQui().size(); i++){
                tripleDescente.getActionNoir()[pos.getPionNoir().getQui().get(i)] = pos.getPionNoir().getArriveLa().get(i);
            }
        }
        return tripleDescente;
    }

    private DoubleMonte doubleMonteCrea(PossibiliteBouge pos){
        System.out.println("je passe la ok ? 8");
        DoubleMonte doubleMonte = DoubleMonte.builder().actions(new Integer[8]).build();
        if (pos.getPossible().getQui().size() > 0){
            doubleMonte.setPossible(true);
            for(int i = 0; i < pos.getPossible().getQui().size(); i++){
                doubleMonte.getActions()[pos.getPossible().getQui().get(i)] = pos.getPossible().getArriveLa().get(i);
            }
        }
        return doubleMonte;
    }

    private MonteOuDescend monteOuDescendCrea(PossibiliteBouge descend, PossibiliteBouge monte){
        System.out.println("je passe la ok ? 9");
        MonteOuDescend monteOuDescend = MonteOuDescend.builder().actions(new Integer[8][2]).actionNoir(new Integer[8]).build();
        if (monte.getPossible().getQui().size() > 0){
            monteOuDescend.setPossible(true);
            for(int i = 0; i < monte.getPossible().getQui().size(); i++){
                monteOuDescend.getActions()[monte.getPossible().getQui().get(i)][0] = monte.getPossible().getArriveLa().get(i);
            }
        }
        if (descend.getPossible().getQui().size() > 0){
            monteOuDescend.setPossible(true);
            for(int i = 0; i < descend.getPossible().getQui().size(); i++){
                monteOuDescend.getActions()[descend.getPossible().getQui().get(i)][1] = descend.getPossible().getArriveLa().get(i);
            }
        }
        if(descend.getPionNoir().getQui().size() > 0){
            monteOuDescend.setPossible(true);
            monteOuDescend.setPionNoir(true);
            for (int i = 0; i < descend.getPionNoir().getQui().size(); i++){
                monteOuDescend.getActionNoir()[descend.getPionNoir().getQui().get(i)] = descend.getPionNoir().getArriveLa().get(i);
            }
        }
        return monteOuDescend;
    }

    public ChakraSend etatGame(String id) {
        SalonChakra salon = listSalonChakra.get(id);
        if (salon.getChakra().isGameStart()){
            return null;
        }
        boolean gameStart = true;
        String joueurQuiJoue = null;
        for (Joueur joueur : salon.getChakra().getListJoueurs()){
            if (!joueur.isConnect()){
                gameStart = false;
            }
            if(joueur.isAmoi()){
                joueurQuiJoue = joueur.getUsername();
            }
        }
        if (gameStart){
            salon.getChakra().setGameStart(gameStart);
            if (joueurQuiJoue == null){
                salon.getChakra().getListJoueurs().get(0).setAmoi(true);
                joueurQuiJoue = salon.getChakra().getListJoueurs().get(0).getUsername();
                try{
                    salon.getChakra().setPlateauCentraleSave(deepCopy(salon.getChakra().getPlateauCentrale()));
                    salon.getChakra().setJoueurSave(deepCopy(salon.getChakra().getListJoueurs().get(0)));
                }catch(IOException | ClassNotFoundException e){
                    e.printStackTrace();
                    return null;
                }
            }
            return convert(salon, joueurQuiJoue);
        }
        return null;
    }

    public ChakraSend placePions(PlacePionsRequest request, String name) {
        SalonChakra salon = listSalonChakra.get(userService.getSalonIdByUsername(name));
        Joueur joueur = salon.getChakra().getListJoueurs().get(salon.getChakra().getOu().get(name));
        if (request.getLigne() < 0 || request.getLigne() > 3){
            System.out.println("sortie 0");
            return convert(salon, name);
        }
        if (!joueur.isAmoi() || joueur.getActionsFaitesTour() != 0 || joueur.isMedite() || joueur.getActionChoisi() != -1){
            System.out.println("sortie 1");
            return convert(salon, name);
        }
        Integer pion = 0;
        List<Integer> pions = new ArrayList<Integer>();
        boolean pionNoirPris = false;
        for (int placePion : request.getPions()) {
            if (placePion < 0){
                System.out.println("sortie 2");
                return convert(salon, name);
            }
            else if(placePion > 3){
                System.out.println("sortie 3");
                return convert(salon, name);
            }else{
                pion = salon.getChakra().getPlateauCentrale().getPions()[request.getLigne()][placePion];
                if (pion == null){
                    convert(salon, name);
                }
                else if (pions.contains(pion)){
                    System.out.println("sortie 4");
                    return convert(salon, name);
                }
                pions.add(pion);
                if (pion < 7){
                    if (joueur.getPlateauJoueur().getNbPeutPrendre()[pion] == 0){
                        System.out.println("sortie 5");
                        return convert(salon, name);
                    }
                }else{
                    pionNoirPris = true;
                }
            }
        }
        System.out.println(Arrays.asList(salon.getChakra().getPlateauCentrale().getPions()[request.getLigne()]).contains(7));
        System.out.println(pionNoirPris);
        System.out.println(!(Arrays.asList(salon.getChakra().getPlateauCentrale().getPions()[request.getLigne()]).contains(7) && pionNoirPris));
        if (Arrays.asList(salon.getChakra().getPlateauCentrale().getPions()[request.getLigne()]).contains(7)){
            if (!pionNoirPris){
                System.out.println("sortie 6");
                return convert(salon, name);
            }
        }
        if (request.getIci() > 8 || request.getIci() < 0 ){
            System.out.println("sortie 7");
            return convert(salon, name);
        }
        if (request.getIci() - 1 > 0){
            if (joueur.getPlateauJoueur().getPionsChamps()[request.getIci() - 1]){
                System.out.println("sortie 8");
                return convert(salon, name);
            }
        }
        List<Integer> placesLibre = new ArrayList<Integer>();
        for (int i = 0; i < 3; i++) {
            if (joueur.getPlateauJoueur().getChamps()[request.getIci()][i] == null){
                placesLibre.add(i);
            }
        }
        if (placesLibre.size() < request.getPions().size()){
            System.out.println("sortie 9");
            return convert(salon, name);
        }
        for (int i = 0; i < request.getPions().size(); i++){
            joueur.getPlateauJoueur().getChamps()[request.getIci()][placesLibre.get(i)] = pions.get(i);
            if (pions.get(i) < 7){
                joueur.getPlateauJoueur().getNbPeutPrendre()[pions.get(i)] += -1;
            }
            salon.getChakra().prendPionCentrale(request.getLigne(), request.getPions().get(i));
        }
        if (request.getIci() - 1 >= 0){
            joueur.getPlateauJoueur().getPionsChamps()[request.getIci() - 1] = true;
            joueur.setPions_actions(joueur.getPions_actions() - 1);
        }
        if (pions.size() == 1){
            if (pions.get(0) == request.getIci() - 1){
                boolean lock = true;
                for (int i = 0; i < 3 && lock; i++){
                    if (joueur.getPlateauJoueur().getChamps()[request.getIci()][i] != null){
                        if (joueur.getPlateauJoueur().getChamps()[request.getIci()][i] != request.getIci() - 1){
                            lock = false;
                        }
                    }else{
                        lock = false;
                    }
                }
                if (lock){
                    joueur.getPlateauJoueur().getChampsLock()[request.getIci() - 1] = true;
                    joueur.setPions_actions(joueur.getPions_actions() + 1);
                    joueur.getPlateauJoueur().getPionsChamps()[request.getIci() - 1] = false;
                }
            }
        }
        joueur.setActionsFaitesTour(1);
        joueur.setAttenteValide(true);
        System.out.println("sortie 10");
        return convert(salon, name);
    }

    public static <T> T deepCopy(T object) throws IOException, ClassNotFoundException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(bos);
        oos.writeObject(object);
        oos.flush();
        oos.close();
        bos.close();

        byte[] byteData = bos.toByteArray();

        ByteArrayInputStream bais = new ByteArrayInputStream(byteData);
        return (T) new ObjectInputStream(bais).readObject();
    }

    public ChakraSend annuleAction(String name){
        SalonChakra salon = listSalonChakra.get(userService.getSalonIdByUsername(name));
        if (salon.getChakra().getListJoueurs().get(salon.getChakra().getOu().get(name)).isAmoi() && salon.getChakra().getListJoueurs().get(salon.getChakra().getOu().get(name)).getActionsFaitesTour() > 0){
            try {
                salon.getChakra().setPlateauCentrale(deepCopy(salon.getChakra().getPlateauCentraleSave()));
                salon.getChakra().getListJoueurs().set(salon.getChakra().getOu().get(name), deepCopy(salon.getChakra().getJoueurSave()));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return convert(salon, name);
    }

    public ChakraSend valideAction(String name){
        SalonChakra salon = listSalonChakra.get(userService.getSalonIdByUsername(name));
        if (salon.getChakra().getListJoueurs().get(salon.getChakra().getOu().get(name)).isAmoi() && salon.getChakra().getListJoueurs().get(salon.getChakra().getOu().get(name)).isAttenteValide()){
            Chakra chakra = salon.getChakra();
            Joueur joueur = chakra.getListJoueurs().get(salon.getChakra().getOu().get(name));
            chakra.checkPlateauCentrale();
            joueur.setActionPossible(null);
            joueur.setActionsFaitesTour(0);
            joueur.setAttenteValide(false);
            joueur.setActionChoisi(-1);
            joueur.setPionJouerDepart(new ArrayList<>());
            joueur.setPionJouerArriver(new ArrayList<>());
            joueur.setMedite(false);
            int cb = 0;
            for (int i = 0; i < 7; i++){
                if (joueur.getPlateauJoueur().getChampsLock()[i]){
                    cb += 1;
                }
            }
            if (cb >= 5){
                chakra.setLastTour(true);
            }
            joueur.setAmoi(false);
            int qui = chakra.getOu().get(name);
            if (debug){
                // if (cb == 1){
                //     chakra.setLastTour(true);
                // }
                for (Joueur joueurBoucle : chakra.getListJoueurs()){
                    joueurBoucle.setPionsVu(chakra.getPlateauCentrale().getPoints());
                }
                salon.getSalon().init();
                listSalonChakra.remove(userService.getSalonIdByUsername(name));
                return convert(salon, name, true);
            }
            if (qui == chakra.getListJoueurs().size()-1){
                if (chakra.isLastTour()){
                    for (Joueur joueurBoucle : chakra.getListJoueurs()){
                        joueurBoucle.setPionsVu(chakra.getPlateauCentrale().getPoints());
                    }
                    salon.getSalon().init();
                    listSalonChakra.remove(userService.getSalonIdByUsername(name));
                    return convert(salon, name, true);
                }
                qui = -1; // car il y a le plus un juste apres
            }
            qui += 1;
            joueur = chakra.getListJoueurs().get(qui);
            if (joueur.getActionPossible() != null){
                joueur.setAmoi(true);
                joueur.setMedite(false);
                joueur.getActionPossible().getSwitchChakra().setPossible(false);
                if (joueur.getPlateauJoueur().getChampNoir() > 0 && chakra.isPiocheInSac() && joueur.getPions_actions() > 0){
                    boolean place = false;
                    for(Integer pion : joueur.getPlateauJoueur().getChamps()[0]){
                        if (pion == null){
                            place = true;
                        }
                    }
                    if (place){
                        joueur.getActionPossible().getSwitchChakra().setQuoi(chakra.peutPrendreQuoi());
                        for (int i = 0; i < 7; i++){
                            if (joueur.getPlateauJoueur().getNbPeutPrendre()[i] == 0){
                                joueur.getActionPossible().getSwitchChakra().getQuoi()[i] = false;
                            }else{
                                if (joueur.getActionPossible().getSwitchChakra().getQuoi()[i] == true){
                                    joueur.getActionPossible().getSwitchChakra().setPossible(true);
                                }
                            }
                        }
                    }
                }
                joueur.setActionChoisi(-1);
                joueur.setPionJouerDepart(new ArrayList<>());
                joueur.setPionJouerArriver(new ArrayList<>());
            }else{
                joueur.setAlui(true);
            }
            joueur.setActionsFaitesTour(0);
            joueur.setAttenteValide(false);
            try{
                chakra.setPlateauCentraleSave(deepCopy(salon.getChakra().getPlateauCentrale()));
                chakra.setJoueurSave(deepCopy(salon.getChakra().getListJoueurs().get(qui)));
            }catch(IOException | ClassNotFoundException e){
                e.printStackTrace();
            }
            return convert(salon, joueur.getUsername());
        }
        return convert(salon, name);
    }

    public Joueur getJoueur(String name) {
        Chakra chakra = getSalon(userService.getSalonIdByUsername(name)).getChakra();
        return chakra.getListJoueurs().get(chakra.getOu().get(name));
    }

    public ChakraSend setActionJoueur(int action, String name) {
        SalonChakra salon = getSalon(userService.getSalonIdByUsername(name));
        Joueur joueur = salon.getChakra().getListJoueurs().get(salon.getChakra().getOu().get(name));
        if (joueur.isAmoi() && joueur.getActionsFaitesTour() == 0){
            if(action >= 0 && action <= 7){
                if (!joueur.getPlateauJoueur().getActions()[action] && joueur.getPions_actions() > 0 && joueur.canAction(action)){
                    System.out.println(action);
                    joueur.setActionChoisi(action);
                    joueur.setPions_actions(joueur.getPions_actions() - 1);
                    joueur.getPlateauJoueur().getActions()[action] = true;
                    joueur.setActionsFaitesTour(1);
                }
            }
        }
        System.out.println("avant l'envoie");
        System.out.println(joueur);
        System.out.println(salon);
        return convert(salon, name);
    }

    public ChakraSend bougePion(BougePionRequest bougePionRequest, String name) {
        SalonChakra salon = getSalon(userService.getSalonIdByUsername(name));
        Joueur joueur = salon.getChakra().getListJoueurs().get(salon.getChakra().getOu().get(name));
        if (joueur.isAmoi()){
            if (bougePionRequest.getPion().get(0) > 7 || bougePionRequest.getPion().get(0) < 0 || bougePionRequest.getPion().get(1) > 3 || bougePionRequest.getPion().get(1) < 0){
                return convert(salon, name);
            }
            if (bougePionRequest.getVaLa().get(0) > 8 || bougePionRequest.getVaLa().get(0) < 1|| bougePionRequest.getVaLa().get(1) > 3 || bougePionRequest.getVaLa().get(1) < 0){
                return convert(salon, name);
            }
            if (joueur.getPlateauJoueur().getChamps()[bougePionRequest.getPion().get(0)][bougePionRequest.getPion().get(1)] == null){
                return convert(salon, name);
            }
            if (bougePionRequest.getVaLa().get(0) != 8){
                if (joueur.getPlateauJoueur().getChamps()[bougePionRequest.getVaLa().get(0)][bougePionRequest.getVaLa().get(1)] != null){
                    return convert(salon, name);
                }
            }
            for (List<Integer> place : joueur.getPionJouerArriver()){
                if (place.get(0) == bougePionRequest.getPion().get(0) && place.get(1) == bougePionRequest.getPion().get(1)){
                    return convert(salon, name);
                }
            }
            int pasDeCombien = 0;
            int pasChampLock = 0;
            int sens = 0;
            Integer[] champ; 
            if (bougePionRequest.getPion().get(0) < bougePionRequest.getVaLa().get(0)){
                sens = 1;
            }else{
                sens = -1;
            }
            System.out.println("je suis passé au moins la");
            while (bougePionRequest.getPion().get(0) + pasDeCombien + pasChampLock != bougePionRequest.getVaLa().get(0)) {
                if (sens == -1 && bougePionRequest.getPion().get(0) + pasDeCombien + pasChampLock == -1){
                    return convert(salon, name);
                }
                else if (bougePionRequest.getPion().get(0) + pasDeCombien + pasChampLock + sens == 8){
                    if (joueur.getPlateauJoueur().getChamps()[bougePionRequest.getPion().get(0)][bougePionRequest.getPion().get(1)] == 7){
                        pasDeCombien += sens;
                    }else{
                        return convert(salon, name);
                    }
                }else if (joueur.getPlateauJoueur().getChampsLock()[bougePionRequest.getPion().get(0) + pasDeCombien + pasChampLock + sens - 1]){
                    pasChampLock += sens;
                }else{
                    champ = joueur.getPlateauJoueur().getChamps()[bougePionRequest.getPion().get(0) + pasDeCombien + pasChampLock + sens];
                    if (champ[0] == null || champ[1] == null || champ[2] == null){
                        pasDeCombien += sens;
                    }else{
                        return convert(salon, name);
                    }
                }
            }
            System.out.println("je suis passé au moins la");
            if(joueur.getActionChoisi() == 0 && pasDeCombien == 3){
                if (joueur.getPionJouerDepart().size() == 0){
                    joueur.bougePion(bougePionRequest.getPion().get(0), bougePionRequest.getPion().get(1), bougePionRequest.getVaLa().get(0), bougePionRequest.getVaLa().get(1));
                    joueur.getPionJouerArriver().add(new ArrayList<>(bougePionRequest.getVaLa()));
                    joueur.getPionJouerDepart().add(new ArrayList<>(bougePionRequest.getPion()));
                    joueur.setAttenteValide(true);
                }
            }else if(joueur.getActionChoisi() == 1 && pasDeCombien == 1){
                if (joueur.getPionJouerDepart().size() < 3){
                    joueur.getPionJouerArriver().add(new ArrayList<>(bougePionRequest.getVaLa()));
                    joueur.getPionJouerDepart().add(new ArrayList<>(bougePionRequest.getPion()));
                    joueur.bougePion(bougePionRequest.getPion().get(0), bougePionRequest.getPion().get(1), bougePionRequest.getVaLa().get(0), bougePionRequest.getVaLa().get(1));
                    if (joueur.getPionJouerDepart().size() == 3){
                        joueur.setAttenteValide(true);
                    }
                }
            }else if (joueur.getActionChoisi() == 2 && (pasDeCombien == 1 || pasDeCombien == 2)){
                joueur.getPionJouerArriver().add(new ArrayList<>(bougePionRequest.getVaLa()));
                joueur.getPionJouerDepart().add(new ArrayList<>(bougePionRequest.getPion()));
                if (joueur.getPionJouerDepart().size() == 1){
                    if (pasDeCombien == 1){
                        joueur.getActionPossible().getDoubleEtUneDescente().setDeuxPuisUneDescente(null);
                        joueur.bougePion(bougePionRequest.getPion().get(0), bougePionRequest.getPion().get(1), bougePionRequest.getVaLa().get(0), bougePionRequest.getVaLa().get(1));
                    }else{
                        joueur.getActionPossible().getDoubleEtUneDescente().setUnePuisDeuxDescente(null);
                        joueur.bougePion(bougePionRequest.getPion().get(0), bougePionRequest.getPion().get(1), bougePionRequest.getVaLa().get(0), bougePionRequest.getVaLa().get(1));
                    }
                }else if (joueur.getPionJouerDepart().size() == 2){
                    if (joueur.getActionPossible().getDoubleEtUneDescente().getDeuxPuisUneDescente() == null && pasDeCombien == 2){
                        joueur.bougePion(bougePionRequest.getPion().get(0), bougePionRequest.getPion().get(1), bougePionRequest.getVaLa().get(0), bougePionRequest.getVaLa().get(1));
                        joueur.setAttenteValide(true);
                    }else if (joueur.getActionPossible().getDoubleEtUneDescente().getUnePuisDeuxDescente() == null && pasDeCombien == 1){
                        joueur.bougePion(bougePionRequest.getPion().get(0), bougePionRequest.getPion().get(1), bougePionRequest.getVaLa().get(0), bougePionRequest.getVaLa().get(1));
                        joueur.setAttenteValide(true);
                    }
                }
            }else if (joueur.getActionChoisi() == 3 && pasDeCombien == -2){
                if (joueur.getPionJouerDepart().size() == 0){
                    joueur.bougePion(bougePionRequest.getPion().get(0), bougePionRequest.getPion().get(1), bougePionRequest.getVaLa().get(0), bougePionRequest.getVaLa().get(1));
                    joueur.getPionJouerArriver().add(new ArrayList<>(bougePionRequest.getVaLa()));
                    joueur.getPionJouerDepart().add(new ArrayList<>(bougePionRequest.getPion()));
                    joueur.setAttenteValide(true);
                }
            }else if (joueur.getActionChoisi() == 4 && pasDeCombien == -1){
                if (joueur.getPionJouerDepart().size() < 2){
                    joueur.bougePion(bougePionRequest.getPion().get(0), bougePionRequest.getPion().get(1), bougePionRequest.getVaLa().get(0), bougePionRequest.getVaLa().get(1));
                    joueur.getPionJouerArriver().add(new ArrayList<>(bougePionRequest.getVaLa()));
                    joueur.getPionJouerDepart().add(new ArrayList<>(bougePionRequest.getPion()));
                    if (joueur.getPionJouerDepart().size() == 2){
                        joueur.setAttenteValide(true);
                    }
                }
            }else if (joueur.getActionChoisi() == 5 && (pasDeCombien == -1 || pasDeCombien == 1)){
                joueur.getPionJouerArriver().add(new ArrayList<>(bougePionRequest.getVaLa()));
                joueur.getPionJouerDepart().add(new ArrayList<>(bougePionRequest.getPion()));
                if (joueur.getPionJouerDepart().size() == 1){
                    if (pasDeCombien == -1){
                        joueur.getActionPossible().getMonteDescend().setDescendMonte(null);
                        joueur.bougePion(bougePionRequest.getPion().get(0), bougePionRequest.getPion().get(1), bougePionRequest.getVaLa().get(0), bougePionRequest.getVaLa().get(1));
                    }else{
                        joueur.getActionPossible().getMonteDescend().setMonteDescend(null);
                        joueur.bougePion(bougePionRequest.getPion().get(0), bougePionRequest.getPion().get(1), bougePionRequest.getVaLa().get(0), bougePionRequest.getVaLa().get(1));
                    }
                }else if (joueur.getPionJouerDepart().size() == 2){
                    if (joueur.getActionPossible().getMonteDescend().getDescendMonte() == null && pasDeCombien == 1){
                        joueur.bougePion(bougePionRequest.getPion().get(0), bougePionRequest.getPion().get(1), bougePionRequest.getVaLa().get(0), bougePionRequest.getVaLa().get(1));
                        joueur.setAttenteValide(true);
                    }else if (joueur.getActionPossible().getMonteDescend().getMonteDescend() == null && pasDeCombien == -1){
                        joueur.bougePion(bougePionRequest.getPion().get(0), bougePionRequest.getPion().get(1), bougePionRequest.getVaLa().get(0), bougePionRequest.getVaLa().get(1));
                        joueur.setAttenteValide(true);
                    }
                }
            }else if (joueur.getActionChoisi() == 6 && (pasDeCombien == -1 || pasDeCombien == 1)){
                if (joueur.getPionJouerDepart().size() == 0){
                    joueur.bougePion(bougePionRequest.getPion().get(0), bougePionRequest.getPion().get(1), bougePionRequest.getVaLa().get(0), bougePionRequest.getVaLa().get(1));
                    joueur.getPionJouerArriver().add(new ArrayList<>(bougePionRequest.getVaLa()));
                    joueur.getPionJouerDepart().add(new ArrayList<>(bougePionRequest.getPion()));
                    joueur.setAttenteValide(true);
                }
            }
        }
        return convert(salon, name);
    }

    public ChakraSend pionSC(SelectPionSCRequest selectPionSCRequest, String name) {
        SalonChakra salon = listSalonChakra.get(userService.getSalonIdByUsername(name));
        Joueur joueur = salon.getChakra().getListJoueurs().get(salon.getChakra().getOu().get(name));
        if (selectPionSCRequest.getPion() >=0 && selectPionSCRequest.getPion() < 8 && joueur.isAmoi()){
            if (joueur.getActionPossible().getSwitchChakra().getQuoi()[selectPionSCRequest.getPion()] && joueur.getActionPossible().getSwitchChakra().isPossible() && joueur.getActionChoisi() == 7){
                int position = -1;
                for (int i = 0; i < 3; i++){
                    if (joueur.getPlateauJoueur().getChamps()[0][1] == null && position == -1){
                        position = i;
                    }
                }
                if (position != -1){
                    salon.getChakra().retireSac(selectPionSCRequest.getPion());
                    joueur.getPlateauJoueur().getChamps()[0][position] = selectPionSCRequest.getPion();
                    joueur.getPlateauJoueur().getNbPeutPrendre()[selectPionSCRequest.getPion()] += -1;
                    joueur.getPlateauJoueur().setChampNoir(joueur.getPlateauJoueur().getChampNoir() - 1);
                    joueur.setAttenteValide(true);
                }
            }
        }
        return convert(salon, name);
    }

    public ChakraSend selectMedite(String name) {
        SalonChakra salon = listSalonChakra.get(userService.getSalonIdByUsername(name));
        Joueur joueur = salon.getChakra().getListJoueurs().get(salon.getChakra().getOu().get(name));
        if (joueur.getActionsFaitesTour() == 0 && joueur.isAmoi()){
            joueur.setActionsFaitesTour(1);
            joueur.setMedite(true);
            for (int i = 0; i < 8; i++){
                if (joueur.getPlateauJoueur().getActions()[i]){
                    joueur.getPlateauJoueur().getActions()[i] = false;
                    joueur.setPions_actions(joueur.getPions_actions() + 1);
                }
            }
            for (int i = 0; i < 7; i++){
                if (joueur.getPionsVu()[i] == 0){
                    return convert(salon, name);
                }
            }
            joueur.setAttenteValide(true);
            return valideAction(name);
        }
        return convert(salon, name);
    }

    public ChakraSend voirLui(VoirLuiRequest voirLuiRequest, String name) {
        SalonChakra salon = listSalonChakra.get(userService.getSalonIdByUsername(name));
        Joueur joueur = salon.getChakra().getListJoueurs().get(salon.getChakra().getOu().get(name));
        if (joueur.getActionsFaitesTour() == 1 && joueur.isAmoi() && joueur.isMedite()){
            joueur.getPionsVu()[voirLuiRequest.getPion()] = salon.getChakra().getPlateauCentrale().getPoints().get(voirLuiRequest.getPion());
            joueur.setAttenteValide(true);
            return valideAction(name);
        }
        return convert(salon, name);
    }

    public boolean joueurDeco(String username, String salonId) {
        SalonChakra salon = listSalonChakra.get(salonId);
        boolean vide = true;
        for (Joueur joueur : salon.getChakra().getListJoueurs()){
            if (joueur.getUsername().equals(username)){
                joueur.setConnect(false);
            }
            if (joueur.isConnect()){
                vide = false;
            }
        }
        if(salon.getChakra().isGameStart()){
            return vide;
        }
        return false;
    }

}
