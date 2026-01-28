package com.miniservicenow.incident_tracker.service;

import com.miniservicenow.incident_tracker.model.Task;
import com.miniservicenow.incident_tracker.model.TaskStatus;
import com.miniservicenow.incident_tracker.repository.TaskRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {
    private final TaskRepository repo;

    public TaskService(TaskRepository repo) {
        this.repo = repo;
    }

    public List<Task> findAll() {
        return repo.findAll()
                .stream()
                .sorted((a, b) -> Long.compare(b.getId(), a.getId()))
                .toList();
    }

    public Page<Task> findTasks(Optional<TaskStatus> status, Pageable pageable) {
        return status.map(s -> repo.findAllByStatus(s, pageable))
                .orElseGet(() -> repo.findAll(pageable));
    }

    public Task findByIdOrThrow(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
    }

    public Task save(Task task) {
        return repo.save(task);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}
