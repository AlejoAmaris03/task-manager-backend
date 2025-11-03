package com.springboot.wrapper;

import com.springboot.dto.UserDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class TaskOverviewWrapper {
    private String id;
    private String title;
    private String priority;
    private String status;
    private UserDTO assignee;
}
