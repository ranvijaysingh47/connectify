package com.connectifyapp.connectifyapp_backend.repository;

import com.connectifyapp.connectifyapp_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Boolean existsByEmail(String email);

    @Query("SELECT u FROM User u  WHERE u.email = :email")
    Optional<User> findByEmailWithCards(@Param("email") String email);

    Optional<User> findByIdAndIsActiveTrue(Long id);

//    @Query(value = "SELECT COUNT(*) FROM digital_cards.users WHERE is_active = true", nativeQuery = true)
//    Long countActiveUsers();

    Long countByIsActiveTrue();
}


