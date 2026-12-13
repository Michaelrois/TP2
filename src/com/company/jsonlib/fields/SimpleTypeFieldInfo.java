package com.company.jsonlib.fields;
// Michael Sirois (toJson)

import java.lang.reflect.Field;

public class SimpleTypeFieldInfo extends FieldInfo {

    public SimpleTypeFieldInfo(Field field){
        super(field);
    }

    @Override
    public void setFieldValue(Object instance, Object value) {

    }

    @Override
    public String toJson(Object instance) {
        // Variable pour la chaine jsonString
        String jsonString;

        // On recupere le champ et on le rends accessible
        Field field = getField();
        field.setAccessible(true);

        try {
            // On recupere la valeur du champ et son nom
            Object value = field.get(instance);
            String fieldName = "\"" + getOverridingName() + "\"";

            // Si la valeur est null on retourne le nom du champ
            if (value == null) {
                return fieldName + ": null";
            }

            // Si la value est un string on ajoute des guillemets
            if (value instanceof String) {
                value = "\"" + Utils.escapeJson((String) value) + "\"";
            }

            // On construit la string de sortie
            jsonString = fieldName + ": " + value;
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        return jsonString;
    }
}
