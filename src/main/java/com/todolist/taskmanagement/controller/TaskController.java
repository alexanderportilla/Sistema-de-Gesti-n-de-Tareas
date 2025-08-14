package com.todolist.taskmanagement.controller;

import com.todolist.taskmanagement.model.Task;
import com.todolist.taskmanagement.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Controlador REST para la gestión de tareas
 */
@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Task Management", description = "API para la gestión de tareas")
@CrossOrigin(origins = "*")
public class TaskController {
    
    private final TaskService taskService;
    
    @Autowired
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }
    
    /**
     * Crea una nueva tarea
     */
    @PostMapping
    @Operation(summary = "Crear una nueva tarea", description = "Crea una nueva tarea en el sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Tarea creada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<Task> createTask(@Valid @RequestBody Task task) {
        try {
            Task createdTask = taskService.createTask(task);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Obtiene todas las tareas
     */
    @GetMapping
    @Operation(summary = "Obtener todas las tareas", description = "Retorna una lista de todas las tareas del sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de tareas obtenida exitosamente"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<List<Task>> getAllTasks() {
        List<Task> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(tasks);
    }
    
    /**
     * Obtiene una tarea por ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener tarea por ID", description = "Retorna una tarea específica por su ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tarea encontrada"),
        @ApiResponse(responseCode = "404", description = "Tarea no encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<Task> getTaskById(
            @Parameter(description = "ID de la tarea") @PathVariable Long id) {
        Optional<Task> task = taskService.getTaskById(id);
        return task.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Actualiza una tarea existente
     */
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una tarea", description = "Actualiza una tarea existente por su ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tarea actualizada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "404", description = "Tarea no encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<Task> updateTask(
            @Parameter(description = "ID de la tarea") @PathVariable Long id,
            @Valid @RequestBody Task taskDetails) {
        try {
            Task updatedTask = taskService.updateTask(id, taskDetails);
            return ResponseEntity.ok(updatedTask);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Elimina una tarea
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una tarea", description = "Elimina una tarea por su ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Tarea eliminada exitosamente"),
        @ApiResponse(responseCode = "404", description = "Tarea no encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<Void> deleteTask(
            @Parameter(description = "ID de la tarea") @PathVariable Long id) {
        try {
            taskService.deleteTask(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Marca una tarea como completada
     */
    @PatchMapping("/{id}/complete")
    @Operation(summary = "Marcar tarea como completada", description = "Marca una tarea como completada")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tarea marcada como completada"),
        @ApiResponse(responseCode = "404", description = "Tarea no encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<Task> markTaskAsCompleted(
            @Parameter(description = "ID de la tarea") @PathVariable Long id) {
        try {
            Task completedTask = taskService.markTaskAsCompleted(id);
            return ResponseEntity.ok(completedTask);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Marca una tarea como no completada
     */
    @PatchMapping("/{id}/incomplete")
    @Operation(summary = "Marcar tarea como no completada", description = "Marca una tarea como no completada")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tarea marcada como no completada"),
        @ApiResponse(responseCode = "404", description = "Tarea no encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<Task> markTaskAsIncomplete(
            @Parameter(description = "ID de la tarea") @PathVariable Long id) {
        try {
            Task incompleteTask = taskService.markTaskAsIncomplete(id);
            return ResponseEntity.ok(incompleteTask);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Obtiene tareas por estado
     */
    @GetMapping("/status/{completed}")
    @Operation(summary = "Obtener tareas por estado", description = "Obtiene tareas filtradas por estado de completado")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de tareas obtenida"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<List<Task>> getTasksByStatus(
            @Parameter(description = "Estado de completado (true/false)") @PathVariable boolean completed) {
        List<Task> tasks = taskService.getTasksByStatus(completed);
        return ResponseEntity.ok(tasks);
    }
    
    /**
     * Busca tareas por nombre
     */
    @GetMapping("/search/name")
    @Operation(summary = "Buscar tareas por nombre", description = "Busca tareas que contengan el nombre especificado")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de tareas encontradas"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<List<Task>> searchTasksByName(
            @Parameter(description = "Nombre a buscar") @RequestParam String name) {
        List<Task> tasks = taskService.searchTasksByName(name);
        return ResponseEntity.ok(tasks);
    }
    
    /**
     * Busca tareas por descripción
     */
    @GetMapping("/search/description")
    @Operation(summary = "Buscar tareas por descripción", description = "Busca tareas que contengan la descripción especificada")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de tareas encontradas"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<List<Task>> searchTasksByDescription(
            @Parameter(description = "Descripción a buscar") @RequestParam String description) {
        List<Task> tasks = taskService.searchTasksByDescription(description);
        return ResponseEntity.ok(tasks);
    }
    
    /**
     * Obtiene tareas por fecha de vencimiento
     */
    @GetMapping("/due-date")
    @Operation(summary = "Obtener tareas por fecha de vencimiento", description = "Obtiene tareas que vencen en una fecha específica")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de tareas obtenida"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<List<Task>> getTasksByDueDate(
            @Parameter(description = "Fecha de vencimiento (yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate) {
        List<Task> tasks = taskService.getTasksByDueDate(dueDate);
        return ResponseEntity.ok(tasks);
    }
    
    /**
     * Obtiene tareas por rango de fechas
     */
    @GetMapping("/date-range")
    @Operation(summary = "Obtener tareas por rango de fechas", description = "Obtiene tareas que vencen entre dos fechas")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de tareas obtenida"),
        @ApiResponse(responseCode = "400", description = "Rango de fechas inválido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<List<Task>> getTasksByDateRange(
            @Parameter(description = "Fecha de inicio (yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Fecha de fin (yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            List<Task> tasks = taskService.getTasksByDateRange(startDate, endDate);
            return ResponseEntity.ok(tasks);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Obtiene tareas urgentes
     */
    @GetMapping("/urgent")
    @Operation(summary = "Obtener tareas urgentes", description = "Obtiene tareas que vencen hoy y no están completadas")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de tareas urgentes"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<List<Task>> getUrgentTasks() {
        List<Task> tasks = taskService.getUrgentTasks();
        return ResponseEntity.ok(tasks);
    }
    
    /**
     * Obtiene tareas vencidas
     */
    @GetMapping("/overdue")
    @Operation(summary = "Obtener tareas vencidas", description = "Obtiene tareas que vencen antes de hoy y no están completadas")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de tareas vencidas"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<List<Task>> getOverdueTasks() {
        List<Task> tasks = taskService.getOverdueTasks();
        return ResponseEntity.ok(tasks);
    }
    
    /**
     * Obtiene tareas ordenadas por prioridad
     */
    @GetMapping("/priority")
    @Operation(summary = "Obtener tareas por prioridad", description = "Obtiene tareas ordenadas por prioridad basada en fecha de vencimiento")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de tareas ordenadas por prioridad"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<List<Task>> getTasksByPriority() {
        List<Task> tasks = taskService.getTasksByPriority();
        return ResponseEntity.ok(tasks);
    }
    
    /**
     * Obtiene estadísticas de las tareas
     */
    @GetMapping("/statistics")
    @Operation(summary = "Obtener estadísticas", description = "Obtiene estadísticas generales de las tareas")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estadísticas obtenidas"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<TaskService.TaskStatistics> getTaskStatistics() {
        TaskService.TaskStatistics statistics = taskService.getTaskStatistics();
        return ResponseEntity.ok(statistics);
    }
}
