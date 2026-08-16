package com.lalit.fintechlending.repository;

import com.lalit.fintechlending.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByPanNumber(String panNumber);

    boolean existsByEmail(String email);

    boolean existsByPanNumber(String panNumber);
}
