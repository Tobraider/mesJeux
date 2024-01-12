package com.tobie.mesJeux.salon.services;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.tobie.mesJeux.salon.models.Chakra;
import com.tobie.mesJeux.salon.models.ChangeJoueurJoueRequest;
import com.tobie.mesJeux.salon.models.ResponseId;
import com.tobie.mesJeux.salon.models.Salon;
import com.tobie.mesJeux.salon.models.changeNombreJoueursRequest;
import com.tobie.mesJeux.services.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SalonService {

    private final Set<Integer> salonsEnCours;
    private final Map<String, Salon> listSalon;
    private final UserService userService;

    public ResponseId createSalon(){
        boolean nok = true;
        int randomValue = 0;
        while (nok) {
            randomValue = (int) (Math.random()*900000) + 100000;
            if (!salonsEnCours.contains(randomValue)){
                // TODO faire un someone here
                nok = false;
            }
        }
        salonsEnCours.add(randomValue);
        String idSalon = Integer.toString(randomValue);
        listSalon.put(idSalon, Salon.builder().id(idSalon).jeu(new Chakra()).listeJoueur(new ArrayList<String>()).canJoin(true).start(false).build());
        return ResponseId.builder().id(idSalon).build();
    }

    public Salon getSalon(String id) {
        return listSalon.get(id);
    }


    public void addJoueurSalon(String idSalon, String username, String sessionId){
        // TODO deconnecter s'il est deja connecté quelque part et que ce n'est pas ce salon. Gerer ca dans le token (faire une recherche par user dans la table token)
        userService.setSalonIdAndSessionIdByUsername(idSalon, sessionId, username);
        System.out.println("fin du set la ca marche xD");
        System.out.println(listSalon);
        System.out.println(idSalon);
        System.out.println(idSalon.getClass());
        System.out.println(listSalon.get(idSalon));
        System.out.println(listSalon.get(idSalon).getListeJoueur());
        System.out.println(listSalon.get(idSalon).getListeJoueur().contains(username));
        if(!listSalon.get(idSalon).getListeJoueur().contains(username)){
            System.out.println("je suis passer par la add joueur");
            listSalon.get(idSalon).addListeJoueur(username);
            System.out.println("je suis passer par la add joueur encore");
            System.out.println(listSalon.get(idSalon));
        }
        System.out.println("je suis passer par la add joueur fin");
    }

    public Salon getSalonUser(String username) {
        String salonId = userService.getSalonIdByUsername(username);
        return getSalon(salonId);
    }

    public Salon disconnect(String username, String salonId) {
        if (listSalon.containsKey(salonId)){
            Salon salon = listSalon.get(salonId);
            if (salon.getListeJoueur().contains(username)){
                if (salon.removeJoueur(username)){
                    return salon;
                }
            }
        }
        return null;
    }

    public Salon changeJoueurJoue(String username, ChangeJoueurJoueRequest request) {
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
        return salon;
    }

    public Salon changeNombreJoueurs(String username, changeNombreJoueursRequest request) {
        Salon salon = listSalon.get(userService.getSalonIdByUsername(username));
        if (salon.getChefUsername().equals(username)){
            salon.changeNombreJoueurs(request.getNombreJoueur());
        }
        return salon;
    }

    public boolean isOkSubscribe(String username, String channelId) {
        Salon salon = listSalon.get(channelId);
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

    public Salon startGame(String username) {
        Salon salon = listSalon.get(userService.getSalonIdByUsername(username));
        if (salon.getChefUsername().equals(username)){
            salon.startGame();
        }
        return salon;
    }
}
