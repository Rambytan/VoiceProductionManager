
package com.vpm.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ActorRequest {

    @NotBlank(message = "Имя актёра обязательно")
    @Size(max = 150, message = "Имя не должно превышать 150 символов")
    private String fullName;

    @Size(max = 30, message = "Телефон не должен превышать 30 символов")
    private String phone;

    @Email(message = "Некорректный формат электронной почты")
    @Size(max = 150, message = "Email не должен превышать 150 символов")
    private String email;

    private String notes;

    private boolean active = true;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
