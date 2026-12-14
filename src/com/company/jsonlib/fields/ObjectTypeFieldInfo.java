package com.company.jsonlib.fields;
// Michael Sirois (toJson) - complété par Aziz Soltani
import com.company.jsonlib.INF1035Json;
import com.company.jsonlib.instrospectors.Serialisator;

import java.lang.reflect.Field;

// Champ qui contient un autre DTO
public class ObjectTypeFieldInfo extends FieldInfo {
    private INF1035Json json;
    private Serialisator reflector;

    public ObjectTypeFieldInfo(Field field, INF1035Json json) {
        super(field);
        this.json = json;
    }

    /** La Map lue devient un objet du type du champ. (Aziz Soltani) */
    @Override
    public void setFieldValue(Object instance, Object value) {
        writeValue(instance, json.convertValue(value, getField().getType()));
    }

    /** "nom": {...} ou "nom": null (corrigé par Aziz Soltani) */
    @Override
    public String toJson(Object instance) {
        Object value = readValue(instance);

        if (value == null) {
            return jsonKey() + "null";
        }

        // on laisse le Serialisator du type faire le travail
        reflector = json.getSerialisator(value);

        return jsonKey() + reflector.toJson(value);
    }
}
