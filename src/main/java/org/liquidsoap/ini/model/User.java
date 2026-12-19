package org.liquidsoap.ini.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

    @Entity
    @Table(
            name = "users",
            uniqueConstraints = {
                    @UniqueConstraint(name = "uk_users_email", columnNames = "email"),
                    @UniqueConstraint(name = "uk_users_google_subject", columnNames = "google_subject")
            }
    )
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class User {

        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        private java.util.UUID id;

        @Column(nullable = false, length = 100)
        private String firstName;

        @Column(nullable = false, length = 100)
        private String lastName;

        @Column(nullable = false, length = 150)
        private String email;

        @Column(length = 20)
        private String phone;

        @Column(name = "password_hash")
        private String passwordHash;

        @Column(name = "google_subject", length = 255)
        private String googleSubject;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false, length = 20)
        private AuthProvider authProvider;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false, length = 20)
        @Builder.Default
        private Role role = Role.CUSTOMER;

        @Column(nullable = false)
        @Builder.Default
        private boolean isActive = true;

        @Column(nullable = false, updatable = false)
        private Instant createdAt;

        @Column(nullable = false)
        private Instant updatedAt;

        @PrePersist
        void onCreate() {
            Instant now = Instant.now();
            this.createdAt = now;
            this.updatedAt = now;
        }

        @PreUpdate
        void onUpdate() {
            this.updatedAt = Instant.now();
        }
    }

