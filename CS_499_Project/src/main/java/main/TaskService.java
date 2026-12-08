package main;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

//Stores tasks and updates their fields by Task ID.
//Adding, finding, and deleting come from BaseService.
@Service
public class TaskService extends BaseService<Task> {

    //Keeps tasks in a HashMap. The unit tests use this constructor
    public TaskService(){
        this(new InMemoryRepository<>());
    }

    //Keeps tasks in the given repository. Spring passes in MySqlTaskRepository
    @Autowired
    public TaskService(RecordRepository<Task> repository){
        super(repository);
    }

    //The name used in error messages, like "Task with ID T1 was not found."
    @Override
    protected String recordType(){
        return "Task";
    }

    //Finds the task and changes the name. The new name is checked first
    public void updateName(String taskId, String name){
        update(taskId, task -> task.setName(name));
    }

    //Finds the task and changes the description. The new description is checked first
    public void updateDescription(String taskId, String description){
        update(taskId, task -> task.setDescription(description));
    }

    //Updates the name and description at once. If either is invalid, nothing changes
    public void updateTask(String taskId, String name, String description){
        update(taskId, task -> task.update(name, description));
    }
}

