package com.company.jsonlib;
// Complété par Aziz Soltani

import com.company.jsonlib.instrospectors.Deserialisator;
import com.company.jsonlib.instrospectors.Serialisator;
import com.company.jsonlib.instrospectors.TypeIntrospector;
import com.company.jsonlib.utils.Utils;

import java.util.HashMap;
import java.util.Map;

// Point d'entrée : toJson(objet) et toDTO(Classe, json)
public class INF1035Json {

    // un Serialisator par type déjà vu
    private HashMap<Class<?>, TypeIntrospector> registry;

    // un Deserialisator par type déjà vu
    private HashMap<Class<?>, Deserialisator> deserialisators;

    public INF1035Json() {
        registry = new HashMap<>();
        deserialisators = new HashMap<>();
    }

    /** Objet -> JSON. (modifié par Aziz Soltani) */
    public String toJson(Object o) {
        if (o == null) {
            return "null";
        }
        return getSerialisator(o).toJson(o);
    }

    /** Ancienne signature du squelette, gardée au cas où. Utilisez toDTO(Class, String). */
    @Deprecated
    public <T> Class<T> toDTO(String jsonString, Class<T> toType) {
        toDTO(toType, jsonString);
        return toType;
    }

    /** JSON -> objet du type demandé. (modifié par Aziz Soltani) */
    public <T> T toDTO(Class<T> dtoType, String json) {
        return getDeserialisator(dtoType).toDTO(json, dtoType);
    }

    /** Serialisator du type (créé la première fois seulement). (Aziz Soltani) */
    public Serialisator getSerialisator(Object instance) {
        Serialisator serialisator = (Serialisator) registry.get(instance.getClass());
        if (serialisator == null) {
            serialisator = new Serialisator(instance, this);
            registry.put(instance.getClass(), serialisator);
        }
        return serialisator;
    }

    /** Deserialisator du type, créé à partir d'un représentant vide. (Aziz Soltani) */
    public Deserialisator getDeserialisator(Class<?> dtoType) {
        Deserialisator deserialisator = deserialisators.get(dtoType);
        if (deserialisator == null) {
            Object representant = TypeIntrospector.createInstance(dtoType);
            deserialisator = new Deserialisator(representant, this);
            deserialisators.put(dtoType, deserialisator);
        }
        return deserialisator;
    }

    /** Valeur lue -> type Java (simple converti, Map -> DTO). (Aziz Soltani) */
    public Object convertValue(Object raw, Class<?> target) {
        if (raw == null) {
            return null;
        }
        if (Utils.isSimpleType(target)) {
            return Utils.toSimpleValue(raw, target);
        }
        if (target == Object.class) {
            return raw; // pas de type précis, on garde tel quel
        }
        if (raw instanceof Map<?, ?>) {
            return getDeserialisator(target).build((Map<?, ?>) raw);
        }
        throw new IllegalArgumentException(
                "Un objet JSON { ... } est attendu pour le type " + target.getSimpleName());
    }
}
