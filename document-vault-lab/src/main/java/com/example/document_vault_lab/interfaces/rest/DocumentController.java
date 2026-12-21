package com.example.document_vault_lab.interfaces.rest;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.example.document_vault_lab.domain.Document;

@RestController
@CrossOrigin
public class DocumentController {

    private final Map<Long, Document> documents;

    public DocumentController() {
        documents = new HashMap<>() {
            {
                put(1L, new Document(1L, "test1", "Ana"));
                put(2L, new Document(2L, "test2", "Bruno"));
            }
        };
    }

    @GetMapping("/documents/{id}")
    public ResponseEntity<Document> getDocumentById(@PathVariable Long id, Authentication authentication) {
        Document doc = documents.get(id);

        if (doc == null) {
            return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        }

        if (!doc.getOwnerUsername().equals(authentication.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(doc);
    }
}
