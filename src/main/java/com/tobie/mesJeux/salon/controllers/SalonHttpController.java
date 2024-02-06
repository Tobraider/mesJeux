package com.tobie.mesJeux.salon.controllers;

import java.util.Collections;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tobie.mesJeux.salon.models.ResponseId;
import com.tobie.mesJeux.salon.models.SalonSend;
import com.tobie.mesJeux.salon.services.SalonService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class SalonHttpController {

    private final SalonService salonService;

    @GetMapping("/createSalon")
    public ResponseEntity<Object> createSalon(){
        ResponseId response = salonService.createSalon();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/salon/{id}")
    public ResponseEntity<Object> getSalon(@PathVariable("id") String id){
        SalonSend response = salonService.getSalon(id);
        if (response == null){
            Map<String, String> errorResponse = Collections.singletonMap("error", "salon inexistant");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        return ResponseEntity.ok(response);
    }

}