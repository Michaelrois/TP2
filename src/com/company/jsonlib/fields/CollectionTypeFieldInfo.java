package com.company.jsonlib.fields;
// Michael Sirois (constructeur, getValue, getName, toJson) - complété par Aziz Soltani

import com.company.jsonlib.INF1035Json;
import com.company.jsonlib.utils.Utils;
import com.company.jsonlib.instrospectors.Serialisator;
import com.company.jsonlib.instrospectors.TypeIntrospector;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

// Champ tableau (CoursDTO[], int[]...) ou collection (List, Set...)
public class CollectionTypeFieldInfo extends FieldInfo {

    private Serialisator reflector; // null pour les types simples
    private INF1035Json json;       // champ manquant ajouté (Aziz Soltani)

    public CollectionTypeFieldInfo(Field field, INF1035Json json) {
        super(field);
        this.json = json;
    }


    /** Valeur du champ. */
    Object getValue(Object instance){
        return readValue(instance);
    }

    /** Nom Java d'origine (sans l'alias). */
    public String getName() {

        return getField().getName();
    }


    /** La List lue devient un tableau ou une collection du bon type. (Aziz Soltani) */
    @Override
    public void setFieldValue(Object instance, Object value) {
        if (value == null) {
            writeValue(instance, null);
            return;
        }
        if (!(value instanceof List<?>)) {
            throw new IllegalArgumentException(
                    "Un tableau JSON est attendu pour le champ " + getOverridingName());
        }
        writeValue(instance, convertList((List<?>) value, getField().getGenericType()));
    }

    /** "nom": [ ... ] (modifié par Aziz Soltani) */
    @Override
    public String toJson(Object instance) {
        Object values = getValue(instance);

        if (values == null) {
            return jsonKey() + "null";
        }

        return jsonKey() + arrayToJson(values);
    }

    /** Écrit [v1,v2,...] pour un tableau ou une collection. (Aziz Soltani) */
    private String arrayToJson(Object values) {
        StringBuilder jsonString = new StringBuilder("[");
        boolean first = true; // pour les virgules

        if (values instanceof Collection<?>) {
            for (Object value : (Collection<?>) values) {
                if (!first) {
                    jsonString.append(",");
                }
                jsonString.append(valueToJson(value));
                first = false;
            }
        }
        else { // tableau Java
            int length = Array.getLength(values);

            for (int i = 0; i < length; i++) {
                if (!first) {
                    jsonString.append(",");
                }
                jsonString.append(valueToJson(Array.get(values, i)));
                first = false;
            }
        }

        jsonString.append("]");
        return jsonString.toString();
    }

    /** Écrit un élément : simple, sous-tableau ou DTO. (modifié par Aziz Soltani) */
    private String valueToJson(Object value) {
        if (value == null) {
            return "null";
        }
        if (Utils.isSimpleType(value.getClass())) {
            return Utils.simpleToJson(value);
        }
        if (Utils.isCollectionType(value.getClass())) {
            return arrayToJson(value);
        }
        reflector = json.getSerialisator(value);
        return reflector.toJson(value);
    }

    /** Construit le tableau ou la collection à partir de la List lue. (Aziz Soltani) */
    private Object convertList(List<?> raw, Type targetType) {
        Class<?> targetClass = rawClass(targetType);

        if (targetClass.isArray()) {
            Class<?> componentClass = targetClass.getComponentType();
            Type componentType = targetType instanceof GenericArrayType
                    ? ((GenericArrayType) targetType).getGenericComponentType()
                    : componentClass;

            Object array = Array.newInstance(componentClass, raw.size());
            for (int i = 0; i < raw.size(); i++) {
                Object element = convertElement(raw.get(i), componentType);
                // pas de null dans un int[], on laisse 0
                if (element != null || !componentClass.isPrimitive()) {
                    Array.set(array, i, element);
                }
            }
            return array;
        }

        // type des éléments : ce qu'il y a entre < >
        Type elementType = Object.class;
        if (targetType instanceof ParameterizedType) {
            elementType = ((ParameterizedType) targetType).getActualTypeArguments()[0];
        }

        Collection<Object> collection = newCollection(targetClass);
        for (Object element : raw) {
            collection.add(convertElement(element, elementType));
        }
        return collection;
    }

    /** Convertit un élément vers son type. (Aziz Soltani) */
    private Object convertElement(Object raw, Type elementType) {
        if (raw == null) {
            return null;
        }
        Class<?> elementClass = rawClass(elementType);
        if (Utils.isCollectionType(elementClass) && raw instanceof List<?>) {
            return convertList((List<?>) raw, elementType);
        }
        return json.convertValue(raw, elementClass);
    }

    /** Collection vide ; pour une interface (List, Set...) on prend une classe courante. (Aziz Soltani) */
    @SuppressWarnings("unchecked")
    private Collection<Object> newCollection(Class<?> type) {
        if (!type.isInterface() && !Modifier.isAbstract(type.getModifiers())) {
            return (Collection<Object>) TypeIntrospector.createInstance(type);
        }
        if (SortedSet.class.isAssignableFrom(type)) {
            return new TreeSet<>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new LinkedHashSet<>();
        }
        if (Queue.class.isAssignableFrom(type)) {
            return new LinkedList<>();
        }
        return new ArrayList<>();
    }

    /** List<CoursDTO> -> List, etc. (Aziz Soltani) */
    private static Class<?> rawClass(Type type) {
        if (type instanceof Class<?>) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return (Class<?>) ((ParameterizedType) type).getRawType();
        }
        if (type instanceof GenericArrayType) {
            Class<?> component = rawClass(((GenericArrayType) type).getGenericComponentType());
            return Array.newInstance(component, 0).getClass();
        }
        return Object.class;
    }
}
