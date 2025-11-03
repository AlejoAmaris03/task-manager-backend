package com.springboot.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class UserToken {
    private String id;
    private String name;
    private String surname;
    private String email;
    private String role;
}
