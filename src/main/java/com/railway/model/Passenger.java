package com.railway.model;

public class Passenger {
    private int passengerId;
    private String name;
    private int age;
    private String gender;      // 'M', 'F', or 'O'
    private String contact;
    private String email;

    // Constructor (for new passengers - without ID)
    public Passenger(String name, int age, String gender, String contact, String email) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.contact = contact;
        this.email = email;
    }

    // Constructor (for existing passengers - with ID)
    public Passenger(int passengerId, String name, int age, String gender, String contact, String email) {
        this.passengerId = passengerId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.contact = contact;
        this.email = email;
    }

    // Getters and Setters
    public int getPassengerId() { return passengerId; }
    public void setPassengerId(int passengerId) { this.passengerId = passengerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return name + " (" + age + ", " + gender + ") - " + contact;
    }
}