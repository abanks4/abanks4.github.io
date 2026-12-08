package test;
import java.util.Calendar;
import java.util.Date;
import main.Appointment;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import main.AppointmentService;

public class AppointmentServiceTest {
	
	private Date getFutureDate() {
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_MONTH, 1);
		return cal.getTime();		
	}
	
	@Test
	void testAddAppointment() {
		AppointmentService service = new AppointmentService();
		Appointment appointment = new Appointment("12345", getFutureDate(), "Appointment Description");
		service.addAppointment(appointment);
		
		assertTrue(true);
		
	}

	@Test 
	void testAddAppointmentDuplicateID(){
		AppointmentService service = new AppointmentService();
		Appointment appointment = new Appointment("12345", getFutureDate(), "Appointment Description");
		Appointment newAppointment = new Appointment("12345", getFutureDate(), "New Appointment Description");
		
		service.addAppointment(appointment);
		
		assertThrows(IllegalArgumentException.class, ()->{
			service.addAppointment(newAppointment);
		});
	}
	
	@Test
	void testAddAppointmentNull() {
		AppointmentService service = new AppointmentService();
		assertThrows(IllegalArgumentException.class,()->{
			service.addAppointment(null);
		});
	}


	@Test
	void testDeleteAppointment() {
		AppointmentService service = new AppointmentService();
		Appointment appointment = new Appointment("12345", getFutureDate(), "Appointment Description");
		
		service.addAppointment(appointment);
		service.deleteAppointment("12345");
		
		assertThrows(IllegalArgumentException.class,()->{
			service.deleteAppointment("12345");
		});
	}
	
	@Test
	void testDeleteAppointmentNull() {
		AppointmentService service = new AppointmentService();
		
		assertThrows(IllegalArgumentException.class,()->{
			service.deleteAppointment(null);
		});
		
	}
	
	@Test
	void testDeleteAppointmentInvalidId() {
		AppointmentService service = new AppointmentService();
		
		assertThrows(IllegalArgumentException.class,()->{
			service.deleteAppointment("45372");		
			});
		}
}
