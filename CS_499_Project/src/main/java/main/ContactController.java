package main;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

//REST endpoints for contacts. The controller translates between JSON and
//the service. All rules live in the model and service classes. Errors are
//turned into the right status codes by GlobalExceptionHandler
@RestController
@RequestMapping("/contacts")
public class ContactController {
    //The service that stores contacts
    private final ContactService contactService;
    //Used to list a contact's appointments
    private final AppointmentService appointmentService;

    //Spring passes in both services. AppointmentService is used to list a contact's appointments
    public ContactController(ContactService contactService, AppointmentService appointmentService){
        this.contactService = contactService;
        this.appointmentService = appointmentService;
    }

    //GET /contacts returns every contact
    @GetMapping
    public List<ContactDto> getAll(){
        return contactService.getAll().stream().map(ContactDto::from).toList();
    }

    //GET /contacts/{id} returns one contact, or 404 if it does not exist
    @GetMapping("/{id}")
    public ContactDto getById(@PathVariable("id") String id){
        return ContactDto.from(contactService.getById(id));
    }

    //POST /contacts creates a contact and returns 201 Created with its location
    @PostMapping
    public ResponseEntity<ContactDto> create(@RequestBody ContactDto request){
        Contact contact = new Contact(request.contactId(), request.firstName(),
                request.lastName(), request.phone(), request.address());
        contactService.add(contact);
        return ResponseEntity.created(locationOf(contact.getId())).body(ContactDto.from(contact));
    }

    //PUT /contacts/{id} replaces the contact's updatable fields
    @PutMapping("/{id}")
    public ContactDto update(@PathVariable("id") String id, @RequestBody ContactUpdateDto request){
        contactService.updateContact(id, request.firstName(), request.lastName(),
                request.phone(), request.address());
        return ContactDto.from(contactService.getById(id));
    }

    //GET /contacts/{id}/appointments returns the contact's appointments in order by start time,
    //or 404 if the contact does not exist. The list comes from the get_contact_appointments stored procedure
    @GetMapping("/{id}/appointments")
    public List<AppointmentDto> getAppointments(@PathVariable("id") String id){
        //getById throws NotFoundException (404) if the contact doesn't exist
        contactService.getById(id);
        return appointmentService.getAppointmentsForContact(id).stream().map(AppointmentDto::from).toList();
    }

    //DELETE /contacts/{id} deletes the contact and returns 204 No Content.
    //If the contact still has appointments, the foreign key blocks the delete and the API returns 409
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id){
        contactService.delete(id);
        return ResponseEntity.noContent().build();
    }

    //Builds the URL of the new record
    private static URI locationOf(String id){
        return ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
    }
}
