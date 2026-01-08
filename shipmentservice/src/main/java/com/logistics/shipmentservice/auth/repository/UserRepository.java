package com.logistics.shipmentservice.auth.repository;
import java.util.*;
import com.logistics.shipmentservice.auth.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,UUID> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
