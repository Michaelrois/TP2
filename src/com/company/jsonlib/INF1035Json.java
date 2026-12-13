package com.company.jsonlib;

import com.company.jsonlib.instrospectors.Deserialisator;
import com.company.jsonlib.instrospectors.Serialisator;
import com.company.jsonlib.instrospectors.TypeIntrospector;

import java.util.HashMap;
import java.util.StringTokenizer;

public class INF1035Json {

    // Permet d'éviter d'analyser un type plusieurs fois.
    private HashMap<Class<?>, TypeIntrospector> registry;

    // Conserve un désérialiseur par type de DTO.
    private final HashMap<Class<?>, Deserialisator> deserialisators = new HashMap<>();

    public INF1035Json() {
        registry = new HashMap<>();
    }

    public String toJson(Object o) {
        String json = "";
        Serialisator serialisator = (Serialisator) registry
                .computeIfAbsent(o.getClass(), k -> new Serialisator(o));

        json = serialisator.toJson(o);
        return json;
    }

    // Signature du squelette fourni.
    public <T> Class<T> toDTO(String jsonString, Class<T> toType) {
        StringTokenizer tokenizer = new StringTokenizer(jsonString, " ;,:{}");

        toDTO(toType, jsonString);
        return toType;
    }

    // Signature demandée dans l'énoncé.
    public <T> T toDTO(Class<T> dtoType, String json) {
        Deserialisator deserialisator = deserialisators.computeIfAbsent(
                dtoType,
                type -> new Deserialisator(creerDto(type))
        );

        return deserialisator.toDTO(json, dtoType);
    }

    private Object creerDto(Class<?> dtoType) {
        try {
            return dtoType.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException(
                    "Impossible de créer un DTO de type " + dtoType.getName(), e);
        }
    }
}