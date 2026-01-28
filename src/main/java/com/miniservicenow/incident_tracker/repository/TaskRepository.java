package com.miniservicenow.incident_tracker.repository;

import com.miniservicenow.incident_tracker.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
}
