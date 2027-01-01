package com.careers.valo.controllers.Repositories;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.careers.valo.controllers.models.UserModel;

@Repository
public interface UserRespository extends JpaRepository<UserModel, Long> {

    Optional<UserModel> findByEmail(String email);

    boolean existsByEmail(String email);
    
    boolean existsByUsername(String username);

    Optional<UserModel> findByUsername(String username);



    
}
    