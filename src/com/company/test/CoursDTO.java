package com.company.test;
// Completer
public class CoursDTO {
    private String code;
    private String name;
    private String description;
    private int maxStudents;

    // Constructeur
    public  CoursDTO(String code, String name, String description, int maxStudents) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.maxStudents = maxStudents;
    }

    // Les GETTERS
    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getMaxStudents() {
        return maxStudents;
    }
}
