package main;

//The JSON body for updating a contact (PUT). There is no ID field because the ID can never change
public record ContactUpdateDto(String firstName, String lastName, String phone, String address) {
}
