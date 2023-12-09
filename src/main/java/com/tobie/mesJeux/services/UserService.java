package com.tobie.mesJeux.services;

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

    private BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
