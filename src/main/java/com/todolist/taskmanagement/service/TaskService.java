package com.todolist.taskmanagement.service;

import com.todolist.taskmanagement.model.Task;
import com.todolist.taskmanagement.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Servicio que contiene la lógica de negocio para la gestión de tareas
 */
@Service
@Transactional
public class TaskService {
    
    private final TaskRepository taskRepository;
    
    @Autowired
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }
    
    /**
     * Crea una nueva tarea
     */
    public Task createTask(Task task) {
        if (task.getName() == null || task.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la tarea es obligatorio");
        }
        
        // Validar fecha de vencimiento
        if (task.getDueDate() != null && task.getDueDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de vencimiento no puede ser anterior a hoy");
        }
        
        return taskRepository.save(task);
    }
    
    /**
     * Obtiene todas las tareas
     */
    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }
    
    /**
     * Obtiene una tarea por ID
     */
    @Transactional(readOnly = true)
    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }
    
    /**
     * Actualiza una tarea existente
     */
    public Task updateTask(Long id, Task taskDetails) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada con ID: " + id));
        
        // Validar fecha de vencimiento
        if (taskDetails.getDueDate() != null && taskDetails.getDueDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de vencimiento no puede ser anterior a hoy");
        }
        
        // Actualizar campos
        if (taskDetails.getName() != null && !taskDetails.getName().trim().isEmpty()) {
            existingTask.setName(taskDetails.getName());
        }
        
        if (taskDetails.getDescription() != null) {
            existingTask.setDescription(taskDetails.getDescription());
        }
        
        if (taskDetails.getDueDate() != null) {
            existingTask.setDueDate(taskDetails.getDueDate());
        }
        
        existingTask.setCompleted(taskDetails.isCompleted());
        
        return taskRepository.save(existingTask);
    }
    
    /**
     * Elimina una tarea
     */
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new RuntimeException("Tarea no encontrada con ID: " + id);
        }
        taskRepository.deleteById(id);
    }
    
    /**
     * Marca una tarea como completada
     */
    public Task markTaskAsCompleted(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada con ID: " + id));
        
        task.setCompleted(true);
        return taskRepository.save(task);
    }
    
    /**
     * Marca una tarea como no completada
     */
    public Task markTaskAsIncomplete(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada con ID: " + id));
        
        task.setCompleted(false);
        return taskRepository.save(task);
    }
    
    /**
     * Obtiene tareas por estado de completado
     */
    @Transactional(readOnly = true)
    public List<Task> getTasksByStatus(boolean completed) {
        return taskRepository.findByCompleted(completed);
    }
    
    /**
     * Obtiene tareas por nombre (búsqueda parcial)
     */
    @Transactional(readOnly = true)
    public List<Task> searchTasksByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return getAllTasks();
        }
        return taskRepository.findByNameContainingIgnoreCase(name.trim());
    }
    
    /**
     * Obtiene tareas por descripción (búsqueda parcial)
     */
    @Transactional(readOnly = true)
    public List<Task> searchTasksByDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            return getAllTasks();
        }
        return taskRepository.findByDescriptionContainingIgnoreCase(description.trim());
    }
    
    /**
     * Obtiene tareas que vencen en una fecha específica
     */
    @Transactional(readOnly = true)
    public List<Task> getTasksByDueDate(LocalDate dueDate) {
        return taskRepository.findByDueDate(dueDate);
    }
    
    /**
     * Obtiene tareas que vencen entre dos fechas
     */
    @Transactional(readOnly = true)
    public List<Task> getTasksByDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Las fechas de inicio y fin son obligatorias");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }
        return taskRepository.findByDueDateBetween(startDate, endDate);
    }
    
    /**
     * Obtiene tareas urgentes (que vencen hoy)
     */
    @Transactional(readOnly = true)
    public List<Task> getUrgentTasks() {
        return taskRepository.findUrgentTasks(LocalDate.now());
    }
    
    /**
     * Obtiene tareas vencidas
     */
    @Transactional(readOnly = true)
    public List<Task> getOverdueTasks() {
        return taskRepository.findOverdueTasks(LocalDate.now());
    }
    
    /**
     * Obtiene tareas ordenadas por prioridad
     */
    @Transactional(readOnly = true)
    public List<Task> getTasksByPriority() {
        return taskRepository.findTasksByPriority();
    }
    
    /**
     * Obtiene estadísticas de las tareas
     */
    @Transactional(readOnly = true)
    public TaskStatistics getTaskStatistics() {
        long totalTasks = taskRepository.count();
        long completedTasks = taskRepository.countByCompleted(true);
        long pendingTasks = taskRepository.countByCompleted(false);
        long overdueTasks = taskRepository.findOverdueTasks(LocalDate.now()).size();
        long urgentTasks = taskRepository.findUrgentTasks(LocalDate.now()).size();
        
        return new TaskStatistics(totalTasks, completedTasks, pendingTasks, overdueTasks, urgentTasks);
    }
    
    /**
     * Clase interna para estadísticas
     */
    public static class TaskStatistics {
        private final long totalTasks;
        private final long completedTasks;
        private final long pendingTasks;
        private final long overdueTasks;
        private final long urgentTasks;
        
        public TaskStatistics(long totalTasks, long completedTasks, long pendingTasks, 
                           long overdueTasks, long urgentTasks) {
            this.totalTasks = totalTasks;
            this.completedTasks = completedTasks;
            this.pendingTasks = pendingTasks;
            this.overdueTasks = overdueTasks;
            this.urgentTasks = urgentTasks;
        }
        
        // Getters
        public long getTotalTasks() { return totalTasks; }
        public long getCompletedTasks() { return completedTasks; }
        public long getPendingTasks() { return pendingTasks; }
        public long getOverdueTasks() { return overdueTasks; }
        public long getUrgentTasks() { return urgentTasks; }
        
        public double getCompletionRate() {
            return totalTasks > 0 ? (double) completedTasks / totalTasks * 100 : 0.0;
        }
    }
}
