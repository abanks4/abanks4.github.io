package main;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

//Stores tasks in the MySQL tasks table.
//Like the other MySQL repositories, every query uses ? placeholders (prepared statements)
@Repository
public class MySqlTaskRepository implements RecordRepository<Task> {

    //Turns one row from the tasks table into a Task object
    private static final RowMapper<Task> TASK_MAPPER = (row, rowNumber) -> new Task(
            row.getString("task_id"),
            row.getString("name"),
            row.getString("description"));

    //Runs the SQL. Spring creates it from the database settings in application.properties
    private final JdbcTemplate jdbc;

    //Spring passes in the JdbcTemplate
    public MySqlTaskRepository(JdbcTemplate jdbc){
        this.jdbc = jdbc;
    }

    //Counts the rows with this ID. More than 0 means the task exists
    @Override
    public boolean existsById(String id){
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM tasks WHERE task_id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    //Returns the task with this ID, or null if there is no row for it
    @Override
    public Task findById(String id){
        List<Task> rows = jdbc.query(
                "SELECT task_id, name, description FROM tasks WHERE task_id = ?", TASK_MAPPER, id);
        if (rows.isEmpty()){
            return null;
        }
        return rows.get(0);
    }

    //Returns every task, sorted by ID
    @Override
    public List<Task> findAll(){
        return jdbc.query("SELECT task_id, name, description FROM tasks ORDER BY task_id", TASK_MAPPER);
    }

    //Adds a new row. The values fill in the ? placeholders in order
    @Override
    public void insert(Task task){
        jdbc.update("INSERT INTO tasks (task_id, name, description) VALUES (?, ?, ?)",
                task.getId(), task.getName(), task.getDescription());
    }

    //Saves the name and description. The ID is used to find the right row
    @Override
    public void update(Task task){
        jdbc.update("UPDATE tasks SET name = ?, description = ? WHERE task_id = ?",
                task.getName(), task.getDescription(), task.getId());
    }

    //Deletes the row and returns true if one was deleted
    @Override
    public boolean deleteById(String id){
        return jdbc.update("DELETE FROM tasks WHERE task_id = ?", id) > 0;
    }
}
