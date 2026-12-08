package main;


import java.util.List;
import java.util.function.Consumer;

//The add, find, update, and delete code shared by every service.
//In the original project each service repeated this code. Now it is written once.
//Enhancement Three: the service no longer stores records itself. It hands them to a
//RecordRepository, which is either a HashMap (unit tests) or the MySQL database (the API).
//The service rules, like rejecting duplicate IDs, stay here no matter where the data is kept.
//Methods are synchronized because the REST API can get requests from more than one user at once.
public abstract class BaseService<T extends Entity> {

    //Where the records are stored. Each service passes in the one it should use
    private final RecordRepository<T> repository;

    //Each service passes in the repository it should use
    protected BaseService(RecordRepository<T> repository){
        this.repository = repository;
    }

    //The name used in error messages, like "Contact"
    protected abstract String recordType();

    //Adds a record if it isn't null and the ID isn't already used
    public synchronized void add(T record){
        if (record == null){
            throw new ValidationException(recordType() + " cannot be null.");
        }
        if (repository.existsById(record.getId())){
            throw new DuplicateIdException(recordType(), record.getId());
        }
        repository.insert(record);
    }

    //Finds a record by ID or throws an error if it isn't found
    public synchronized T getById(String id){
        requireLookupId(id);
        T record = repository.findById(id);
        if (record == null){
            throw new NotFoundException(recordType(), id);
        }
        return record;
    }

    //Returns every record
    public synchronized List<T> getAll(){
        return repository.findAll();
    }

    //Deletes a record by ID or throws an error if it isn't found
    public synchronized void delete(String id){
        requireLookupId(id);
        if (!repository.deleteById(id)){
            throw new NotFoundException(recordType(), id);
        }
    }

    //Finds a record, makes a change to it, and saves it.
    //The model class checks the new value first, so a bad value throws before anything is saved
    protected synchronized void update(String id, Consumer<T> change){
        T record = getById(id);
        change.accept(record);
        repository.update(record);
    }

    //Returns true if the ID is already being used.
    //AppointmentService uses this to check for a duplicate ID before checking for a time conflict
    protected synchronized boolean containsId(String id){
        return id != null && repository.existsById(id);
    }

    //The ID used to search cannot be null or blank
    private void requireLookupId(String id){
        if (id == null || id.isBlank()){
            throw new ValidationException(recordType() + " ID is required.");
        }
    }
}