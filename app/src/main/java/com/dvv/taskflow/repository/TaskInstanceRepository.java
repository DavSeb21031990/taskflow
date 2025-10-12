package com.dvv.taskflow.repository;

import java.util.List;
import java.time.Instant;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import com.dvv.taskflow.domain.TaskInstance;
import com.dvv.taskflow.domain.TaskStatus;

public interface TaskInstanceRepository extends CrudRepository<TaskInstance, Long> {

    @Query("""
            SELECT *
            FROM task_instance
            WHERE status = :status
            ORDER BY priority, created_at ASC
            LIMIT :limit
            """)
    List<TaskInstance> findByStatusOrderByPriority(TaskStatus status, int limit);

    @Query("""
            SELECT *
            FROM task_instance
            WHERE scheduled_at IS NOT NULL AND scheduled_at <= :now
                AND status = 'PENDING'
            ORDER BY priority, scheduled_at ASC
            LIMIT :limit
            """)
    List<TaskInstance> findDueScheduled(Instant now, int limit);

    @Query("SELECT count(*) FROM task_instance WHERE status = :status")
    long countByStatus(TaskStatus status);

}