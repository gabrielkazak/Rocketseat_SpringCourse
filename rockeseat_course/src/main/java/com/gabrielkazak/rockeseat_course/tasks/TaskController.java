package com.gabrielkazak.rockeseat_course.tasks;

import com.gabrielkazak.rockeseat_course.utils.Utils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class TaskController {

    @Autowired
    private ITaskRepository taskRepository;

    @PostMapping("/tasks")
    private ResponseEntity create(@RequestBody TaskModel task, HttpServletRequest request){

        UUID idUser = (UUID) request.getAttribute("idUser");
        task.setUserId(idUser);

        LocalDateTime currentDate = LocalDateTime.now();

        if(currentDate.isAfter(task.getStartAt()) || currentDate.isAfter(task.getEndAt())){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("As datas da tarefa precisam ser no futuro se comparado a data atual");
        }

        if(task.getStartAt().isAfter(task.getEndAt())){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("As data de inicio precisa ser antes da data de termino");
        }

        TaskModel taskInstance = this.taskRepository.save(task);

        return ResponseEntity.status(HttpStatus.OK).body(taskInstance);
    }

    @GetMapping("/tasks")
    private List<TaskModel> getTasks(HttpServletRequest request){
        UUID idUser = (UUID) request.getAttribute("idUser");
        List<TaskModel> tasks = this.taskRepository.findByUserId(idUser);
        return tasks;
    }

    @PutMapping("/tasks/{id}")
    private ResponseEntity updateTasks(@RequestBody TaskModel task, @PathVariable UUID id, HttpServletRequest request){

        TaskModel taskInstance = this.taskRepository.findById(id).orElse(null);

        if(taskInstance == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Tarefa nao encontrada");
        }

        UUID userId = (UUID)request.getAttribute("idUser");

        if(taskInstance.getUserId().equals(userId)){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Tarefa nao pertence ao usuario");
        }

        Utils.copyNonNullProperties(task, taskInstance);

        TaskModel saveTask = this.taskRepository.save(taskInstance);
        return ResponseEntity.status(HttpStatus.OK).body(saveTask);
    }
}
