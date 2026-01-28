package com.miniservicenow.incident_tracker.repository;


import com.miniservicenow.incident_tracker.model.Task;
import com.miniservicenow.incident_tracker.model.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findAllByStatus(TaskStatus status, Pageable pageable);
}
