package main;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

//REST endpoints for tasks. The controller translates between JSON and
//the service. All rules live in the model and service classes. Errors are
//turned into the right status codes by GlobalExceptionHandler
@RestController
@RequestMapping("/tasks")
public class TaskController {
    //The service that stores tasks
    private final TaskService taskService;

    //Spring passes in the TaskService
    public TaskController(TaskService taskService){
        this.taskService = taskService;
    }

    //GET /tasks returns every task
    @GetMapping
    public List<TaskDto> getAll(){
        return taskService.getAll().stream().map(TaskDto::from).toList();
    }

    //GET /tasks/{id} returns one task, or 404 if it does not exist
    @GetMapping("/{id}")
    public TaskDto getById(@PathVariable("id") String id){
        return TaskDto.from(taskService.getById(id));
    }

    //POST /tasks creates a task and returns 201 Created with its location
    @PostMapping
    public ResponseEntity<TaskDto> create(@RequestBody TaskDto request){
        Task task = new Task(request.taskId(), request.name(), request.description());
        taskService.add(task);
        return ResponseEntity.created(locationOf(task.getId())).body(TaskDto.from(task));
    }

    //PUT /tasks/{id} replaces the task's updatable fields
    @PutMapping("/{id}")
    public TaskDto update(@PathVariable("id") String id, @RequestBody TaskUpdateDto request){
        taskService.updateTask(id, request.name(), request.description());
        return TaskDto.from(taskService.getById(id));
    }

    //DELETE /tasks/{id} deletes the task and returns 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id){
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }

    //Builds the URL of the new record
    private static URI locationOf(String id){
        return ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
    }
}
