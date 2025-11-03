package com.springboot.dto;

import com.springboot.utils.RoleEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class UserTokenDTO {
    private String id;
    private String name;
    private String surname;
    private String email;
    private RoleEnum role;
}
