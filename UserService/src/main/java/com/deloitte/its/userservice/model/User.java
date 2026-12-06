// filename: model/User.java
package com.deloitte.its.userservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * One ROW of the "user" table (matches the ERD).
 * Lombok's @Getter/@Setter generate getName(), setName() ... so we don't type them.
 */
@Entity
@Table(name = "user")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // MySQL AUTO_INCREMENT
    @Column(name = "user_id")
    private Integer userId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)              // no two users share an email
    private String email;

    @Column(nullable = false)
    private String password;                              // stores the BCrypt HASH only

    private String profile;                               // profile image path/URL (optional)

    @Enumerated(EnumType.ORDINAL)                         // saved as a number -> TINYINT
    @Column(nullable = false)
    private Role role;
}
