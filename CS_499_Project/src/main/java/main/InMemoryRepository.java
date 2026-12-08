package main;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//Keeps records in a HashMap, the same way the services stored them before Enhancement Three.
//The unit tests use this so they run fast and don't need a database.
public class InMemoryRepository<T extends Entity> implements RecordRepository<T> {

    //Every record, stored by its ID
    private final Map<String, T> records = new HashMap<>();

    //Returns true if a record is stored under this ID
    @Override
    public boolean existsById(String id){
        return records.containsKey(id);
    }

    //Returns the record, or null if nothing is stored under this ID
    @Override
    public T findById(String id){
        return records.get(id);
    }

    //Returns a copy of every record, so changing the list doesn't change the map
    @Override
    public List<T> findAll(){
        return new ArrayList<>(records.values());
    }

    //Stores the record under its ID
    @Override
    public void insert(T record){
        records.put(record.getId(), record);
    }

    //The map already holds the changed object, so putting it again is all that's needed
    @Override
    public void update(T record){
        records.put(record.getId(), record);
    }

    //Removes the record. Returns false if nothing was stored under this ID
    @Override
    public boolean deleteById(String id){
        return records.remove(id) != null;
    }
}
