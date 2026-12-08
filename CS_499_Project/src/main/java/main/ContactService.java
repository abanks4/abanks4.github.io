package main;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

//Stores contacts and updates their fields by Contact ID.
//Adding, finding, and deleting come from BaseService.
@Service
public class ContactService extends BaseService<Contact> {

    //Keeps contacts in a HashMap. The unit tests use this constructor
    public ContactService(){
        this(new InMemoryRepository<>());
    }

    //Keeps contacts in the given repository. @Autowired tells Spring to use this constructor
    //and pass in MySqlContactRepository, so the API saves contacts in MySQL
    @Autowired
    public ContactService(RecordRepository<Contact> repository){
        super(repository);
    }

    //The name used in error messages, like "Contact with ID C1 was not found."
    @Override
    protected String recordType(){
        return "Contact";
    }

    //Each of these finds the contact by ID and changes one field.
    //The setter checks the new value, so the rules can't be skipped
    public void updateFirstName(String contactId, String firstName){
        update(contactId, contact -> contact.setFirstName(firstName));
    }

    //Finds the contact and changes the last name
    public void updateLastName(String contactId, String lastName){
        update(contactId, contact -> contact.setLastName(lastName));
    }

    //Finds the contact and changes the phone number
    public void updatePhone(String contactId, String phone){
        update(contactId, contact -> contact.setPhone(phone));
    }

    //Finds the contact and changes the address
    public void updateAddress(String contactId, String address){
        update(contactId, contact -> contact.setAddress(address));
    }

    //Updates every field at once so if any value is invalid nothing changes
    public void updateContact(String contactId, String firstName, String lastName, String phone, String address){
        update(contactId, contact -> contact.update(firstName, lastName, phone, address));
    }
}





