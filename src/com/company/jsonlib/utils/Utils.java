package com.company.jsonlib.utils;
// Michael Sirois (escapeJson) - complété par Aziz Soltani

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collection;

// Petites méthodes utiles un peu partout dans la librairie
public class Utils {

    /** Échappe les caractères spéciaux d'un texte JSON. (modifié par Aziz Soltani) */
    static public String escapeJson(String text) {
        StringBuilder result = new StringBuilder();

        for (char c : text.toCharArray()) {
            switch (c) {
                case '"':  result.append("\\\""); break;
                case '\\': result.append("\\\\"); break;
                case '\n': result.append("\\n");  break;
                case '\r': result.append("\\r");  break;
                case '\t': result.append("\\t");  break;
                case '\b': result.append("\\b");  break;
                case '\f': result.append("\\f");  break;
                default:
                    // autres caractères invisibles -> \\uXXXX
                    if (c < 0x20) {
                        result.append(String.format("\\u%04x", (int) c));
                    } else {
                        result.append(c);
                    }
            }
        }

        return result.toString();
    }

    /** Primitif, wrapper (Integer...) ou String ? (Aziz Soltani) */
    public static boolean isSimpleType(Class<?> type) {
        return type.isPrimitive()
                || type == String.class
                || Number.class.isAssignableFrom(type)
                || type == Boolean.class
                || type == Character.class;
    }

    /** Tableau ou collection ? (Aziz Soltani) */
    public static boolean isCollectionType(Class<?> type) {
        return type.isArray() || Collection.class.isAssignableFrom(type);
    }

    /** Écrit une valeur simple en JSON. (Aziz Soltani) */
    public static String simpleToJson(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof String || value instanceof Character) {
            return "\"" + escapeJson(String.valueOf(value)) + "\"";
        }
        // NaN et l'infini n'existent pas en JSON
        if (value instanceof Double && !Double.isFinite((Double) value)) {
            return "null";
        }
        if (value instanceof Float && !Float.isFinite((Float) value)) {
            return "null";
        }
        return value.toString();
    }

    /** Convertit une valeur lue vers le type du champ (ex. Long -> int). (Aziz Soltani) */
    public static Object toSimpleValue(Object raw, Class<?> target) {
        if (raw == null) {
            return null;
        }
        Class<?> type = wrap(target);

        if (type == String.class) {
            return raw.toString();
        }
        if (type == Character.class) {
            String text = raw.toString();
            return text.isEmpty() ? null : text.charAt(0);
        }
        if (type == Boolean.class) {
            return raw instanceof Boolean ? raw : Boolean.parseBoolean(raw.toString());
        }
        if (Number.class.isAssignableFrom(type)) {
            // on accepte aussi un nombre écrit en texte ("30")
            Number n = raw instanceof Number ? (Number) raw : new BigDecimal(raw.toString().trim());

            if (type == Integer.class)    return n.intValue();
            if (type == Long.class)       return n.longValue();
            if (type == Double.class)     return n.doubleValue();
            if (type == Float.class)      return n.floatValue();
            if (type == Short.class)      return n.shortValue();
            if (type == Byte.class)       return n.byteValue();
            if (type == BigDecimal.class) return new BigDecimal(n.toString());
            if (type == BigInteger.class) return new BigDecimal(n.toString()).toBigInteger();
        }
        if (type.isInstance(raw)) {
            return raw;
        }
        throw new IllegalArgumentException(
                "Impossible de convertir " + raw + " en " + target.getSimpleName());
    }

    /** int -> Integer, double -> Double, etc. (Aziz Soltani) */
    private static Class<?> wrap(Class<?> type) {
        if (!type.isPrimitive()) return type;
        if (type == int.class)     return Integer.class;
        if (type == long.class)    return Long.class;
        if (type == double.class)  return Double.class;
        if (type == float.class)   return Float.class;
        if (type == boolean.class) return Boolean.class;
        if (type == char.class)    return Character.class;
        if (type == short.class)   return Short.class;
        if (type == byte.class)    return Byte.class;
        return type;
    }
}
