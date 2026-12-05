package com.taskflow.api.services;

import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.model.Task;
import com.taskflow.api.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {
    //private final List<Task> tasks = new ArrayList<>();
    private final TaskRepository taskRepository;
    //private final AtomicLong counter = new AtomicLong();

    @Value("${taskflow.max-tasks:50}")
    private int maxTasks;

    public TaskService(@Value("${taskflow.max-tasks:50}") int maxTasks,TaskRepository taskRepository){
        this.maxTasks = maxTasks;
        this.taskRepository = taskRepository;
        //createTask("Configuarar Spring boot","Inicializar estructura de taskflow api");
        //createTask("Estudiat Ioc y Beans", "Comprender la inyeccion de dependencias");
    }

    @Transactional(readOnly=true)
    public List<TaskResponseDTO> getAllTasks(Boolean completed, String title){
        List<Task> tasks;
        if (completed != null){
            tasks = taskRepository.findByCompleted(completed);
        } else if(title != null && !title.isBlank()){
            tasks = taskRepository.findByTitleContainingIgnoreCase(title);
        }else{
            tasks = taskRepository.findAll();
        }
        return tasks.stream()
                .map(TaskResponseDTO::fromEntity)
                .toList();
    }
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks(){
        List<Task> tasks = taskRepository.findAll();
        return tasks.stream()
                .map(TaskResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public TaskResponseDTO createTask(TaskRequestDTO requestDTO){
        if(getAllTasks().size() >= maxTasks){
            throw new IllegalStateException("Se ha alcanzado el limite de tareas en el sistema");
        }
        Task task = new Task(requestDTO.title(),requestDTO.description());
        //tasks.add(task);
        //return task;
        Task savedTask = taskRepository.save(task);
        return TaskResponseDTO.fromEntity(savedTask);
    }

    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id){
        return TaskResponseDTO.fromEntity(findTask(id));
    }

    @Transactional
    public TaskResponseDTO updateTask(Long id,TaskRequestDTO requestDTO){
        Task task = findTask(id);
        task.setTitle(requestDTO.title());
        task.setDesciption(requestDTO.description());
        return TaskResponseDTO.fromEntity(taskRepository.save(task));
    }

    @Transactional
    public TaskResponseDTO markAsCompleted(Long id){
        Task task = findTask(id);
        task.setCompleted(true);
        return TaskResponseDTO.fromEntity(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<Task> filtrerTasks(Boolean completed,String searchTitle){
        if(completed != null){
            return taskRepository.findByCompleted(completed);
        }
        if(searchTitle != null && !searchTitle.isBlank()){
            return taskRepository.findByTitleContainingIgnoreCase(searchTitle);
        }
        return taskRepository.findAll();
    }

    @Transactional
    public void deleteTask(Long id){
        taskRepository.delete(findTask(id));
    }

    private Task findTask(Long id){
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la tarea con ID " + id));
    }

}
