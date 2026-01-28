package com.miniservicenow.incident_tracker.controller;

import com.miniservicenow.incident_tracker.model.Task;
import com.miniservicenow.incident_tracker.model.TaskStatus;
import com.miniservicenow.incident_tracker.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class TaskController {
    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String homeRedirect() {
        return "redirect:/tasks";
    }

    @GetMapping("/tasks")
    public String listTasks(
            @RequestParam Optional<TaskStatus> status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        // Sort newest first (by id). You can also sort by createdAt if you prefer.
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));

        Page<?> tasksPage = service.findTasks(status, pageable);

        model.addAttribute("tasksPage", tasksPage);
        model.addAttribute("tasks", tasksPage.getContent());
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("selectedStatus", status.orElse(null));
        model.addAttribute("page", page);
        model.addAttribute("size", size);

        return "tasks";
    }

    @GetMapping("/tasks/new")
    public String newTaskForm(Model model) {
        model.addAttribute("task", new Task());
        model.addAttribute("statuses", TaskStatus.values());
        return "task-form";
    }

    @PostMapping("/tasks")
    public String createTask(@Valid @ModelAttribute("task") Task task,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", TaskStatus.values());
            return "task-form";
        }
        service.save(task);
        return "redirect:/tasks";
    }

    @GetMapping("/tasks/{id}/edit")
    public String editTaskForm(@PathVariable Long id, Model model) {
        Task task = service.findByIdOrThrow(id);
        model.addAttribute("task", task);
        model.addAttribute("statuses", TaskStatus.values());
        return "task-edit";
    }

    @PostMapping("/tasks/{id}")
    public String updateTask(@PathVariable Long id,
                             @Valid @ModelAttribute("task") Task task,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", TaskStatus.values());
            return "task-edit";
        }

        // Ensure we update the right record
        Task existing = service.findByIdOrThrow(id);
        existing.setTitle(task.getTitle());
        existing.setDescription(task.getDescription());
        existing.setStatus(task.getStatus());

        service.save(existing);
        return "redirect:/tasks";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/tasks";
    }
}
