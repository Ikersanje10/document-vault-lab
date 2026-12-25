package com.example.document_vault_lab.interfaces.rest;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.example.document_vault_lab.application.DocumentService;
import com.example.document_vault_lab.domain.Document;

@RestController
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/documents")
    public List<Document> getDocuments(Authentication authentication) {
        return documentService.findByOwner(authentication.getName());
    }

    @GetMapping("/documents/{id}")
    public ResponseEntity<Document> getDocumentById(@PathVariable Long id, Authentication authentication) {
        Document doc = documentService.findById(id);

        if (doc == null) {
            return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        }

        if (!doc.getOwnerUsername().equals(authentication.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(doc);
    }
}
