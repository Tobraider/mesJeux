package com.tobie.mesJeux.chakra.controllers;

import java.security.Principal;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.tobie.mesJeux.chakra.models.BougePionRequest;
import com.tobie.mesJeux.chakra.models.ChakraSend;
import com.tobie.mesJeux.chakra.models.ChoixActionRequest;
import com.tobie.mesJeux.chakra.models.Joueur;
import com.tobie.mesJeux.chakra.models.PlacePionsRequest;
import com.tobie.mesJeux.chakra.models.SelectPionSCRequest;
import com.tobie.mesJeux.chakra.models.VoirLuiRequest;
import com.tobie.mesJeux.chakra.services.ChakraService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ChakraWsController {

    private final SimpMessagingTemplate simpMessagingTemplate;
    private final ChakraService chakraService;

    @MessageMapping("/chakra/refresh")
    public void refresh(@Payload String message, Principal user){
        ChakraSend salon = chakraService.getSalonUser(user.getName());
        System.out.println("CEST LA LERREUR COTE SERVEUR EN LEGENDE");
        System.out.println(salon.getChakraSendAll());
        System.out.println(salon.getJoueur());
        System.out.println("/ws/games/salon/"+salon.getId());
        System.out.println("/ws/games/salon/"+salon.getId()+"/"+user.getName());
        // simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId(), salon);
        ChakraSend salonNew = chakraService.etatGame(salon.getId());
        if (salonNew != null){
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salonNew.getId()+"/chakra", salonNew.getChakraSendAll());
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salonNew.getId()+"/"+salonNew.getJoueur().getUsername(), salonNew.getJoueur());
            Joueur joueur = chakraService.getJoueur(user.getName());
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salonNew.getId()+"/"+joueur.getUsername(), joueur);
        }else{
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/chakra", salon.getChakraSendAll());
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+user.getName(), salon.getJoueur());
        }
    }

    @MessageMapping("/chakra/placePions")
    public void placePions(@Payload PlacePionsRequest request, Principal user){
        ChakraSend salon = chakraService.placePions(request, user.getName());
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/chakra", salon.getChakraSendAll());
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+user.getName(), salon.getJoueur());
    }

    @MessageMapping("/chakra/annuleTour")
    public void annuleTour(@Payload String request, Principal user){
        ChakraSend salon = chakraService.annuleAction(user.getName());
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/chakra", salon.getChakraSendAll());
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+user.getName(), salon.getJoueur());
    }

    @MessageMapping("/chakra/valideTour")
    public void valideTour(@Payload String request, Principal user){
        ChakraSend salon = chakraService.valideAction(user.getName());
        if (salon.getChakraSendAll().isFini()){
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/chakra", salon.getChakraSendAll());
            for(Joueur joueur : salon.getJoueurs()){
                simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+joueur.getUsername(), joueur);
            }
        }else{
            Joueur joueur;
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/chakra", salon.getChakraSendAll());
            if (!salon.getJoueur().getUsername().equals(user.getName())){
                joueur = chakraService.getJoueur(user.getName());
                simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+joueur.getUsername(), joueur);
            }
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+salon.getJoueur().getUsername(), salon.getJoueur());
            joueur = chakraService.setActionPossible(user.getName());
            if(joueur.isAmoi()){
                System.out.println("je passe la au moins");
                System.out.println(joueur);
                simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+joueur.getUsername(), joueur);
            }
        }
    }

    @MessageMapping("/chakra/choixAction")
    public void choixAction(@Payload ChoixActionRequest choixActionRequest, Principal user){
        ChakraSend salon = chakraService.setActionJoueur(choixActionRequest.getAction(), user.getName());
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/chakra", salon.getChakraSendAll());
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+user.getName(), salon.getJoueur());
    }

    @MessageMapping("/chakra/bougePion")
    public void bougePion(@Payload BougePionRequest bougePionRequest, Principal user){
        ChakraSend salon = chakraService.bougePion(bougePionRequest, user.getName());
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/chakra", salon.getChakraSendAll());
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+user.getName(), salon.getJoueur());
    }

    @MessageMapping("/chakra/selectPionSC")
    public void selectPionSC(@Payload SelectPionSCRequest selectPionSCRequest, Principal user){
        ChakraSend salon = chakraService.pionSC(selectPionSCRequest, user.getName());
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/chakra", salon.getChakraSendAll());
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+user.getName(), salon.getJoueur());
    }

    @MessageMapping("/chakra/medite")
    public void medite(@Payload String request, Principal user){
        ChakraSend salon = chakraService.selectMedite(user.getName());
        if (salon.getJoueur().getUsername() == user.getName() && salon.getJoueur().getActionPossible() != null){
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/chakra", salon.getChakraSendAll());
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+user.getName(), salon.getJoueur());
        }else{
            Joueur joueur;
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/chakra", salon.getChakraSendAll());
            if (!salon.getJoueur().getUsername().equals(user.getName())){
                joueur = chakraService.getJoueur(user.getName());
                simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+joueur.getUsername(), joueur);
            }
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+salon.getJoueur().getUsername(), salon.getJoueur());
            joueur = chakraService.setActionPossible(user.getName());
            if(joueur.isAmoi()){
                System.out.println("je passe la au moins");
                System.out.println(joueur);
                simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+joueur.getUsername(), joueur);
            }
        }
    }

    @MessageMapping("/chakra/voirLui")
    public void voirLui(@Payload VoirLuiRequest voirLuiRequest, Principal user){
        ChakraSend salon = chakraService.voirLui(voirLuiRequest, user.getName());
        if (salon.getJoueur().getUsername() == user.getName() && salon.getJoueur().getActionPossible() != null){
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/chakra", salon.getChakraSendAll());
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+user.getName(), salon.getJoueur());
        }else{
            Joueur joueur;
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/chakra", salon.getChakraSendAll());
            if (!salon.getJoueur().getUsername().equals(user.getName())){
                joueur = chakraService.getJoueur(user.getName());
                simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+joueur.getUsername(), joueur);
            }
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+salon.getJoueur().getUsername(), salon.getJoueur());
            joueur = chakraService.setActionPossible(user.getName());
            if(joueur.isAmoi()){
                System.out.println("je passe la au moins");
                System.out.println(joueur);
                simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId()+"/"+joueur.getUsername(), joueur);
            }
        }
    }
}
