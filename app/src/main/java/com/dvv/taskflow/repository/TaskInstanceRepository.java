package com.dvv.taskflow.repository;

import java.util.List;
import java.time.Instant;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.dvv.taskflow.domain.TaskInstance;
import com.dvv.taskflow.domain.TaskStatus;

public interface TaskInstanceRepository extends CrudRepository<TaskInstance, Long> {

    @Query("""
            SELECT t
            FROM TaskInstance t
            WHERE t.status = :status
            ORDER BY t.priority, t.createdAt ASC
            LIMIT :limit
            """)
    List<TaskInstance> findByStatusOrderByPriority(TaskStatus status, int limit);

    @Query("""
            SELECT t
            FROM TaskInstance t
            WHERE t.scheduledAt IS NOT NULL AND t.scheduledAt <= :now
                AND t.status = 'PENDING'
            ORDER BY t.priority, t.scheduledAt ASC
            LIMIT :limit
            """)
    List<TaskInstance> findDueScheduled(Instant now, int limit);

    @Query("SELECT count(*) FROM task_instance WHERE status = :status")
    long countByStatus(TaskStatus status);

}