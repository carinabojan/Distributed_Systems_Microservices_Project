package com.example.demo.dto;

import com.example.demo.entity.Role;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;
import java.util.UUID;

@Setter
@Getter
public class UserDTO {
    private  Role role;
    private UUID id;
    private String username;
    private String email;
    private Integer age;

    public UserDTO(UUID id, String username, String email, Role role, Integer age) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.age = age;
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserDTO that = (UserDTO) o;
        return Objects.equals(email, that.email) && Objects.equals(username, that.username);
    }
    @Override public int hashCode() { return Objects.hash(username, email); }

}