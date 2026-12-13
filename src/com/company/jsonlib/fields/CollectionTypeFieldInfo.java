package com.company.jsonlib.fields;
// Michael Sirois (constructeur, getValue, getName, toJson)

import com.company.jsonlib.INF1035Json;
import com.company.jsonlib.utils.Utils;
import com.company.jsonlib.instrospectors.Serialisator;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.Collection;

public class CollectionTypeFieldInfo extends FieldInfo {

    private Serialisator reflector; // may be null for simple types
    // Une variable pour garder une reference de INF1035Json

    public CollectionTypeFieldInfo(Field field, INF1035Json json) {
        super(field);
        this.json = json;
    }


    Object getValue(Object instance){
        // On recupere le champs et on le rends accessible
        Field field = getField();
        field.setAccessible(true);

        try {
            return field.get(instance);
        } catch (IllegalAccessException e ) {
            throw new RuntimeException(e);
        }
    }

    // Methode pour obtenir le nom d'origine
    public String getName() {

        return getField().getName();
    }


    @Override
    public void setFieldValue(Object instance, Object value) {

    }

    @Override
    public String toJson(Object instance) {
        // Variable string de retour
        String jsonString = "[";

        // On recupere la valeur du champs et on le rends accessible
        Object values = getValue(instance);

        // Si la valeur est null, on retourne le nom du champs + null
        if (values == null) {
            return "\"" + getOverridingName() + "\": null";
        }

        // Variable permettant de gerer les virgules
        boolean first = true;

        // Si values est une collection
        if (values instanceof Collection<?>) {
            // Pour chaque valeur
            for (Object value : (Collection<?>) values) {
                // Si first est faux on ajoute une virgule
                if (!first) {
                    jsonString += ",";
                }

                jsonString += valueToJson(value, json);

                first = false;
            }
        }
        // Si la valeur est un Array
        else if (values.getClass().isArray()) {
            // La longueur de l'array
            int length = Array.getLength(values);

            // Pour chaque valeur de l'array
            for (int i = 0; i < length; i++) {
                // On recupere la valeur
                Object value = Array.get(values, i);

                // Si firts est faux, on ajoute une virgule
                if (!first) {
                    jsonString += ",";
                }

                jsonString += valueToJson(value, json);

                first = false;
            }
        }

        // On ferme l'Array
        jsonString += "]";

        // On retourne le nom du champs et son contenu
        return "\"" + getOverridingName() + "\": " + jsonString;
    }

    // Methode privee pour etre plus DRY (don't repeat yourself)
    private String valueToJson(Object value, INF1035Json json) {
        // Si la valeur est null on return null
        if (value == null) {
            return "null";
        }
        // Si c'est un String
        else if (value instanceof String) {
            return "\"" + Utils.escapeJson((String) value) + "\"";
        }
        // Si c'est un nombre ou un booleen
        else if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        // Si c'est un caractere
        else if (value instanceof Character) {
            return "\"" + Utils.escapeJson(String.valueOf(value)) + "\"";
        }
        else {
            reflector = json.getSerialisator(value);

            return reflector.toJson(value);
        }
    }
}
