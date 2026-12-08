package main;

//A contact for the project. The ID can't be changed after the contact is created.
//Every field rule comes from Validator, so the limits are only defined in one place
public final class Contact implements Entity {
    //Immutable Contact ID
    private final String contactId;

    //Updatable fields
    private String firstName;
    private String lastName;
    private String phone;
    private String address;

    //Checks the ID once, then uses update() so the field checks are only written once
    public Contact(String contactId, String firstName, String lastName, String phone, String address){
        this.contactId = Validator.requireId(contactId, "Contact ID");
        update(firstName, lastName, phone, address);
    }

    //Returns the contact ID
    @Override
    public String getId(){
        return contactId;
    }

    //Returns the first name
    public String getFirstName() {
        return firstName;
    }

    //Returns the last name
    public String getLastName() {
        return lastName;
    }

    //Returns the phone number
    public String getPhone() {
        return phone;
    }

    //Returns the address
    public String getAddress() {
        return address;
    }

    //Changes the first name. It is checked first, so a bad value leaves the old one in place
    public void setFirstName(String firstName) {
        this.firstName = checkFirstName(firstName);
    }

    //Changes the last name. It is checked first, so a bad value leaves the old one in place
    public void setLastName(String lastName) {
        this.lastName = checkLastName(lastName);
    }

    //Changes the phone number. It must be exactly 10 digits, or the old number is kept
    public void setPhone(String phone) {
        this.phone = Validator.requirePhone(phone);
    }

    //Changes the address. It is checked first, so a bad value leaves the old one in place
    public void setAddress(String address) {
        this.address = checkAddress(address);
    }

    //Changes every updatable field at once. All values are checked before
    //anything changes, so one bad value leaves the contact as it was
    public void update(String firstName, String lastName, String phone, String address){
        String checkedFirstName = checkFirstName(firstName);
        String checkedLastName = checkLastName(lastName);
        String checkedPhone = Validator.requirePhone(phone);
        String checkedAddress = checkAddress(address);

        this.firstName = checkedFirstName;
        this.lastName = checkedLastName;
        this.phone = checkedPhone;
        this.address = checkedAddress;
    }
    //First name is required and cannot be longer than 10 characters
    private static String checkFirstName(String value) {
        return Validator.requireText(value, "First name", Validator.MAX_PERSON_NAME_LENGTH);
    }

    //Last name is required and cannot be longer than 10 characters
    private static String checkLastName(String value) {
        return Validator.requireText(value, "Last name", Validator.MAX_PERSON_NAME_LENGTH);
    }

    //Address is required and cannot be longer than 30 characters
    private static String checkAddress(String value) {
        return Validator.requireText(value, "Address", Validator.MAX_ADDRESS_LENGTH);
    }

}


