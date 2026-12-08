package main;

//The JSON shape of a contact, used for creating a contact (POST) and in responses.
//Keeping this separate from the Contact class means the API's format can stay
//the same even if the model class changes later
public record ContactDto(String contactId, String firstName, String lastName, String phone, String address) {

    //Copies a contact into the JSON shape sent back to the client
    public static ContactDto from(Contact contact) {
        return new ContactDto(contact.getId(), contact.getFirstName(), contact.getLastName(),
                contact.getPhone(), contact.getAddress());
    }
}
