package com.dvv.taskflow.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import com.dvv.taskflow.domain.TaskDefinition;

public interface TaskDefinitionRepository extends CrudRepository<TaskDefinition, Long> {

    Optional<TaskDefinition> findByType(String type);

    @Query("SELECT * FROM task_definition  ORDER BY created_at DESC")
    List<TaskDefinition> findByAllOrderByCreatedAtDesc();

}