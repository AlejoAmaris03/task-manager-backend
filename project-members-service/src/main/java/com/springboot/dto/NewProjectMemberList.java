package com.springboot.dto;

import java.util.List;
import jakarta.validation.Valid;
import lombok.Getter;

@Getter

public class NewProjectMemberList {
    @Valid
    private List<NewProjectMembersDTO> members;
}
