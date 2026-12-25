package com.example.document_vault_lab.infraestructure.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.document_vault_lab.domain.UserAdapter;
import com.example.document_vault_lab.infraestructure.persistence.UserRepository;

@Service
public class SecurityUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public SecurityUserDetailsService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return this.userRepository.findByUsername(username).map(UserAdapter::new).orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

}
