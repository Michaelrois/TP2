package com.company.test;
// Complété par Aziz Soltani

// Un cours
public class CoursDTO {
    private String code;
    private String name;
    private String description;
    private int maxStudents;

    // constructeur vide pour le désérialiseur (Aziz Soltani)
    public CoursDTO() {
    }

    // constructeur complet
    public  CoursDTO(String code, String name, String description, int maxStudents) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.maxStudents = maxStudents;
    }

    // Les GETTERS

    // ex. INF1035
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
