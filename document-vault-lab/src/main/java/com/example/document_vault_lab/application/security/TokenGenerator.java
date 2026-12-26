package com.example.document_vault_lab.application.security;

import java.util.List;

public interface TokenGenerator {

    String generate(String username, List<String> roles);
}
