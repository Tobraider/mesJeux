package com.tobie.mesJeux.services;

import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.tobie.mesJeux.models.User;
import com.tobie.mesJeux.repositorys.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;

    public User saveUser(User user){
        user.setPassword(passwordEncoder().encode(user.getPassword()));
        repository.save(user);
        return user;
    }

    public String getSalonIdByUsername(String username){
        Optional<User> user = repository.findById(username);
        System.out.println("dans le get");
        System.out.println(user);
        if (user.isPresent()){
            System.out.println(user);
            return user.get().getSalonID();
        }
        throw new RuntimeException("User introuvable");
    }

    private BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    public void setSalonIdAndSessionIdByUsername(String idSalon, String sessionId, String username) {
        Optional<User> user = repository.findById(username);
        System.out.println("dans le set");
        System.out.println(user);
        if (user.isPresent()){
            user.get().setSalonID(idSalon);
            user.get().setSessionId(sessionId);
            repository.save(user.get());
            System.out.println(user);
            Optional<User> userDeux = repository.findById(username);
            System.out.println(userDeux);
        }else{
            throw new RuntimeException("User introuvable");
        }
    }

    public User getUserBySessionId(String sessionId){
        return repository.findBySessionId(sessionId);
    }

    public void disconnect(User user) {
        user.setSessionId("");
        repository.save(user);
    }
}
