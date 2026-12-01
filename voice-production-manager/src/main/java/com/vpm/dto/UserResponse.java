
package com.vpm.dto;

import com.vpm.entity.Role;

import java.time.LocalDateTime;

public class UserResponse {

    private Long id;
    private String username;
    private Role role;
    private boolean active;
    private LocalDateTime createdAt;

    public UserResponse(Long id, String username, Role role,
                        boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
