package com.example.demo.model;

import jakarta.persistence.*; //Jakarta Persistence API, only rule main work is in Hibernate
/*
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
*/

@Entity
@Table(name = "users")   // "user" PostgreSQL e reserved word, tai "users"
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //PostgreSQL er auto-increment column diye id banabe
    private Long id;

    private String name;
    private String email;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}