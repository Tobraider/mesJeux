package com.tobie.mesJeux.salon.controllers;

import java.security.Principal;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.tobie.mesJeux.salon.models.ChangeJoueurJoueRequest;
import com.tobie.mesJeux.salon.models.DecoToiRequest;
// import com.tobie.mesJeux.models.User;
import com.tobie.mesJeux.salon.models.SalonSend;
import com.tobie.mesJeux.salon.models.changeNombreJoueursRequest;
import com.tobie.mesJeux.salon.models.changeJeuRequest;

import com.tobie.mesJeux.salon.services.SalonService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class SalonWsController {

    private final SimpMessagingTemplate simpMessagingTemplate;
    private final SalonService salonService;

    @MessageMapping("/salon/refresh")
    public void refresh(@Payload String messageString, Principal principal){
        SalonSend salon = salonService.getSalonUser(principal.getName());
        System.out.println("je suis dans le message la");
        System.out.println(salon);
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId(), salon);
    }

    @MessageMapping("/salon/changeJoueurJoue")
    public void changeJoueurJoue(@Payload ChangeJoueurJoueRequest request, Principal principal){
        SalonSend salon = salonService.changeJoueurJoue(principal.getName(), request);
        System.out.println("salon avant envoie");
        System.out.println(salon);
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId(), salon);
    }

    @MessageMapping("/salon/changeNombreJoueurs")
    public void changeNombreJoueurs(@Payload changeNombreJoueursRequest request, Principal principal){
        SalonSend salon = salonService.changeNombreJoueurs(principal.getName(), request);
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId(), salon);
    }

    @MessageMapping("/salon/start")
    public void startGame (@Payload String request, Principal principal){
        System.out.println("je passe la");
        SalonSend salon = salonService.startGame(principal.getName());
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId(), salon);
    }

    @MessageMapping("/salon/seRecoSalon")
    public void seRecoSalon(@Payload String request, Principal user){
        System.out.println("/ws/games/salon/"+salonService.getSalonIdUser(user.getName())+"/"+user.getName());
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salonService.getSalonIdUser(user.getName())+"/"+user.getName(), new DecoToiRequest(salonService.reco(user.getName())));
    }

    @MessageMapping("/salon/changeJeu")
    public void changeJeu(@Payload changeJeuRequest request, Principal principal){
        SalonSend salon = salonService.changeJeu(principal.getName(), request);
        simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId(), salon);
    }

}
