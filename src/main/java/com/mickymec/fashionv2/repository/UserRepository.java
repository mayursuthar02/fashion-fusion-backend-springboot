package com.mickymec.fashionv2.repository;

import com.mickymec.fashionv2.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository
        extends MongoRepository<User,String> {

    Optional<User> findByEmail(String email);
}
