package com.company.jsonlib.instrospectors;
// Complété par Aziz Soltani

import com.company.jsonlib.INF1035Json;
import com.company.jsonlib.fields.FieldInfo;
import com.company.jsonlib.utils.JsonReader;

import java.util.List;
import java.util.Map;

// Reconstruit les objets d'un type de DTO à partir du JSON
public class Deserialisator extends TypeIntrospector {

    /** Analyse le représentant reçu. (modifié par Aziz Soltani) */
    public Deserialisator(Object dto, INF1035Json json) {
        super(dto.getClass(), json);
    }

    /** Texte JSON -> objet. (Aziz Soltani) */
    public <T> T toDTO(String jsonText, Class<T> dtoType) {
        Object contenu = new JsonReader(jsonText).read();

        if (contenu == null) {
            return null;
        }

        if (!(contenu instanceof Map<?, ?>)) {
            throw new IllegalArgumentException(
                    "Un objet JSON { ... } est attendu pour créer un " + dtoType.getSimpleName());
        }

        return dtoType.cast(build((Map<?, ?>) contenu));
    }

    /** Crée l'objet et remplit ses champs (sert aussi pour les objets imbriqués). (Aziz Soltani) */
    public Object build(Map<?, ?> valeurs) {
        Object dto = createInstance(type);

        remplirChamps(dto, valeurs, simpleFiels);
        remplirChamps(dto, valeurs, stringFields);
        remplirChamps(dto, valeurs, objectFields);
        remplirChamps(dto, valeurs, collectionFields);
        // excludedFields : on n'y touche pas

        return dto;
    }

    /** Cherche chaque champ dans le JSON (par son alias) et le remplit. */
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
}
