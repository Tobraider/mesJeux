package com.tobie.mesJeux.controllers;

import java.util.Collections;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tobie.mesJeux.models.AuthenticationRequest;
import com.tobie.mesJeux.models.AuthenticationResponse;
import com.tobie.mesJeux.services.AuthenticationService;

// import com.tobie.mesJeux.models.User;
// import com.tobie.mesJeux.services.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class ApplicationController {

    // private final UserService userService;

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

    // @PostMapping("/signup")
    // public String setUser(@RequestBody User newUser){
    //     System.out.println(newUser);
    //     User user = userService.saveUser(newUser);
    //     return "";
    // }

}
