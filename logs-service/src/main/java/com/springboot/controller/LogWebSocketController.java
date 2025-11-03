package com.springboot.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import com.springboot.dto.LogResponseDTO;
import com.springboot.dto.NewLogDTO;
import com.springboot.model.Log;
import com.springboot.service.LogService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j

public class LogWebSocketController {
    @Autowired
    public LogService logsService;

    @MessageMapping("/projects/{projectId}")
    @SendTo("/topic/logs")
    public List<Log> getLogsByProjectId(@DestinationVariable String projectId) {
        return logsService.getLogsByProjectId(projectId);
    }

    @MessageMapping("/save")
    @SendTo("/topic/logs")
    public List<Log> saveLog(@Valid @Payload NewLogDTO newLog) {
        log.info("New log action: {}", newLog.getAction());

        LogResponseDTO _ = logsService.saveLog(newLog);
        return logsService.getLogsByProjectId(newLog.getProjectId());
    }
}
