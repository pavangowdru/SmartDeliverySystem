package com.systemdesign;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
//import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users") // Changed from "user" to "users" to avoid reserved keyword
@AllArgsConstructor
@NoArgsConstructor
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty("username")
    //@NotBlank(message = "Name cannot be empty")
    private String username;
    
    @JsonProperty("password")
    //@NotBlank(message = "Password cannot be empty")
    private String password;
    
    @JsonProperty("role")
    private String role;
}
