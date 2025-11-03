package com.springboot.dto;

import java.util.List;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter

public class NewProjectMemberList {
    @Valid
    private List<ProjectMemberDTO> members;
}
