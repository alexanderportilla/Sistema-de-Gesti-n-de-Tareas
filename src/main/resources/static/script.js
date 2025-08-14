// Configuración de la API
const API_BASE_URL = '/api/tasks';

// Estado global de la aplicación
let currentTasks = [];

// Inicialización cuando se carga la página
document.addEventListener('DOMContentLoaded', function() {
    initializeTabs();
    loadAllTasks();
    setupEventListeners();
});

// Configuración de las pestañas
function initializeTabs() {
    const tabBtns = document.querySelectorAll('.tab-btn');
    const tabPanes = document.querySelectorAll('.tab-pane');

    tabBtns.forEach(btn => {
        btn.addEventListener('click', () => {
            const targetTab = btn.getAttribute('data-tab');
            
            // Remover clase active de todos los botones y paneles
            tabBtns.forEach(b => b.classList.remove('active'));
            tabPanes.forEach(p => p.classList.remove('active'));
            
            // Agregar clase active al botón y panel seleccionado
            btn.classList.add('active');
            document.getElementById(targetTab).classList.add('active');
            
            // Cargar contenido específico según la pestaña
            if (targetTab === 'statistics') {
                loadStatistics();
            }
        });
    });
}

// Configuración de event listeners
function setupEventListeners() {
    // Formulario de creación de tarea
    document.getElementById('createTaskForm').addEventListener('submit', handleCreateTask);
    
    // Formulario de edición de tarea
    document.getElementById('editTaskForm').addEventListener('submit', handleEditTask);
    
    // Modal
    const modal = document.getElementById('taskModal');
    const closeBtn = document.querySelector('.close');
    
    closeBtn.addEventListener('click', closeModal);
    window.addEventListener('click', (e) => {
        if (e.target === modal) closeModal();
    });
}

// ===== FUNCIONES DE TAREAS =====

// Cargar todas las tareas
async function loadAllTasks() {
    try {
        showLoading('tasksList');
        const response = await fetch(API_BASE_URL);
        const tasks = await response.json();
        currentTasks = tasks;
        displayTasks(tasks, 'tasksList');
        showToast('Tareas cargadas exitosamente', 'success');
    } catch (error) {
        console.error('Error cargando tareas:', error);
        showToast('Error al cargar las tareas', 'error');
        document.getElementById('tasksList').innerHTML = '<div class="error">Error al cargar las tareas</div>';
    }
}

// Cargar tareas urgentes
async function loadUrgentTasks() {
    try {
        showLoading('tasksList');
        const response = await fetch(`${API_BASE_URL}/urgent`);
        const tasks = await response.json();
        displayTasks(tasks, 'tasksList');
        showToast(`Se encontraron ${tasks.length} tareas urgentes`, 'info');
    } catch (error) {
        console.error('Error cargando tareas urgentes:', error);
        showToast('Error al cargar tareas urgentes', 'error');
    }
}

// Cargar tareas vencidas
async function loadOverdueTasks() {
    try {
        showLoading('tasksList');
        const response = await fetch(`${API_BASE_URL}/overdue`);
        const tasks = await response.json();
        displayTasks(tasks, 'tasksList');
        showToast(`Se encontraron ${tasks.length} tareas vencidas`, 'warning');
    } catch (error) {
        console.error('Error cargando tareas vencidas:', error);
        showToast('Error al cargar tareas vencidas', 'error');
    }
}

// Mostrar tareas en el contenedor especificado
function displayTasks(tasks, containerId) {
    const container = document.getElementById(containerId);
    
    if (!tasks || tasks.length === 0) {
        container.innerHTML = '<div class="no-tasks">No se encontraron tareas</div>';
        return;
    }
    
    const tasksHTML = tasks.map(task => createTaskCard(task)).join('');
    container.innerHTML = tasksHTML;
}

// Crear tarjeta de tarea
function createTaskCard(task) {
    const isUrgent = task.dueDate && new Date(task.dueDate) <= new Date() && !task.completed;
    const isOverdue = task.dueDate && new Date(task.dueDate) < new Date() && !task.completed;
    
    let cardClass = 'task-card';
    if (task.completed) cardClass += ' completed';
    if (isUrgent) cardClass += ' urgent';
    if (isOverdue) cardClass += ' overdue';
    
    const dueDate = task.dueDate ? new Date(task.dueDate).toLocaleDateString('es-ES') : 'Sin fecha';
    const statusClass = task.completed ? 'completed' : 'pending';
    const statusText = task.completed ? 'Completada' : 'Pendiente';
    
    return `
        <div class="${cardClass}">
            <div class="task-header">
                <div>
                    <div class="task-title">${escapeHtml(task.name)}</div>
                    <div class="task-description">${escapeHtml(task.description || 'Sin descripción')}</div>
                </div>
            </div>
            <div class="task-meta">
                <span class="task-date">
                    <i class="fas fa-calendar"></i> ${dueDate}
                </span>
                <span class="task-status ${statusClass}">${statusText}</span>
            </div>
            <div class="task-actions">
                <button class="btn btn-primary" onclick="editTask(${task.id})">
                    <i class="fas fa-edit"></i> Editar
                </button>
                ${!task.completed ? 
                    `<button class="btn btn-success" onclick="markTaskCompleted(${task.id})">
                        <i class="fas fa-check"></i> Completar
                    </button>` : 
                    `<button class="btn btn-warning" onclick="markTaskIncomplete(${task.id})">
                        <i class="fas fa-undo"></i> Desmarcar
                    </button>`
                }
                <button class="btn btn-danger" onclick="deleteTask(${task.id})">
                    <i class="fas fa-trash"></i> Eliminar
                </button>
            </div>
        </div>
    `;
}

// ===== FUNCIONES DE CREACIÓN =====

// Manejar creación de tarea
async function handleCreateTask(event) {
    event.preventDefault();
    
    const formData = new FormData(event.target);
    const taskData = {
        name: formData.get('name'),
        description: formData.get('description') || null,
        dueDate: formData.get('dueDate') || null,
        completed: formData.get('completed') === 'on'
    };
    
    try {
        const response = await fetch(API_BASE_URL, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(taskData)
        });
        
        if (response.ok) {
            const newTask = await response.json();
            showToast('Tarea creada exitosamente', 'success');
            event.target.reset();
            loadAllTasks(); // Recargar la lista
        } else {
            const error = await response.text();
            showToast(`Error al crear tarea: ${error}`, 'error');
        }
    } catch (error) {
        console.error('Error creando tarea:', error);
        showToast('Error al crear la tarea', 'error');
    }
}

// ===== FUNCIONES DE EDICIÓN =====

// Abrir modal de edición
async function editTask(taskId) {
    try {
        const response = await fetch(`${API_BASE_URL}/${taskId}`);
        const task = await response.json();
        
        // Llenar el formulario
        document.getElementById('editTaskId').value = task.id;
        document.getElementById('editTaskName').value = task.name;
        document.getElementById('editTaskDescription').value = task.description || '';
        document.getElementById('editTaskDueDate').value = task.dueDate || '';
        document.getElementById('editTaskCompleted').checked = task.completed;
        
        // Mostrar modal
        document.getElementById('taskModal').style.display = 'block';
    } catch (error) {
        console.error('Error cargando tarea:', error);
        showToast('Error al cargar la tarea', 'error');
    }
}

// Manejar edición de tarea
async function handleEditTask(event) {
    event.preventDefault();
    
    const taskId = document.getElementById('editTaskId').value;
    const formData = new FormData(event.target);
    const taskData = {
        name: formData.get('name'),
        description: formData.get('description') || null,
        dueDate: formData.get('dueDate') || null,
        completed: formData.get('completed') === 'on'
    };
    
    try {
        const response = await fetch(`${API_BASE_URL}/${taskId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(taskData)
        });
        
        if (response.ok) {
            showToast('Tarea actualizada exitosamente', 'success');
            closeModal();
            loadAllTasks(); // Recargar la lista
        } else {
            const error = await response.text();
            showToast(`Error al actualizar tarea: ${error}`, 'error');
        }
    } catch (error) {
        console.error('Error actualizando tarea:', error);
        showToast('Error al actualizar la tarea', 'error');
    }
}

// Cerrar modal
function closeModal() {
    document.getElementById('taskModal').style.display = 'none';
}

// ===== FUNCIONES DE ESTADO =====

// Marcar tarea como completada
async function markTaskCompleted(taskId) {
    try {
        const response = await fetch(`${API_BASE_URL}/${taskId}/complete`, {
            method: 'PATCH'
        });
        
        if (response.ok) {
            showToast('Tarea marcada como completada', 'success');
            loadAllTasks();
        } else {
            showToast('Error al marcar tarea como completada', 'error');
        }
    } catch (error) {
        console.error('Error marcando tarea:', error);
        showToast('Error al marcar la tarea', 'error');
    }
}

// Marcar tarea como no completada
async function markTaskIncomplete(taskId) {
    try {
        const response = await fetch(`${API_BASE_URL}/${taskId}/incomplete`, {
            method: 'PATCH'
        });
        
        if (response.ok) {
            showToast('Tarea marcada como no completada', 'success');
            loadAllTasks();
        } else {
            showToast('Error al marcar tarea como no completada', 'error');
        }
    } catch (error) {
        console.error('Error desmarcando tarea:', error);
        showToast('Error al desmarcar la tarea', 'error');
    }
}

// ===== FUNCIONES DE ELIMINACIÓN =====

// Eliminar tarea
async function deleteTask(taskId) {
    if (!confirm('¿Estás seguro de que quieres eliminar esta tarea?')) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/${taskId}`, {
            method: 'DELETE'
        });
        
        if (response.ok) {
            showToast('Tarea eliminada exitosamente', 'success');
            loadAllTasks();
        } else {
            showToast('Error al eliminar la tarea', 'error');
        }
    } catch (error) {
        console.error('Error eliminando tarea:', error);
        showToast('Error al eliminar la tarea', 'error');
    }
}

// ===== FUNCIONES DE BÚSQUEDA =====

// Buscar por nombre
async function searchByName() {
    const searchTerm = document.getElementById('searchName').value.trim();
    if (!searchTerm) {
        showToast('Por favor ingresa un nombre para buscar', 'info');
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/search/name?name=${encodeURIComponent(searchTerm)}`);
        const tasks = await response.json();
        displaySearchResults(tasks, `Resultados para "${searchTerm}"`);
    } catch (error) {
        console.error('Error en búsqueda por nombre:', error);
        showToast('Error en la búsqueda', 'error');
    }
}

// Buscar por descripción
async function searchByDescription() {
    const searchTerm = document.getElementById('searchDescription').value.trim();
    if (!searchTerm) {
        showToast('Por favor ingresa una descripción para buscar', 'info');
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/search/description?description=${encodeURIComponent(searchTerm)}`);
        const tasks = await response.json();
        displaySearchResults(tasks, `Resultados para "${searchTerm}"`);
    } catch (error) {
        console.error('Error en búsqueda por descripción:', error);
        showToast('Error en la búsqueda', 'error');
    }
}

// Buscar por fecha
async function searchByDate() {
    const searchDate = document.getElementById('searchDate').value;
    if (!searchDate) {
        showToast('Por favor selecciona una fecha', 'info');
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/due-date?dueDate=${searchDate}`);
        const tasks = await response.json();
        displaySearchResults(tasks, `Tareas que vencen el ${new Date(searchDate).toLocaleDateString('es-ES')}`);
    } catch (error) {
        console.error('Error en búsqueda por fecha:', error);
        showToast('Error en la búsqueda', 'error');
    }
}

// Buscar por rango de fechas
async function searchByDateRange() {
    const startDate = document.getElementById('searchStartDate').value;
    const endDate = document.getElementById('searchEndDate').value;
    
    if (!startDate || !endDate) {
        showToast('Por favor selecciona ambas fechas', 'info');
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/date-range?startDate=${startDate}&endDate=${endDate}`);
        const tasks = await response.json();
        displaySearchResults(tasks, `Tareas entre ${new Date(startDate).toLocaleDateString('es-ES')} y ${new Date(endDate).toLocaleDateString('es-ES')}`);
    } catch (error) {
        console.error('Error en búsqueda por rango:', error);
        showToast('Error en la búsqueda', 'error');
    }
}

// Mostrar resultados de búsqueda
function displaySearchResults(tasks, title) {
    const container = document.getElementById('searchResults');
    
    if (!tasks || tasks.length === 0) {
        container.innerHTML = `<div class="no-results">${title}: No se encontraron resultados</div>`;
        return;
    }
    
    container.innerHTML = `
        <h3>${title} (${tasks.length} resultados)</h3>
        <div class="tasks-grid">
            ${tasks.map(task => createTaskCard(task)).join('')}
        </div>
    `;
}

// ===== FUNCIONES DE ESTADÍSTICAS =====

// Cargar estadísticas
async function loadStatistics() {
    try {
        showLoading('statisticsContent');
        const response = await fetch(`${API_BASE_URL}/statistics`);
        const stats = await response.json();
        displayStatistics(stats);
    } catch (error) {
        console.error('Error cargando estadísticas:', error);
        showToast('Error al cargar estadísticas', 'error');
        document.getElementById('statisticsContent').innerHTML = '<div class="error">Error al cargar estadísticas</div>';
    }
}

// Mostrar estadísticas
function displayStatistics(stats) {
    const container = document.getElementById('statisticsContent');
    
    container.innerHTML = `
        <div class="stat-card">
            <div class="stat-number">${stats.totalTasks}</div>
            <div class="stat-label">Total de Tareas</div>
        </div>
        <div class="stat-card">
            <div class="stat-number">${stats.completedTasks}</div>
            <div class="stat-label">Tareas Completadas</div>
        </div>
        <div class="stat-card">
            <div class="stat-number">${stats.pendingTasks}</div>
            <div class="stat-label">Tareas Pendientes</div>
        </div>
        <div class="stat-card">
            <div class="stat-number">${stats.overdueTasks}</div>
            <div class="stat-label">Tareas Vencidas</div>
        </div>
        <div class="stat-card">
            <div class="stat-number">${stats.urgentTasks}</div>
            <div class="stat-label">Tareas Urgentes</div>
        </div>
        <div class="stat-card">
            <div class="stat-number">${stats.completionRate.toFixed(1)}%</div>
            <div class="stat-label">Tasa de Completado</div>
        </div>
    `;
}

// ===== FUNCIONES UTILITARIAS =====

// Mostrar loading
function showLoading(containerId) {
    document.getElementById(containerId).innerHTML = '<div class="loading">Cargando...</div>';
}

// Mostrar toast
function showToast(message, type = 'info') {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = `toast ${type} show`;
    
    setTimeout(() => {
        toast.classList.remove('show');
    }, 3000);
}

// Escapar HTML para prevenir XSS
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// Formatear fecha
function formatDate(dateString) {
    if (!dateString) return 'Sin fecha';
    return new Date(dateString).toLocaleDateString('es-ES');
}
