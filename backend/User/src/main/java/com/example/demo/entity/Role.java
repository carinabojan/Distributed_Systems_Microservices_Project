package com.example.demo.entity;

public enum Role {
    CLIENT,
    ADMIN;

    public String toUpper() {
        return this.toString().toUpperCase();
    }
}