
package com.studentmanagement;

public class Student {

    private int studentId;
    private String name;
    private String email;
    private String phone;
    private String course;
    private String city;

    // Constructor for adding student
    public Student(String name, String email, String phone,
                   String course, String city) {

        this.name = name;
        this.email = email;
        this.phone = phone;
        this.course = course;
        this.city = city;
    }

    // Constructor for retrieving student
    public Student(int studentId, String name, String email,
                   String phone, String course, String city) {

        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.course = course;
        this.city = city;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getCourse() {
        return course;
    }

    public String getCity() {
        return city;
    }
}
