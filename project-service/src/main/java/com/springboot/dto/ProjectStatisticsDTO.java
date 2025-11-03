package com.springboot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class ProjectStatisticsDTO {
    private String id;
    private Integer totalTasks;
    private Integer tasksToDo;
    private Integer tasksInProgress;
    private Integer tasksCompleted;
    private Integer priorityLow;
    private Integer priorityMedium;
    private Integer priorityHigh;
    private Integer members;
}
