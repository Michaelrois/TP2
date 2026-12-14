package com.company.test;
// Complété par Aziz Soltani

import com.company.jsonlib.annotations.Exclude;
import com.company.jsonlib.annotations.JsonField;

import java.util.ArrayList;
import java.util.List;

// Un étudiant : id exclu, prénom/nom renommés, liste de cours
public class StudentDTO {
    @Exclude
    private int id;
    @JsonField(override = "first name")
    private String firsName;
    @JsonField(override = "last name")
    private String lastName;
    private int age;
    private String gender;
    private List<CoursDTO> inscriptions;

    // constructeur vide pour le désérialiseur (Aziz Soltani)
    public StudentDTO() {
        this.inscriptions = new ArrayList<>();
    }

    // étudiant sans inscription au départ
    public StudentDTO(int id, String firsName, String lastName, int age, String gender) {
        this.id = id;
        this.firsName = firsName;
        this.lastName = lastName;
        this.age = age;
        this.gender = gender;
        this.inscriptions = new ArrayList<>();
    }

    // Les GETTERS

    public int getId() {
        return id;
    }

    public String getFirsName() {
        return firsName;
    }

    public String getLastName() {
        return lastName;
    }

    public int getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public List<CoursDTO> getInscriptions() {
        return inscriptions;
    }
}
