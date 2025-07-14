package com.schedula.schedulaserver.user;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,String> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    @Transactional
    @Modifying
    @Query("UPDATE User u " +
            "SET u.active = TRUE WHERE u.email = :email ")
    void activateUserByEmail(@Param("email") String email);

    @Transactional
    @Modifying
    @Query("UPDATE User u " +
            "SET u.password = :password WHERE u.id = :id ")
    void updateUserPassword(@Param("id") Integer id, @Param("password") String password);
}
