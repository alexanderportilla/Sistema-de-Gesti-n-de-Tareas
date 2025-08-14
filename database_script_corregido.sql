-- =====================================================
-- SCRIPT COMPLETO PARA BASE DE DATOS - CORREGIDO
-- SISTEMA DE GESTIÓN DE TAREAS
-- Compatible con MySQL 8.0+
-- =====================================================

-- Crear la base de datos
CREATE DATABASE IF NOT EXISTS sistema_gestion_tareas
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- Usar la base de datos
USE sistema_gestion_tareas;

-- Crear la tabla de tareas
CREATE TABLE IF NOT EXISTS tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identificador único de la tarea',
    name VARCHAR(100) NOT NULL COMMENT 'Nombre de la tarea (obligatorio)',
    description TEXT COMMENT 'Descripción detallada de la tarea (opcional)',
    due_date DATE COMMENT 'Fecha de vencimiento de la tarea',
    completed BOOLEAN DEFAULT FALSE COMMENT 'Estado de completado (false = pendiente, true = completada)',
    created_at DATE NOT NULL DEFAULT (CURDATE()) COMMENT 'Fecha de creación de la tarea',
    updated_at DATE DEFAULT (CURDATE()) COMMENT 'Fecha de última modificación'
) COMMENT 'Tabla principal para almacenar las tareas del sistema';

-- Crear índices para mejorar el rendimiento
CREATE INDEX idx_tasks_completed ON tasks(completed);
CREATE INDEX idx_tasks_due_date ON tasks(due_date);
CREATE INDEX idx_tasks_created_at ON tasks(created_at);
CREATE INDEX idx_tasks_name ON tasks(name);

-- Insertar datos de ejemplo para pruebas
INSERT INTO tasks (name, description, due_date, completed, created_at, updated_at) VALUES
('Completar documentación del proyecto', 'Finalizar la documentación técnica del sistema de gestión de tareas. Incluir diagramas UML, manual de usuario y documentación de API.', '2025-08-20', FALSE, CURDATE(), CURDATE()),

('Revisar código de la API', 'Realizar code review de todos los endpoints del controlador. Verificar validaciones, manejo de errores y documentación Swagger.', '2025-08-18', FALSE, CURDATE(), CURDATE()),

('Implementar pruebas unitarias', 'Crear pruebas unitarias completas para el servicio y repositorio. Cubrir todos los casos de uso y escenarios de error.', '2025-08-22', FALSE, CURDATE(), CURDATE()),

('Configurar base de datos de producción', 'Preparar la configuración para el entorno de producción. Incluir scripts de migración, respaldos y monitoreo.', '2025-08-25', FALSE, CURDATE(), CURDATE()),

('Reunión de equipo semanal', 'Reunión para revisar el progreso del proyecto, discutir obstáculos y planificar las siguientes tareas del sprint.', '2025-08-16', TRUE, CURDATE(), CURDATE()),

('Actualizar dependencias', 'Verificar y actualizar las versiones de las dependencias del proyecto. Probar compatibilidad y resolver conflictos.', '2025-08-19', TRUE, CURDATE(), CURDATE()),

('Crear presentación del proyecto', 'Preparar presentación para mostrar el sistema a stakeholders. Incluir demos en vivo y métricas de rendimiento.', '2025-08-23', FALSE, CURDATE(), CURDATE()),

('Optimizar consultas de base de datos', 'Revisar y optimizar las consultas JPA para mejor rendimiento. Agregar índices y analizar planes de ejecución.', '2025-08-21', FALSE, CURDATE(), CURDATE()),

('Implementar logging avanzado', 'Agregar logging estructurado y monitoreo de la aplicación. Configurar alertas y dashboards de métricas.', '2025-08-24', FALSE, CURDATE(), CURDATE()),

('Preparar deployment', 'Configurar scripts de deployment y CI/CD. Incluir automatización de pruebas y despliegue a diferentes entornos.', '2025-08-26', FALSE, CURDATE(), CURDATE()),

('Diseñar interfaz de usuario', 'Crear mockups y prototipos de la interfaz de usuario. Considerar experiencia de usuario y accesibilidad.', '2025-08-17', FALSE, CURDATE(), CURDATE()),

('Implementar autenticación', 'Agregar sistema de autenticación y autorización. Incluir login, registro y gestión de roles de usuario.', '2025-08-28', FALSE, CURDATE(), CURDATE()),

('Crear reportes y estadísticas', 'Desarrollar sistema de reportes y estadísticas avanzadas. Incluir gráficos y exportación de datos.', '2025-08-30', FALSE, CURDATE(), CURDATE()),

('Configurar monitoreo y alertas', 'Implementar sistema de monitoreo en tiempo real. Configurar alertas para errores y métricas de rendimiento.', '2025-08-27', FALSE, CURDATE(), CURDATE()),

('Documentar API con Swagger', 'Completar la documentación de la API usando Swagger/OpenAPI. Incluir ejemplos de uso y códigos de respuesta.', '2025-08-29', FALSE, CURDATE(), CURDATE());

-- Crear tabla de categorías para organizar tareas
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identificador único de la categoría',
    name VARCHAR(50) NOT NULL UNIQUE COMMENT 'Nombre de la categoría',
    description TEXT COMMENT 'Descripción de la categoría',
    color VARCHAR(7) DEFAULT '#667eea' COMMENT 'Color hexadecimal para la categoría',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Fecha de creación de la categoría'
) COMMENT 'Tabla para categorizar las tareas';

-- Insertar categorías de ejemplo
INSERT INTO categories (name, description, color) VALUES
('Desarrollo', 'Tareas relacionadas con programación y desarrollo de software', '#28a745'),
('Documentación', 'Tareas de documentación técnica y de usuario', '#17a2b8'),
('Reuniones', 'Reuniones de equipo y con stakeholders', '#ffc107'),
('Infraestructura', 'Configuración de servidores, bases de datos y deployment', '#6f42c1'),
('Testing', 'Pruebas unitarias, de integración y de usuario', '#fd7e14'),
('Diseño', 'Diseño de interfaz de usuario y experiencia de usuario', '#e83e8c');

-- Agregar columna de categoría a la tabla de tareas
ALTER TABLE tasks ADD COLUMN category_id BIGINT COMMENT 'Referencia a la categoría de la tarea';
ALTER TABLE tasks ADD CONSTRAINT fk_tasks_category FOREIGN KEY (category_id) REFERENCES categories(id);

-- Crear tabla de usuarios
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identificador único del usuario',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT 'Nombre de usuario único',
    email VARCHAR(100) NOT NULL UNIQUE COMMENT 'Correo electrónico del usuario',
    full_name VARCHAR(100) NOT NULL COMMENT 'Nombre completo del usuario',
    password_hash VARCHAR(255) NOT NULL COMMENT 'Hash de la contraseña',
    is_active BOOLEAN DEFAULT TRUE COMMENT 'Estado activo del usuario',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Fecha de creación del usuario',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Fecha de última modificación'
) COMMENT 'Tabla de usuarios del sistema';

-- Crear tabla de asignación de tareas a usuarios
CREATE TABLE IF NOT EXISTS task_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identificador único de la asignación',
    task_id BIGINT NOT NULL COMMENT 'Referencia a la tarea',
    user_id BIGINT NOT NULL COMMENT 'Referencia al usuario asignado',
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Fecha de asignación',
    assigned_by BIGINT COMMENT 'Usuario que realizó la asignación',
    FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_by) REFERENCES users(id) ON DELETE SET NULL
) COMMENT 'Tabla para asignar tareas a usuarios específicos';

-- Crear vistas útiles para consultas comunes
CREATE VIEW v_tareas_pendientes AS
SELECT 
    id,
    name AS nombre,
    description AS descripcion,
    due_date AS fecha_vencimiento,
    created_at AS fecha_creacion,
    CASE 
        WHEN due_date < CURDATE() THEN 'VENCIDA'
        WHEN due_date = CURDATE() THEN 'URGENTE'
        WHEN due_date <= DATE_ADD(CURDATE(), INTERVAL 3 DAY) THEN 'PRÓXIMA'
        ELSE 'NORMAL'
    END AS prioridad
FROM tasks 
WHERE completed = FALSE
ORDER BY due_date ASC, created_at ASC;

CREATE VIEW v_tareas_completadas AS
SELECT 
    id,
    name AS nombre,
    description AS descripcion,
    updated_at AS fecha_completado,
    created_at AS fecha_creacion,
    DATEDIFF(updated_at, created_at) AS dias_para_completar
FROM tasks 
WHERE completed = TRUE
ORDER BY updated_at DESC;

CREATE VIEW v_estadisticas_generales AS
SELECT 
    COUNT(*) AS total_tareas,
    SUM(CASE WHEN completed = TRUE THEN 1 ELSE 0 END) AS tareas_completadas,
    SUM(CASE WHEN completed = FALSE THEN 1 ELSE 0 END) AS tareas_pendientes,
    SUM(CASE WHEN due_date < CURDATE() AND completed = FALSE THEN 1 ELSE 0 END) AS tareas_vencidas,
    SUM(CASE WHEN due_date = CURDATE() AND completed = FALSE THEN 1 ELSE 0 END) AS tareas_urgentes,
    ROUND((SUM(CASE WHEN completed = TRUE THEN 1 ELSE 0 END) / COUNT(*)) * 100, 2) AS porcentaje_completado
FROM tasks;

-- Crear procedimientos almacenados útiles
DELIMITER //

CREATE PROCEDURE sp_crear_tarea(
    IN p_nombre VARCHAR(100),
    IN p_descripcion TEXT,
    IN p_fecha_vencimiento DATE,
    IN p_completada BOOLEAN
)
BEGIN
    INSERT INTO tasks (name, description, due_date, completed, created_at, updated_at)
    VALUES (p_nombre, p_descripcion, p_fecha_vencimiento, p_completada, CURDATE(), CURDATE());
    
    SELECT LAST_INSERT_ID() AS nueva_tarea_id;
END //

CREATE PROCEDURE sp_marcar_tarea_completada(IN p_tarea_id BIGINT)
BEGIN
    UPDATE tasks 
    SET completed = TRUE, updated_at = CURDATE()
    WHERE id = p_tarea_id;
    
    SELECT ROW_COUNT() AS filas_actualizadas;
END //

CREATE PROCEDURE sp_buscar_tareas_por_nombre(IN p_termino VARCHAR(100))
BEGIN
    SELECT * FROM tasks 
    WHERE name LIKE CONCAT('%', p_termino, '%')
    ORDER BY created_at DESC;
END //

CREATE PROCEDURE sp_obtener_tareas_por_fecha(IN p_fecha DATE)
BEGIN
    SELECT * FROM tasks 
    WHERE due_date = p_fecha
    ORDER BY created_at ASC;
END //

CREATE PROCEDURE sp_obtener_tareas_vencidas()
BEGIN
    SELECT * FROM tasks 
    WHERE due_date < CURDATE() AND completed = FALSE
    ORDER BY due_date ASC;
END //

CREATE PROCEDURE sp_obtener_tareas_urgentes()
BEGIN
    SELECT * FROM tasks 
    WHERE due_date = CURDATE() AND completed = FALSE
    ORDER BY created_at ASC;
END //

DELIMITER ;

-- Crear triggers para auditoría
CREATE TABLE IF NOT EXISTS task_audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    action VARCHAR(20) NOT NULL COMMENT 'CREATE, UPDATE, DELETE',
    old_values JSON COMMENT 'Valores anteriores en formato JSON',
    new_values JSON COMMENT 'Valores nuevos en formato JSON',
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    changed_by VARCHAR(50) DEFAULT 'SYSTEM'
) COMMENT 'Tabla de auditoría para cambios en tareas';

DELIMITER //

CREATE TRIGGER tr_tasks_after_insert
AFTER INSERT ON tasks
FOR EACH ROW
BEGIN
    INSERT INTO task_audit_log (task_id, action, new_values)
    VALUES (NEW.id, 'CREATE', JSON_OBJECT(
        'name', NEW.name,
        'description', NEW.description,
        'due_date', NEW.due_date,
        'completed', NEW.completed
    ));
END //

CREATE TRIGGER tr_tasks_after_update
AFTER UPDATE ON tasks
FOR EACH ROW
BEGIN
    INSERT INTO task_audit_log (task_id, action, old_values, new_values)
    VALUES (NEW.id, 'UPDATE', 
        JSON_OBJECT(
            'name', OLD.name,
            'description', OLD.description,
            'due_date', OLD.due_date,
            'completed', OLD.completed
        ),
        JSON_OBJECT(
            'name', NEW.name,
            'description', NEW.description,
            'due_date', NEW.due_date,
            'completed', NEW.completed
        )
    );
END //

DELIMITER ;

-- Insertar usuario administrador de ejemplo
INSERT INTO users (username, email, full_name, password_hash) VALUES
('admin', 'admin@sistema.com', 'Administrador del Sistema', 'hash_seguro_aqui');

-- Asignar algunas tareas a categorías
UPDATE tasks SET category_id = 1 WHERE name LIKE '%código%' OR name LIKE '%API%' OR name LIKE '%desarrollo%';
UPDATE tasks SET category_id = 2 WHERE name LIKE '%documentación%' OR name LIKE '%Swagger%';
UPDATE tasks SET category_id = 3 WHERE name LIKE '%reunión%';
UPDATE tasks SET category_id = 4 WHERE name LIKE '%base de datos%' OR name LIKE '%deployment%' OR name LIKE '%monitoreo%';
UPDATE tasks SET category_id = 5 WHERE name LIKE '%pruebas%' OR name LIKE '%testing%';
UPDATE tasks SET category_id = 6 WHERE name LIKE '%interfaz%' OR name LIKE '%diseño%';

-- Mostrar información de la base de datos creada
SELECT 
    'Base de datos creada exitosamente' AS mensaje,
    DATABASE() AS base_datos_actual,
    COUNT(*) AS total_tareas_creadas
FROM tasks;

-- Mostrar estadísticas iniciales
SELECT * FROM v_estadisticas_generales;

-- Mostrar tareas pendientes
SELECT * FROM v_tareas_pendientes LIMIT 5;

-- Mostrar tareas completadas
SELECT * FROM v_tareas_completadas LIMIT 5;

-- Mostrar tareas por categoría
SELECT 
    c.name AS categoria,
    COUNT(t.id) AS total_tareas,
    SUM(CASE WHEN t.completed = TRUE THEN 1 ELSE 0 END) AS completadas,
    SUM(CASE WHEN t.completed = FALSE THEN 1 ELSE 0 END) AS pendientes
FROM categories c
LEFT JOIN tasks t ON c.id = t.category_id
GROUP BY c.id, c.name
ORDER BY total_tareas DESC;
