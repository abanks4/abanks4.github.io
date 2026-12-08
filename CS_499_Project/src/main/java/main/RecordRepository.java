package main;

import java.util.List;

//Where a service keeps its records. The services only call these methods, so they work
//the same way whether the records are in a HashMap or in MySQL
public interface RecordRepository<T extends Entity> {

    //Returns true if a record with this ID is stored
    boolean existsById(String id);

    //Returns the record with this ID, or null if there isn't one
    T findById(String id);

    //Returns every stored record
    List<T> findAll();

    //Stores a new record
    void insert(T record);

    //Saves the changes made to a record that is already stored
    void update(T record);

    //Deletes the record with this ID. Returns false if nothing was deleted
    boolean deleteById(String id);
}
