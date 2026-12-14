package com.company.jsonlib.instrospectors;
// Complété par Aziz Soltani

import com.company.jsonlib.INF1035Json;
import com.company.jsonlib.fields.CollectionTypeFieldInfo;
import com.company.jsonlib.fields.FieldInfo;
import com.company.jsonlib.fields.ObjectTypeFieldInfo;
import com.company.jsonlib.fields.SimpleTypeFieldInfo;
import com.company.jsonlib.utils.Utils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

// Parent du Serialisator et du Deserialisator : analyse un type une seule fois
// et range ses champs dans les 5 collections de l'énoncé
public class TypeIntrospector {
    protected Class<?> type;
    protected INF1035Json json;
    protected List<FieldInfo> simpleFiels = new ArrayList<>();      // 1. simples
    protected List<FieldInfo> stringFields = new ArrayList<>();     // 2. String
    protected List<FieldInfo> objectFields = new ArrayList<>();     // 3. DTO
    protected List<FieldInfo> collectionFields = new ArrayList<>(); // 4. tableaux / collections
    protected List<FieldInfo> excludedFields = new ArrayList<>();   // 5. @Exclude

    protected TypeIntrospector(Class<?> type, INF1035Json json) {
        this.type = type;
        this.json = json;
        introspect();
    }

    /** Range chaque champ (parents compris, sauf les static). (Aziz Soltani) */
    private void introspect() {
        // les parents d'abord
        List<Class<?>> hierarchy = new ArrayList<>();
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            hierarchy.add(0, c);
        }

        for (Class<?> c : hierarchy) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }

                FieldInfo info = createFieldInfo(field);
                Class<?> fieldType = field.getType();

                if (info.isExcluded()) {
                    excludedFields.add(info);
                } else if (fieldType == String.class) {
                    stringFields.add(info);
                } else if (Utils.isSimpleType(fieldType)) {
                    simpleFiels.add(info);
                } else if (Utils.isCollectionType(fieldType)) {
                    collectionFields.add(info);
                } else {
                    objectFields.add(info);
                }
            }
        }
    }

    /** Crée le bon FieldInfo selon le type du champ. (Aziz Soltani) */
    private FieldInfo createFieldInfo(Field field) {
        Class<?> fieldType = field.getType();
        if (Utils.isSimpleType(fieldType)) {
            return new SimpleTypeFieldInfo(field);
        }
        if (Utils.isCollectionType(fieldType)) {
            return new CollectionTypeFieldInfo(field, json);
        }
        return new ObjectTypeFieldInfo(field, json);
    }

    public Class<?> getType() {
        return type;
    }

    /** Crée un objet vide (il faut un constructeur sans argument). (Aziz Soltani) */
    public static Object createInstance(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException(
                    "Impossible de créer un " + type.getName()
                            + " : il faut un constructeur sans argument.", e);
        }
    }
}
