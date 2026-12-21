package com.example.document_vault_lab.domain;

public class Document {

    private Long id;
    private String text;
    private String ownerUsername;

    public Document(Long id, String text, String ownerUsername) {
        this.id = id;
        this.text = text;
        this.ownerUsername = ownerUsername;
    }

    public Long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

}
