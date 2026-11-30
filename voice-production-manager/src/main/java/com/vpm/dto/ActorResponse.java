
package com.vpm.dto;

import java.time.LocalDateTime;

public class ActorResponse {

    private Long id;
    private String fullName;
    private String phone;
    private String email;
    private String notes;
    private boolean active;
    private LocalDateTime createdAt;

    public ActorResponse(Long id, String fullName, String phone,
                         String email, String notes, boolean active,
                         LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.notes = notes;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getNotes() {
        return notes;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
