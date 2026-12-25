package com.example.document_vault_lab.application;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.document_vault_lab.domain.Document;

@Service
public class DocumentService {

    private final Map<Long, Document> documents = Map.of(
            1L, new Document(1L, "test1", "Ana"),
            2L, new Document(2L, "test2", "Bruno"),
            4L, new Document(4L, "test admin", "admin"));

    public List<Document> findByOwner(String username) {
        return documents.values().stream()
                .filter(document -> document.getOwnerUsername().equals(username))
                .toList();
    }

    public Document findById(Long id) {
        return documents.get(id);
    }
}
