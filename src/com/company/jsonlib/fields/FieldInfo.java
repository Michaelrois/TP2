package com.company.jsonlib.fields;
// Michael Sirois - complété par Aziz Soltani

import com.company.jsonlib.annotations.JsonField;
import com.company.jsonlib.annotations.Exclude;
import com.company.jsonlib.utils.Utils;
import java.lang.reflect.Field;

// Infos sur un champ d'un DTO : son nom JSON, s'il est exclu, comment le lire/écrire
public abstract class FieldInfo {


    private String overridingName;
    private boolean excluded;

    private Field field;

    public FieldInfo(Field field){
        this.field = field;

        // alias @JsonField sinon le nom du champ
        overridingName = field.isAnnotationPresent(JsonField.class)
                ? (field.getAnnotation(JsonField.class)).override()
                : field.getName();

        excluded = field.isAnnotationPresent(Exclude.class);

        // les champs sont private, on les ouvre une fois (Aziz Soltani)
        field.setAccessible(true);
    }

    // Les GETTERS
    public String getOverridingName() {
        return overridingName;
    }

    public Field getField() {
        return field;
    }

    public boolean isExcluded() {
        return excluded;
    }

    /** Lit la valeur du champ. (Aziz Soltani) */
    protected Object readValue(Object instance) {
        try {
            return field.get(instance);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Lecture impossible du champ " + field.getName(), e);
        }
    }

    /** Écrit la valeur dans le champ. (Aziz Soltani) */
    protected void writeValue(Object instance, Object value) {
        try {
            field.set(instance, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Écriture impossible du champ " + field.getName(), e);
        }
    }

    /** Début de la paire JSON :  "nom": (Aziz Soltani) */
    protected String jsonKey() {
        return "\"" + Utils.escapeJson(overridingName) + "\": ";
    }

    /** Désérialisation : met la valeur lue dans le champ. */
    public   abstract void setFieldValue(Object instance, Object value) ;

    /** Sérialisation : retourne "nom": valeur */
    public abstract  String toJson(Object instance);


}
