package com.example.document_vault_lab.application.security;

import org.springframework.stereotype.Service;

import com.example.document_vault_lab.domain.Role;
import com.example.document_vault_lab.domain.User;
import com.example.document_vault_lab.domain.UserIdenitity;
import com.example.document_vault_lab.infraestructure.persistence.UserIdentityRepository;
import com.example.document_vault_lab.infraestructure.persistence.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class GoogleLoginService {

    private final UserIdentityRepository identityRepository;
    private final UserRepository userRepository;

    public GoogleLoginService(UserIdentityRepository identityRepository, UserRepository userRepository) {
        this.identityRepository = identityRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public User findOrCreate(String issuer, String subject, String email){
        return identityRepository.findByIssuerAndSubject(issuer, subject)
                .map(UserIdenitity::getUser)          // ya había entrado
                .orElseGet(() -> create(issuer, subject, email));
    }

    private User create(String issuer, String subject, String email){
        if (userRepository.existsByUsername(email)) {            // aún no vinculamos
            throw new IllegalStateException("Ya existe una cuenta con ese email");
        }
        User user = userRepository.save(new User(email, Role.ADMIN));     // sin contraseña
        identityRepository.save(new UserIdenitity(user, issuer, subject));
        return user;
    }
}
