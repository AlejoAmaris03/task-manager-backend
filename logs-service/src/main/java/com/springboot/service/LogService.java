package com.springboot.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.springboot.dto.LogResponseDTO;
import com.springboot.dto.NewLogDTO;
import com.springboot.model.Log;
import com.springboot.repository.LogRepository;

@Service

public class LogService {
    @Autowired
    private LogRepository logRepository;

    public List<Log> getLogsByProjectId(String projectId) {
        return logRepository.findAllByProjectIdOrderByTimeDesc(projectId);
    }

    public LogResponseDTO saveLog(NewLogDTO log) {
        logRepository.save(new Log(
            UUID.randomUUID().toString(), 
            log.getProjectId(),
            log.getUser(), 
            log.getAction(), 
            LocalDateTime.now())
        );

        return new LogResponseDTO("Log saved successfully.");
    }

    public LogResponseDTO deleteLogsByProjectId(String projectId) {
        logRepository.deleteAllByProjectId(projectId);
        return new LogResponseDTO("Logs deleted successfully.");
    }
}
