package com.springboot.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.springboot.dto.NewTaskDTO;
import com.springboot.dto.ProjectStatisticsDTO;
import com.springboot.dto.TaskResponseDTO;
import com.springboot.feignClient.UserInterface;
import com.springboot.handler.ValidationException;
import com.springboot.model.Task;
import com.springboot.repository.TaskRepository;
import com.springboot.utils.PriorityEnum;
import com.springboot.utils.StatusEnum;
import com.springboot.wrapper.TaskOverviewWrapper;

@Service

public class TaskService {
    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserInterface userInterface;

    private String TITLE_ALREADY_EXISTS = "Title already exists. Try another one.";

    private Task getTaskEntity(NewTaskDTO task, String id) {
        return new Task(
            id, task.getTitle(), task.getDescription(), task.getPriority(), 
            task.getStatus(), task.getStartDate(), task.getEndDate(),
            task.getAssigneeId(), task.getProjectId());
    }

    private void validateDates(LocalDate starDate, LocalDate endDate) {
        if(starDate != null && endDate != null && starDate.isAfter(endDate))
            throw new ValidationException("Start date must be less than End date", HttpStatus.BAD_REQUEST);
    }

    public Task getTaskById(String id) {
        return taskRepository
            .findById(id)
            .orElseThrow(() -> new ValidationException("Task not found.", HttpStatus.NOT_FOUND));
    }

    public ProjectStatisticsDTO getStatistics(String id) {
        List<Task> tasks = taskRepository.findAllByProjectId(id);
        Integer totalTasks = tasks.size();
        Integer tasksToDo = 0, tasksInProgress = 0, tasksCompleted = 0;
        Integer priorityLow = 0, priorityMedium = 0, priorityHigh = 0;

        for(Task task : tasks) {
           if(task.getStatus() == 1) tasksToDo++;
           if(task.getStatus() == 2) tasksInProgress++;
           if(task.getStatus() == 3) tasksCompleted++;

           if(task.getPriority() == 1) priorityLow++;
           if(task.getPriority() == 2) priorityMedium++;
           if(task.getPriority() == 3) priorityHigh++;
        }

        return new ProjectStatisticsDTO(
            id, totalTasks, tasksToDo, 
            tasksInProgress, tasksCompleted, 
            priorityLow, priorityMedium, priorityHigh);
    }

    public List<TaskOverviewWrapper> getTasksOverviews(String projectId) {
        List<Task> tasks = taskRepository.findAllByProjectId(projectId);

        return tasks
            .stream()
            .map(t -> new TaskOverviewWrapper(
                t.getId(), 
                t.getTitle(), 
                PriorityEnum.values()[t.getPriority() - 1].toString(), 
                StatusEnum.values()[t.getStatus() - 1].toString(),
                userInterface.getUserById(t.getAssigneeId()).getBody())
            )
            .collect(Collectors.toList());
    }

    public TaskResponseDTO saveTask(NewTaskDTO task) {
        taskRepository
            .findTaskByProjectIdAndTitle(task.getProjectId(), task.getTitle())
            .ifPresent(_ -> {
                throw new ValidationException(TITLE_ALREADY_EXISTS, HttpStatus.BAD_REQUEST);
            });

        validateDates(task.getStartDate(), task.getEndDate());

        taskRepository.save(getTaskEntity(task, UUID.randomUUID().toString()));
            
        return new TaskResponseDTO("Task saved successfully.");
    }

    public TaskResponseDTO updateTask(String id, NewTaskDTO task) {
        Task taskRetrieved = getTaskById(id);

        taskRepository
            .findTaskByProjectIdAndTitleExcludingOneById(id, task.getProjectId(), task.getTitle())
            .ifPresent(_ -> {
                throw new ValidationException(TITLE_ALREADY_EXISTS, HttpStatus.BAD_REQUEST);
            });

        validateDates(task.getStartDate(), task.getEndDate());

        taskRetrieved.setTitle(task.getTitle());
        taskRetrieved.setDescription(task.getDescription());
        taskRetrieved.setPriority(task.getPriority());
        taskRetrieved.setStatus(task.getStatus());
        taskRetrieved.setStartDate(task.getStartDate());
        taskRetrieved.setEndDate(task.getEndDate());
        taskRetrieved.setAssigneeId(task.getAssigneeId());

        taskRepository.save(taskRetrieved);

        return new TaskResponseDTO("Task updated successfully.");
    }

    public TaskResponseDTO updateStatus(String id, Integer status) {
        if(status < 1 || status > 3)
            throw new ValidationException("Status not valid.", HttpStatus.BAD_REQUEST);

        Task task = taskRepository
            .findById(id)
            .orElseThrow(() -> new ValidationException("Task not found.", HttpStatus.NOT_FOUND));

        task.setStatus(status);
        taskRepository.save(task);

        return new TaskResponseDTO("Status updated successfully.");
    }

    public TaskResponseDTO deleteTask(String id) {
        taskRepository.deleteById(id);
        return new TaskResponseDTO("Task deleted successfully.");
    }

    @Transactional
    public TaskResponseDTO deleteTasksByProjectId(String projectId) {
        taskRepository.deleteAllByProjectId(projectId);
        return new TaskResponseDTO("Tasks deleted successfully.");
    }
}
