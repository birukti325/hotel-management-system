package com.sms.hotelmanagementsystem.model;

public class Guest {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String nationalId;

    public Guest(int id, String firstName, String lastName, String email, String phone, String nationalId) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.nationalId = nationalId;
    }

    public Guest(String firstName, String lastName, String email, String phone, String nationalId) {
        this(0, firstName, lastName, email, phone, nationalId);
    }


    public int getId()            { return id; }
    public String getFirstName()  { return firstName; }
    public String getLastName()   { return lastName; }
    public String getEmail()      { return email; }
    public String getPhone()      { return phone; }
    public String getNationalId() { return nationalId; }
    public String getFullName()   { return firstName + " " + lastName; }


    public void setId(int id)                  { this.id = id; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName)   { this.lastName = lastName; }
    public void setEmail(String email)         { this.email = email; }
    public void setPhone(String phone)         { this.phone = phone; }
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }

    @Override
    public String toString() { return getFullName(); }
}