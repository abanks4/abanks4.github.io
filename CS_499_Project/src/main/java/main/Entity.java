package main;

//Anything a service stores. Every record has a unique ID that does not change,
//so one shared base service manages contacts, tasks, and appointments
public interface Entity {
    //Every record must be able to return its ID
    String getId();
}
