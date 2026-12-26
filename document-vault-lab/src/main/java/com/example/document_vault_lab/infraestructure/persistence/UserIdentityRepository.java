package com.example.document_vault_lab.infraestructure.persistence;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.document_vault_lab.domain.UserIdenitity;

@Repository
public interface UserIdentityRepository extends JpaRepository<UserIdenitity, Long>{
    Optional<UserIdenitity> findByIssuerAndSubject(String issuer, String subject);

}
