package com.careers.valo.controllers.services;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.careers.valo.controllers.Repositories.UserRespository;
import com.careers.valo.controllers.models.UserModel;


@Service
public class UserService {

    private final UserRespository userRespository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRespository userRespository, PasswordEncoder passwordEncoder) {
        this.userRespository = userRespository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserModel registerUser(UserModel user) {


        if (userRespository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already in use");
        }
        if (userRespository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username already in use");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRespository.save(user);
        // Encode the password before saving the user
    }
    
}
