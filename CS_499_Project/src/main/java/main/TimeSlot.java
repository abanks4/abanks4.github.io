package main;

import java.time.Duration;
import java.time.LocalDateTime;

//A block of open time in the schedule returned by the free time finder
//start is when the open time begins
//end is when the open time ends
public record TimeSlot (LocalDateTime start, LocalDateTime end){
    //Returns how long the open time lasts
    public Duration length(){
        return Duration.between(start, end);
    }
}
