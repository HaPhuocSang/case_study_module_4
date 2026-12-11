package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IAccountRepository extends JpaRepository<Account, String> {
    @Query("SELECT a FROM Account a JOIN FETCH a.role WHERE a.username = :username AND a.isDeleted = false")
    Optional<Account> findByUsername(String username);

    boolean existsByUsername(String username);
}
