package com.springboot.wrapper;

import java.util.List;
import com.springboot.model.Project;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class ProjectDetailsWrapper {
    private Project project;
    private List<String> ownersIds;
}
