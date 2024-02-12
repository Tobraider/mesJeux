package com.tobie.mesJeux.services;

import java.util.Collections;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tobie.mesJeux.configuration.JwtService;
import com.tobie.mesJeux.models.AuthenticationRequest;
import com.tobie.mesJeux.models.AuthenticationRequestSalon;
import com.tobie.mesJeux.models.AuthenticationResponse;
import com.tobie.mesJeux.models.DisconnectRequest;
import com.tobie.mesJeux.models.Role;
import com.tobie.mesJeux.models.TokenByTwoTokenRequest;
import com.tobie.mesJeux.models.User;
import com.tobie.mesJeux.repositorys.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    
    public AuthenticationResponse register(AuthenticationRequest request) {
        if(repository.existsById(request.getUsername())){
            return null;
        }
        var user = User.builder()
            .username(request.getUsername())
            .password(passwordEncoder.encode(request.getPassword()))
            .chakra_profile(Collections.emptyMap())
            .role(Role.User)
            .sessionId("")
            .salonID("")
            .build();
        repository.save(user);
        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
            .token(jwtToken)
            .username(user.getUsername())
            .chakra_profile(user.getChakra_profile())
            .build();
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        var user = repository.findById(request.getUsername()).orElseThrow();
        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
            .token(jwtToken)
            .username(user.getUsername())
            .chakra_profile(user.getChakra_profile())
            .build();
    }

    public String createTokenSalon(AuthenticationRequestSalon request) {
        User user = repository.findById(request.getUsername()).orElseThrow();
        System.out.println(request);
        return jwtService.generateTokenSalon(user, request.getSalonID());
    }

    public String createTokenByTwoToken(TokenByTwoTokenRequest request) {
        User user = repository.findById(jwtService.extractUsername(request.getTokenSalon())).orElseThrow();
        return jwtService.generateTokenByTwoToken(request.getTokenUser(), request.getTokenSalon(), user);
    }

	public void disconnect(DisconnectRequest disconnectRequest) {
		jwtService.disconnect(disconnectRequest.getUsername(), disconnectRequest.getToken());
	}

}
