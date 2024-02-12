package com.tobie.mesJeux.controllers;

import java.util.Collections;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tobie.mesJeux.models.AuthenticationRequest;
import com.tobie.mesJeux.models.AuthenticationRequestSalon;
import com.tobie.mesJeux.models.AuthenticationResponse;
import com.tobie.mesJeux.models.DisconnectRequest;
import com.tobie.mesJeux.models.TokenByTwoTokenRequest;
import com.tobie.mesJeux.services.AuthenticationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class ApplicationController {

    private final AuthenticationService service;

    @PostMapping("/signup")
    public ResponseEntity<Object> register(@RequestBody AuthenticationRequest request){
        AuthenticationResponse response = service.register(request);
        if (response == null){
            Map<String, String> errorResponse = Collections.singletonMap("error", "username deja pris");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Object> authenticate(@RequestBody AuthenticationRequest request){
        return ResponseEntity.ok(service.authenticate(request));
    }

    @PostMapping("/tokenSalon")
    public ResponseEntity<Object> tokenSalon(@RequestBody AuthenticationRequestSalon request){
        String token = service.createTokenSalon(request);
        if (token == null){
            Map<String, String> errorResponse = Collections.singletonMap("error", "pas present dans ce salon");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        Map<String, String> response = Collections.singletonMap("token", token);
        System.out.println(token);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/tokenByTwoToken")
    public ResponseEntity<Object> tokenByTwoToken(@RequestBody TokenByTwoTokenRequest request){
        System.out.println("JE PASSE PTN");
        String token = service.createTokenByTwoToken(request);
        System.out.println("JE PASSE PTN 1");
        if (token == null){
            Map<String, String> errorResponse = Collections.singletonMap("error", "pas present dans ce salon");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        Map<String, String> response = Collections.singletonMap("token", token);
        System.out.println(token);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/disconnect")
    public ResponseEntity<String> disconnect(@RequestBody DisconnectRequest disconnectRequest){
        System.out.println("je passe la au moins");
        service.disconnect(disconnectRequest);
        return ResponseEntity.ok("");
    }

    @GetMapping("/")
    public ResponseEntity<String> checkConnect(){
        return ResponseEntity.ok("");
    }

}
