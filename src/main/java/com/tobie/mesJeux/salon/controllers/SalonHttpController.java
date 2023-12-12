package com.tobie.mesJeux.salon.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tobie.mesJeux.salon.models.ResponseId;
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

    @GetMapping("/")
    public ResponseEntity<String> sayHello(){
        return ResponseEntity.ok("Hello from secured endpoint");
    }

}