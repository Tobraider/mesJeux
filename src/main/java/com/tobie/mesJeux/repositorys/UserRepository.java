package com.tobie.mesJeux.repositorys;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.tobie.mesJeux.models.User;

public interface  UserRepository extends MongoRepository<User, String>{

    User findBySessionId(String sessionId);

}
