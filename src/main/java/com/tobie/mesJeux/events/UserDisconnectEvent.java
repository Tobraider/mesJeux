package com.tobie.mesJeux.events;

import org.springframework.context.ApplicationEvent;
// import org.springframework.stereotype.Component;

import com.tobie.mesJeux.models.User;

// @Component
public class UserDisconnectEvent extends ApplicationEvent{

    private final User user;

    public UserDisconnectEvent(Object source, User user){
        super(source);
        this.user = user;
    }

    public User getUser(){
        return user;
    }
}