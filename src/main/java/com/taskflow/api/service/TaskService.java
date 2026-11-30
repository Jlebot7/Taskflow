package com.taskflow.api.service;

import com.taskflow.api.model.Task;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {

    private final List<Task> tasks = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong();
    private final int maxTasks;

    public TaskService(@Value("${taskflow.max-tasks:50}") int maxTasks) {
        this.maxTasks = maxTasks;
        createTask("Configurar Spring Boot", "Inicializar Estructura de TaskFlow API");
        createTask("Estudiar IoC y Beans", "Comprender Inyección de Dependencias");
    }

    public List<Task> getAllTasks() {
        return tasks;
    }

    public Task createTask(String title, String description) {
        if (tasks.size() >= maxTasks) {
            throw new IllegalStateException("Lista de tareas llena");
        }
        Task task = new Task(title, description);
        task.setId(counter.incrementAndGet());
        task.setCreatedAt(LocalDateTime.now());
        tasks.add(task);
        return task;
    }

    public Task markAsCompleted(Long id) {
        Task task = tasks.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Tarea no encontrada con id: " + id));
        task.setCompleted(true);
        return task;
    }
}
