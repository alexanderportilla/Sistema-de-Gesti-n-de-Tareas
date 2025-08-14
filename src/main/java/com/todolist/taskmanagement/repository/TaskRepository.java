package com.todolist.taskmanagement.repository;

import com.todolist.taskmanagement.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repositorio para operaciones de base de datos relacionadas con las tareas
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    /**
     * Busca tareas por estado de completado
     */
    List<Task> findByCompleted(boolean completed);
    
    /**
     * Busca tareas por nombre (búsqueda parcial, case-insensitive)
     */
    List<Task> findByNameContainingIgnoreCase(String name);
    
    /**
     * Busca tareas que vencen en una fecha específica
     */
    List<Task> findByDueDate(LocalDate dueDate);
    
    /**
     * Busca tareas que vencen antes de una fecha específica
     */
    List<Task> findByDueDateBefore(LocalDate date);
    
    /**
     * Busca tareas que vencen después de una fecha específica
     */
    List<Task> findByDueDateAfter(LocalDate date);
    
    /**
     * Busca tareas que vencen entre dos fechas
     */
    List<Task> findByDueDateBetween(LocalDate startDate, LocalDate endDate);
    
    /**
     * Busca tareas por descripción (búsqueda parcial, case-insensitive)
     */
    List<Task> findByDescriptionContainingIgnoreCase(String description);
    
    /**
     * Cuenta tareas por estado de completado
     */
    long countByCompleted(boolean completed);
    
    /**
     * Busca tareas urgentes (que vencen hoy y no están completadas)
     */
    @Query("SELECT t FROM Task t WHERE t.dueDate = :today AND t.completed = false")
    List<Task> findUrgentTasks(@Param("today") LocalDate today);
    
    /**
     * Busca tareas vencidas (que vencen antes de hoy y no están completadas)
     */
    @Query("SELECT t FROM Task t WHERE t.dueDate < :today AND t.completed = false")
    List<Task> findOverdueTasks(@Param("today") LocalDate today);
    
    /**
     * Busca tareas por prioridad (basada en fecha de vencimiento)
     */
    @Query("SELECT t FROM Task t WHERE t.completed = false ORDER BY " +
           "CASE WHEN t.dueDate IS NULL THEN 1 ELSE 0 END, " +
           "t.dueDate ASC")
    List<Task> findTasksByPriority();
}
