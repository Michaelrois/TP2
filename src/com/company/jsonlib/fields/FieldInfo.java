package com.company.jsonlib.fields;
// Michael Sirois

import com.company.jsonlib.annotations.JsonField;
import com.company.jsonlib.annotations.Exclude;
import java.lang.reflect.Field;


public abstract class FieldInfo {


    private String overridingName;
    private boolean excluded;

    private Field field;

    public FieldInfo(Field field){
        this.field = field;

        // Si JsonField est present on recupere la override
        // sinon on recupere le nom du field
        overridingName = field.isAnnotationPresent(JsonField.class)
                ? (field.getAnnotation(JsonField.class)).override()
                : field.getName();

        // Si Exclude est present, excluded egale true, sinon false;
        excluded = field.isAnnotationPresent(Exclude.class);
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

    // for deserialisation purpose
    public   abstract void setFieldValue(Object instance, Object value) ;

    // for serialisation purpose
    public abstract  String toJson(Object instance);


}
