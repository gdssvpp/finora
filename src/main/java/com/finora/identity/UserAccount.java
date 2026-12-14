package com.finora.identity;

import com.finora.shared.persistence.CalendarDateConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "app_user")
public class UserAccount {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "email", nullable = false, length = 320)
    private String email;

    @Column(name = "email_normalized", nullable = false, length = 320, unique = true)
    private String emailNormalized;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Convert(converter = CalendarDateConverter.class)
    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan_code", nullable = false, length = 16)
    private UserPlan planCode = UserPlan.FREE;

    protected UserAccount() {}

    static UserAccount createNew(
            String name, String email, String emailNormalized, String passwordHash, LocalDate birthDate, Instant now) {
        UserAccount user = new UserAccount();
        user.id = UUID.randomUUID();
        user.name = name;
        user.email = email;
        user.emailNormalized = emailNormalized;
        user.passwordHash = passwordHash;
        user.birthDate = birthDate;
        user.createdAt = now;
        user.updatedAt = now;
        user.planCode = UserPlan.FREE;
        return user;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getEmailNormalized() {
        return emailNormalized;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public UserPlan getPlanCode() {
        return planCode;
    }

    void updateProfile(String name, String email, String emailNormalized, LocalDate birthDate, Instant now) {
        this.name = name;
        this.email = email;
        this.emailNormalized = emailNormalized;
        this.birthDate = birthDate;
        this.updatedAt = now;
    }

    void updatePasswordHash(String passwordHash, Instant now) {
        this.passwordHash = passwordHash;
        this.updatedAt = now;
    }
}