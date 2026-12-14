package com.company.test;
// Complété par Aziz Soltani

// Un programme et ses cours (tableau)
public class ProgramDTO {
    private String name;
    private String code;
    private int domain;
    private boolean limited;
    private CoursDTO[] composition;

    // constructeur vide pour le désérialiseur (Aziz Soltani)
    public ProgramDTO() {
        this.composition = new CoursDTO[0];
    }

    // programme sans cours au départ
    public ProgramDTO (String name, String code, int domain,
                       boolean limited) {
        this.name = name;
        this.code = code;
        this.domain = domain;
        this.limited = limited;
        this.composition = new CoursDTO[0];
    }

    // Les GETTERS

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public int getDomain() {
        return domain;
    }

    public boolean isLimited() {
        return limited;
    }

    public CoursDTO[] getComposition() {
        return composition;
    }
}
