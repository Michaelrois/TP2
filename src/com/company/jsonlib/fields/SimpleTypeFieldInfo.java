package com.company.jsonlib.fields;
// Michael Sirois (toJson) - complété par Aziz Soltani

import com.company.jsonlib.utils.Utils;

import java.lang.reflect.Field;

// Champ simple : int, double, boolean, char, Integer..., String
public class SimpleTypeFieldInfo extends FieldInfo {

    public SimpleTypeFieldInfo(Field field){
        super(field);
    }

    /** Convertit puis range la valeur ; null dans un primitif = on ne touche pas. (Aziz Soltani) */
    @Override
    public void setFieldValue(Object instance, Object value) {
        Class<?> type = getField().getType();
        Object converted = Utils.toSimpleValue(value, type);

        if (converted == null && type.isPrimitive()) {
            return;
        }
        writeValue(instance, converted);
    }

    /** "nom": valeur (modifié par Aziz Soltani) */
    @Override
    public String toJson(Object instance) {
        return jsonKey() + Utils.simpleToJson(readValue(instance));
    }
}
