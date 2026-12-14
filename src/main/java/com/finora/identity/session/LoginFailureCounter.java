package com.finora.identity.session;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "login_failure_counter")
public class LoginFailureCounter {

    @Id
    @Column(name = "email_normalized", nullable = false, length = 320)
    private String emailNormalized;

    @Column(name = "failure_count", nullable = false)
    private int failureCount;

    @Column(name = "window_started_at", nullable = false)
    private Instant windowStartedAt;

    protected LoginFailureCounter() {}

    static LoginFailureCounter start(String emailNormalized, Instant now) {
        LoginFailureCounter counter = new LoginFailureCounter();
        counter.emailNormalized = emailNormalized;
        counter.failureCount = 1;
        counter.windowStartedAt = now;
        return counter;
    }

    void increment() {
        failureCount++;
    }

    void resetWindow(Instant now) {
        failureCount = 1;
        windowStartedAt = now;
    }

    public String getEmailNormalized() {
        return emailNormalized;
    }

    public int getFailureCount() {
        return failureCount;
    }

    public Instant getWindowStartedAt() {
        return windowStartedAt;
    }
}