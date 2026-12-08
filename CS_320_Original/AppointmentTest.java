package test;

import java.util.Date;

import java.util.Calendar;
import main.Appointment;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;


public class AppointmentTest {
	
	private Date getFutureDate() {
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_MONTH, 1);
		return cal.getTime();		
	}
	
	private Date getPastDate() {
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_MONTH, -1);
		return cal.getTime();
	}
	
	@Test
	void testAppointment() {
		
		Date future = getFutureDate();
		
		Appointment appointment = new Appointment("1234567891", future, "abcdefghijklmnopqrstuvwxyabcdefghijklmnopqrstuvwxy");
		assertEquals("1234567891", appointment.getAppointmentId());
		assertEquals("abcdefghijklmnopqrstuvwxyabcdefghijklmnopqrstuvwxy", appointment.getAppointmentDescription());
		assertEquals(future, appointment.getAppointmentDate());
	}	
	
	@Test
	void testAppointmentIdNull() {
		Assertions.assertThrows(IllegalArgumentException.class, ()->{
			new Appointment(null, getFutureDate(), "Appointment Description");
		});
	}
	
	@Test
	void testAppointmentIdLong() {
		Assertions.assertThrows(IllegalArgumentException.class, () ->{
			new Appointment("12345678910", getFutureDate(), "Appointment Description");
					});
	}
	
	@Test
	void testAppointmentDatePast() {
		Assertions.assertThrows(IllegalArgumentException.class, ()->{
			new Appointment("12345", getPastDate(), "Valid Description");
			});
		}
	
	@Test
	void testAppointmentDateNull() {
		Assertions.assertThrows(IllegalArgumentException.class,()->{
			new Appointment("12345", null, "Valid Description");
		});
	}
	
	@Test
	void testDescriptionNull() {
		Assertions.assertThrows(IllegalArgumentException.class, ()->{
			new Appointment("12345", getFutureDate(),null);
		});
	}

	@Test
	void testDescriptionLong() {
		Assertions.assertThrows(IllegalArgumentException.class, ()->{
			new Appointment("12345", getFutureDate(),"Thia Appointment Description is longer than the limit of 50 characters");
			});
	}
	
	@Test
	void testSetDecriptionValid() {
		Appointment Appointment = new Appointment("12345", getFutureDate(), "Task Description");
		Appointment.setAppointmentDescription("Valid Description");
		assertEquals("Valid Description",Appointment.getAppointmentDescription());
	}
	
	@Test
	void testSetDescriptionLong() {
		Appointment Appointment = new Appointment("12345", getFutureDate(), "Task Description");
		assertThrows(IllegalArgumentException.class,()->{
			Appointment.setAppointmentDescription("This Appointment Description is longer than the limit of 50 characters");
		});
	}
	
	@Test 
	void testSetDescriptionNull(){
		Appointment Appointment = new Appointment("12345", getFutureDate(), "Task Description");
		assertThrows(IllegalArgumentException.class,()->{
			Appointment.setAppointmentDescription(null);
		});
	}
	
	@Test
	void testSetAppointmentDateValid() {
		Appointment Appointment = new Appointment("12345", getFutureDate(), "Task Description");
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_MONTH, 1);
		Date futureDate = cal.getTime();
		
		Appointment.setAppointmentDate(futureDate);
		
		assertTrue(Appointment.getAppointmentDate().equals(futureDate));
	}
	
	@Test
	void testSetAppointmentDatePast() {
		Appointment Appointment = new Appointment("12345", getFutureDate(), "Task Description");
		
		assertThrows(IllegalArgumentException.class,()->{
			Appointment.setAppointmentDate(getPastDate());
		});
	}
	
	@Test
	void testSetAppointmentDateNull() {
		Appointment Appointment = new Appointment("12345", getFutureDate(), "Task Description");
		
		assertThrows(IllegalArgumentException.class,()->{
			Appointment.setAppointmentDate(null);
		});
	}
}
