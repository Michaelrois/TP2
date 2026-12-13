package com.company.jsonlib.fields;
// Michael Sirois (toJson)
import com.company.jsonlib.INF1035Json;
import com.company.jsonlib.instrospectors.Serialisator;

import java.lang.reflect.Field;

public class ObjectTypeFieldInfo extends FieldInfo {
    // Attribut pour conserver la reference a INF1035Json
    private INF1035Json json;
    private Serialisator reflector;

    public ObjectTypeFieldInfo(Field field, INF1035Json json) {
        super(field);
        this.json = json;
    }


    @Override
    public void setFieldValue(Object instance, Object value) {

    }

    @Override
    public String toJson(Object instance) {
        // On recupere le champ et on le rends accessible
        Field field = getField();
        field.setAccessible(true);

        try {
            // On recupere la valeur du champs et son nom
            Object value = field.get(instance);
            String fieldName = "\"" + getOverridinfName() + "\"";

            // Si la valeur est null on retourne le nom du champ
            if (value == null) {
                return fieldName + ": null";
            }

            // On recupere le serialisator et on le conserve dans reflector
            reflector = json.getSerialisator(value);

            return fieldName + ": " + refelctor.toJson(value);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
