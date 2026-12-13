package com.company.jsonlib.instrospectors;
// Michael Sirois

import com.company.jsonlib.fields.CollectionTypeFieldInfo;
import com.company.jsonlib.fields.FieldInfo;
import com.company.jsonlib.fields.ObjectTypeFieldInfo;
import com.company.jsonlib.fields.SimpleTypeFieldInfo;
import com.company.jsonlib.INF1035Json;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;

public class Serialisator extends TypeIntrospector {
    // Attribut pour garder une reference de INF1935Json
    private INF1035Json json;

    public Serialisator(Object instance){
        this.json = json;
        // fill different inherited fields
        type = instance.getClass();
        simpleFiels = new ArrayList<>();
        objectFields = new ArrayList<>();
        collectionFields = new ArrayList<>();

        for(var field : type.getDeclaredFields()){
            if(isSimpleType(field)){
                simpleFiels.add(new SimpleTypeFieldInfo(field));
                continue;
            }
            if(isObjectType(field)){
                objectFields.add(new ObjectTypeFieldInfo(field));
                continue;
            }
            if(isCollectionType(field)){
                collectionFields.add(new CollectionTypeFieldInfo(field));
                continue;
            }

        }
    }

    // Methode privee pour savoir s'il s'agit du type simple
    private  boolean isSimpleType(Field field){
        return field.getType().isPrimitive()
                || field.getType().equals(String.class)
                || field.getType().equals(Number.class)
                || field.getType().equals(Boolean.class)
                || field.getType().equals(Character.class);
    }

    // Methode privee pour savoir s'il s'agit du type objet
    private boolean isObjectType(Field field) {
        return !field.getType().isPrimitive()
                && !Collection.class.isAssignableFrom(field.getType())
                && !field.getType().isArray();
    }

    // Methode privee pour savoir s'il s'agit du type collection
    private boolean isCollectionType(Field field) {
        return Collection.class.isAssignableFrom(field.getType())
                || field.getType().isArray();
    }

    public String toJson(Object instance){
        // Variable pour le jsonString
        StringBuilder jsonString = new StringBuilder("{");

        // Variable pour gerer les virgules
        boolean[] first = {true};

        // Pour chaque fieldInfo dans simpleFields
        for (FieldInfo fieldInfo : simpleFields) {
            appendFieldsToJson(jsonString, fieldInfo, instance, first);
        }

        // Pour chaque fieldInfo dans objectFields
        for (FieldInfo fieldInfo : objectFields) {
            appendFieldsToJson(jsonString, fieldInfo, instance, first);
        }

        // Pour chaque fieldInfo dans collectionFields
        for (FieldInfo fieldInfo : collectionFields) {
            appendFieldsToJson(jsonString, fieldInfo, instance, first);
        }

        jsonString.append("}");;

        return jsonString;
    }

    // Methode privee pour ajouter les fieldInfo au json
    private void appendFieldsToJson(StringBuilder jsonString,
                                    FieldInfo filedInfo,
                                    Object instance,
                                    boolean[] first) {

        // Si le champ est excle, on retourne
        if (fieldInfo.isExcluded()) return;

        // Si first est faux, on ajoute une virgule
        if (!first[0]) {
            jsonString.append(",");
        }

        // On ajoute la representation json du champ
        jsonString.append(filedInfo.toJson(instance));

        // On indique qu'un premier cas a ete trouve
        first[0] = false;
    }
}
