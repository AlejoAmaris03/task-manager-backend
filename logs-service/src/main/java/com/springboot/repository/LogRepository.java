package com.springboot.repository;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import com.springboot.model.Log;

@Repository

public interface LogRepository extends MongoRepository<Log, String> {
    public List<Log> findAllByProjectIdOrderByTimeDesc(String projectId);
    public void deleteAllByProjectId(String projectId);
}
