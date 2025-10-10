package com.dvv.taskflow.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.dvv.taskflow.domain.TaskDefinition;

public interface TaskDefinitionRepository extends CrudRepository<TaskDefinition, Long> {

    Optional<TaskDefinition> findByType(String type);

    @Query("SELECT t FROM TaskDefinition t ORDER BY t.createdAt DESC")
    List<TaskDefinition> findByAllOrderByCreatedAtDesc();

}