package com.company.jsonlib.instrospectors;

import com.company.jsonlib.INF1035Json;
import com.company.jsonlib.fields.CollectionTypeFieldInfo;
import com.company.jsonlib.fields.FieldInfo;
import com.company.jsonlib.fields.ObjectTypeFieldInfo;
import com.company.jsonlib.fields.SimpleTypeFieldInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class Deserialisator extends TypeIntrospector {

    public Deserialisator(Object dto) {
        type = dto.getClass();

        simpleFiels = new ArrayList<>();
        objectFields = new ArrayList<>();
        collectionFields = new ArrayList<>();

        // Les objets imbriqués passent par la même bibliothèque JSON.
        INF1035Json json = new INF1035Json();

        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                continue;
            }

            Class<?> fieldType = field.getType();

            if (estTypeSimple(fieldType)) {
                simpleFiels.add(new SimpleTypeFieldInfo(field));
            } else if (fieldType.isArray()
                    || Collection.class.isAssignableFrom(fieldType)) {
                collectionFields.add(new CollectionTypeFieldInfo(field, json));
            } else {
                objectFields.add(new ObjectTypeFieldInfo(field, json));
            }
        }
    }

    public <T> T toDTO(String json, Class<T> dtoType) {
        Object contenu = new JsonReader(json).read();

        if (contenu == null) {
            return null;
        }

        if (!(contenu instanceof Map<?, ?>)) {
            throw new IllegalArgumentException("Un objet JSON est attendu.");
        }

        T dto = creerDTO(dtoType);
        Map<?, ?> valeurs = (Map<?, ?>) contenu;

        remplirChamps(dto, valeurs, simpleFiels);
        remplirChamps(dto, valeurs, objectFields);
        remplirChamps(dto, valeurs, collectionFields);

        return dto;
    }

    private boolean estTypeSimple(Class<?> fieldType) {
        return fieldType.isPrimitive()
                || fieldType == String.class
                || Number.class.isAssignableFrom(fieldType)
                || fieldType == Boolean.class
                || fieldType == Character.class;
    }

    private void remplirChamps(
            Object dto, Map<?, ?> valeurs, List<FieldInfo> champs) {

        for (FieldInfo champ : champs) {
            if (champ.isExcluded()) {
                continue;
            }

            String nomJson = champ.getOverridingName();

            if (valeurs.containsKey(nomJson)) {
                champ.setFieldValue(dto, valeurs.get(nomJson));
            }
        }
    }

    private <T> T creerDTO(Class<T> dtoType) {
        try {
            return dtoType.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException(
                    "Impossible de créer le DTO " + dtoType.getName()
                            + ". Vérifie son constructeur public sans argument.",
                    e
            );
        }
    }
}