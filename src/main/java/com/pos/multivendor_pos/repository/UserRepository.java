package com.pos.multivendor_pos.repository;

import com.pos.multivendor_pos.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository
        extends JpaRepository<User,Integer> {

    User findByUsername(String username);

    User findByUsernameAndPassword(
            String username,
            String password
    );

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}