package main;

import java.util.Date;

public class Appointment {
		
		//Appointment ID that cannot be changed
	   private final String appointmentId;
	   
	   	//Updatable Date and Appointment Description fields
	    private Date appointmentDate;

	    private String description;

	    //Appointment Constructor with validation
	    public Appointment(String appointmentId, Date appointmentDate, String description){

	    	validateAppointmentId(appointmentId);

	        this.appointmentId = appointmentId;
	        setAppointmentDate(appointmentDate);
	        setAppointmentDescription(description);
	    }

	    //Appointment ID Getter
	    public String getAppointmentId() {
	        return appointmentId;
	    }
	    
	    //Appointment Date Getter
	    public Date getAppointmentDate() {
	        return new Date(appointmentDate.getTime());
	    }

	    //Appointment Description Getter
	    public String getAppointmentDescription() {
	        return description;
	    }
	   

	    //Appointment Date Setter with validation
	    public void setAppointmentDate(Date appointmentDate) {
	        validateAppointmentDate(appointmentDate);
	        this.appointmentDate = new Date(appointmentDate.getTime());
	    }

	    //Appointment Description Setter with validation
	    public void setAppointmentDescription(String description) {
	        validateDescription(description);
	        this.description = description;
	    }
	    
	    private static void validateAppointmentId(String appointmentId) {
	    	if(appointmentId == null){

	            throw new IllegalArgumentException("Invalid Appointment Id");
	        }
	    	if(appointmentId.length() >10){

	            throw new IllegalArgumentException("Invalid Appointment Id");
	        }

	    }
	    
	    private static void validateAppointmentDate(Date appointmentDate) {
	    	if(appointmentDate == null){

	            throw new IllegalArgumentException("Invalid Date");
	        }
	    	if(appointmentDate.before(new Date())){

	            throw new IllegalArgumentException("Invalid Date");
	        }
	    }
	    
	    private static void validateDescription(String description) {
	    	 if (description == null){
		            throw new IllegalArgumentException("Invalid description");
		        }
	    	 if (description.length() > 50){
		            throw new IllegalArgumentException("Invalid description");
		        }
	    }
}
