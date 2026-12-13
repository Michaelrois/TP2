package com.company.test;
// Completer
public class ProgramDTO {
    private String name;
    private String code;
    private int domain;
    private boolean limited;
    private CoursDTO[] composition;

    // Constructeur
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
