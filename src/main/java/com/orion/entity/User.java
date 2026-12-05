/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 *
 * @author Aksara
 */
@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user")
    private Integer id;

    @Column(unique = true, nullable = false, length = 25)
    private String username;

    @Column(nullable = false, length = 25)
    private String password;

    @Column(name = "name", nullable = false, length = 25)
    private String nama;
}

