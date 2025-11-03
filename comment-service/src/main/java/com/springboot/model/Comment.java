package com.springboot.model;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.springboot.dto.UserDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document
@Data
@AllArgsConstructor
@NoArgsConstructor

public class Comment {
    @Id
    private String id;

    private String projectId;
    private String taskId;
    private UserDTO user;
    private String comment;
    private LocalDateTime time;
}
