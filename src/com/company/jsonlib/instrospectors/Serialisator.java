package com.company.jsonlib.instrospectors;
// Michael Sirois - corrigé par Aziz Soltani

import com.company.jsonlib.fields.FieldInfo;
import com.company.jsonlib.INF1035Json;

import java.util.List;

// Sérialise les objets d'un type de DTO (un seul par type, voir INF1035Json)
public class Serialisator extends TypeIntrospector {

    /** (corrigé par Aziz Soltani : le paramètre json manquait) */
    public Serialisator(Object instance, INF1035Json json){
        super(instance.getClass(), json);
    }

    /** Objet -> { ... }. Les champs exclus ne sont jamais écrits. (corrigé par Aziz Soltani) */
    public String toJson(Object instance){
        if (instance == null) {
            return "null";
        }

        StringBuilder jsonString = new StringBuilder("{");
        boolean[] first = {true}; // pour les virgules

        appendAll(jsonString, simpleFiels, instance, first);
        appendAll(jsonString, stringFields, instance, first);
        appendAll(jsonString, objectFields, instance, first);
        appendAll(jsonString, collectionFields, instance, first);

        jsonString.append("}");

        return jsonString.toString();
    }

    /** Ajoute tous les champs d'une liste. (Aziz Soltani) */
    private void appendAll(StringBuilder jsonString, List<FieldInfo> fields,
                           Object instance, boolean[] first) {
        for (FieldInfo fieldInfo : fields) {
            appendFieldsToJson(jsonString, fieldInfo, instance, first);
        }
    }

    /** Ajoute un champ, avec une virgule devant si besoin. */
    private void appendFieldsToJson(StringBuilder jsonString,
                                    FieldInfo fieldInfo,
                                    Object instance,
                                    boolean[] first) {

        if (fieldInfo.isExcluded()) return;

        if (!first[0]) {
            jsonString.append(",");
        }

        jsonString.append(fieldInfo.toJson(instance));

        first[0] = false;
    }
}
