package com.tobie.mesJeux.salon.services;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.tobie.mesJeux.chakra.models.Chakra;
import com.tobie.mesJeux.chakra.services.ChakraService;
import com.tobie.mesJeux.salon.models.ChangeJoueurJoueRequest;
import com.tobie.mesJeux.salon.models.Jeu;
import com.tobie.mesJeux.salon.models.ResponseId;
import com.tobie.mesJeux.salon.models.Salon;
import com.tobie.mesJeux.salon.models.SalonSend;
import com.tobie.mesJeux.salon.models.changeJeuRequest;
import com.tobie.mesJeux.salon.models.changeNombreJoueursRequest;
import com.tobie.mesJeux.services.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SalonService {

    private final Set<Integer> salonsEnCours;
    private final Map<String, Salon> listSalon;
    private final UserService userService;
    private final ChakraService chakraService;

    public ResponseId createSalon(){
        boolean nok = true;
        int randomValue = 0;
        while (nok) {
            randomValue = (int) (Math.random()*900000) + 100000;
            if (!salonsEnCours.contains(randomValue)){
                nok = false;
            }
        }
        salonsEnCours.add(randomValue);
        String idSalon = Integer.toString(randomValue);
        listSalon.put(idSalon, Salon.builder().id(idSalon).jeu(new Chakra()).listeJoueur(new ArrayList<String>()).canJoin(true).start(false).connect(new ArrayList<>()).connected(new ArrayList<>()).seReco(new ArrayList<>()).build());
        return ResponseId.builder().id(idSalon).build();
    }

    private SalonSend convert(Salon salon){
        Jeu jeu = salon.getJeu();
        return SalonSend.builder()
            .id(salon.getId())
            .listeJoueur(salon.getListeJoueur())
            .jeu(new Jeu(jeu.getName(), jeu.getImage(), jeu.getNombreJoueur(), jeu.getNombreJoueurMin(), jeu.getNombreJoueurMax(), jeu.getTempsMoyen(), jeu.getListJoueurJoue()))
            .chefUsername(salon.getChefUsername())
            .start(salon.isStart())
            .connect(salon.getConnect())
            .connected(salon.getConnected())
            .build();
    }

    public SalonSend getSalon(String id) {
        return convert(listSalon.get(id));
    }


    public void addJoueurSalon(String idSalon, String username, String sessionId){
        userService.setSalonIdAndSessionIdByUsername(idSalon, sessionId, username);
        System.out.println("fin du set la ca marche xD");
        System.out.println(listSalon);
        System.out.println(idSalon);
        System.out.println(idSalon.getClass());
        System.out.println(listSalon.get(idSalon));
        System.out.println(listSalon.get(idSalon).getListeJoueur());
        System.out.println(listSalon.get(idSalon).getListeJoueur().contains(username));
        if(!listSalon.get(idSalon).getListeJoueur().contains(username) || listSalon.get(idSalon).getSeReco().contains(username)){
            System.out.println("je suis passer par la add joueur");
            listSalon.get(idSalon).addListeJoueur(username);
            System.out.println("je suis passer par la add joueur encore");
            System.out.println(listSalon.get(idSalon));
        }else{
            listSalon.get(idSalon).joueurConnect(username);
        }
        System.out.println("je suis passer par la add joueur fin");
    }

    public SalonSend getSalonUser(String username) {
        String salonId = userService.getSalonIdByUsername(username);
        return getSalon(salonId);
    }

    public SalonSend disconnect(String username, String salonId) {
        if (listSalon.containsKey(salonId)){
            Salon salon = listSalon.get(salonId);
            if (salon.isStart()){
                boolean salonVide = false;
                if (salon.getJeu().getName() == "chakra"){
                    salonVide = chakraService.joueurDeco(username, salonId);
                }
                if(salonVide){
                    salonsEnCours.remove(Integer.parseInt(salonId));
                    listSalon.remove(salonId);
                }else{
                    return convert(salon);
                }
            }
            if (salon.getListeJoueur().contains(username)){
                if (salon.removeJoueur(username)){
                    if (salon.getListeJoueur().size() > 0){
                        return convert(salon);
                    }else{
                        salonsEnCours.remove(Integer.parseInt(salonId));
                        listSalon.remove(salonId);
                    }
                }
            }
        }
        return null;
    }

    public SalonSend changeJoueurJoue(String username, ChangeJoueurJoueRequest request) {
        System.out.println(request.getUsername());
        System.out.println(request.getUsername().equals("null"));
        System.out.println(request.getUsername()==null);
        Salon salon = listSalon.get(userService.getSalonIdByUsername(username));
        if ((salon.getListeJoueur().contains(request.getUsername()) & (salon.getChefUsername().equals(username)))){
            salon.changeListJoueurJoue(request.getPosition(), request.getUsername());
        } else if ((request.getUsername().equals("null")) & (salon.getChefUsername().equals(username))){
            salon.changeListJoueurJoue(request.getPosition(), null);
        }
        System.out.println(salon);
        return convert(salon);
    }

    public SalonSend changeJeu(String username, changeJeuRequest request){
        Salon salon = listSalon.get(userService.getSalonIdByUsername(username));
        if (salon.getChefUsername().equals(username)){
            salon.changeJeu(request.getAjoutIndex());
        }
        return convert(salon);
    }

    public SalonSend changeNombreJoueurs(String username, changeNombreJoueursRequest request) {
        Salon salon = listSalon.get(userService.getSalonIdByUsername(username));
        if (salon.getChefUsername().equals(username)){
            salon.changeNombreJoueurs(request.getNombreJoueur());
        }
        return convert(salon);
    }

    public boolean isOkSubscribe(String username, String channelId) {
        Salon salon = listSalon.get(channelId);
        System.out.println(salon);
        if (salon.getListeJoueur().contains(username)){
            return true;
        }
        else if (salon.isCanJoin()){
            if (salon.getListeJoueur().size() < 10){
                return true;
            }
        }
        return false;
    }

    public SalonSend startGame(String username) {
        Salon salon = listSalon.get(userService.getSalonIdByUsername(username));
        if (salon.getChefUsername().equals(username)){
            for (String joueur : salon.getJeu().getListJoueurJoue()){
                if (salon.getConnected().contains(joueur)){
                    return convert(salon);
                }
            }
            salon.startGame();
        }
        if (salon.getJeu().getName().equals("chakra")){
            chakraService.addSalon(salon);
        }
        return convert(salon);
    }

    public boolean joueurIn(String username, String salonID) {
        System.out.println(username);
        System.out.println(salonID);
        System.out.println(listSalon);
        System.out.println(listSalon.get(salonID));
        if (salonID == null){
            return true;
        }
        return listSalon.get(salonID).getListeJoueur().contains(username);
    }

    public boolean reco(String name) {
        Salon salon = listSalon.get(userService.getSalonIdByUsername(name));
        if (salon.getConnected().contains(name) && !salon.getSeReco().contains(name)){
            salon.addSeReco(name);
            return true;
        }
        return false;
    }

    public String getSalonIdUser(String name) {
        return listSalon.get(userService.getSalonIdByUsername(name)).getId();
    }

    public boolean salonExist(String salonId) {
        return listSalon.keySet().contains(salonId);
    }
}
