package com.tobie.mesJeux.controllers;

import org.springframework.context.ApplicationListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.tobie.mesJeux.events.UserDisconnectEvent;
import com.tobie.mesJeux.models.User;
import com.tobie.mesJeux.salon.models.SalonSend;
import com.tobie.mesJeux.salon.services.SalonService;
import com.tobie.mesJeux.services.UserService;

import lombok.AllArgsConstructor;

@Controller
@AllArgsConstructor
public class ApplicationEventListener implements ApplicationListener<UserDisconnectEvent> {

    private final SalonService salonService;
    private final UserService userService;
    private final SimpMessagingTemplate simpMessagingTemplate;

    @Override
    public void onApplicationEvent(UserDisconnectEvent event) {
        User user = event.getUser();
        userService.disconnect(user);
        SalonSend salon = salonService.disconnect(user.getUsername(), user.getSalonID());
        if(salon != null){
            simpMessagingTemplate.convertAndSend("/ws/games/salon/"+salon.getId(), salon);
        }
        System.out.println(salon);
    }

}
