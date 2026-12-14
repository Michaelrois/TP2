package com.company.jsonlib.utils;
// Aziz Soltani

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Notre propre lecteur JSON : {} -> Map, [] -> List, texte -> String,
// entier -> Long, décimal -> Double, true/false -> Boolean
public class JsonReader {

    private final String text;
    private int pos = 0; // prochain caractère à lire

    public JsonReader(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Le texte JSON est null.");
        }
        this.text = text;
    }

    /** Lit tout le texte (rien ne doit rester après). */
    public Object read() {
        Object value = readValue();
        skipBlanks();
        if (pos < text.length()) {
            throw error("caractères en trop après la fin du JSON");
        }
        return value;
    }

    /** Choisit quoi lire selon le premier caractère. */
    private Object readValue() {
        skipBlanks();
        if (pos >= text.length()) {
            throw error("le JSON se termine trop tôt");
        }
        char c = text.charAt(pos);
        switch (c) {
            case '{': return readObject();
            case '[': return readArray();
            case '"': return readString();
            case 't':
            case 'f':
            case 'n': return readKeyword();
            default:
                if (c == '-' || Character.isDigit(c)) {
                    return readNumber();
                }
                throw error("caractère inattendu '" + c + "'");
        }
    }

    /** Lit { "cle": valeur, ... } */
    private Map<String, Object> readObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        expect('{');
        skipBlanks();

        if (peek() == '}') { // objet vide
            pos++;
            return map;
        }

        while (true) {
            skipBlanks();
            if (peek() != '"') {
                throw error("une clé entre guillemets est attendue");
            }
            String key = readString();
            skipBlanks();
            expect(':');
            map.put(key, readValue());
            skipBlanks();

            if (peek() == ',') {
                pos++;
            } else {
                expect('}');
                return map;
            }
        }
    }

    /** Lit [ v1, v2, ... ] */
    private List<Object> readArray() {
        List<Object> list = new ArrayList<>();
        expect('[');
        skipBlanks();

        if (peek() == ']') { // tableau vide
            pos++;
            return list;
        }

        while (true) {
            list.add(readValue());
            skipBlanks();
            if (peek() == ',') {
                pos++;
            } else {
                expect(']');
                return list;
            }
        }
    }

    /** Lit un texte entre guillemets et décode les \n, \", \\uXXXX... */
    private String readString() {
        expect('"');
        StringBuilder sb = new StringBuilder();

        while (pos < text.length()) {
            char c = text.charAt(pos++);

            if (c == '"') {
                return sb.toString();
            }
            if (c != '\\') {
                sb.append(c);
                continue;
            }

            if (pos >= text.length()) {
                throw error("séquence d'échappement incomplète");
            }
            char escaped = text.charAt(pos++);
            switch (escaped) {
                case '"':
                case '\\':
                case '/': sb.append(escaped); break;
                case 'n': sb.append('\n'); break;
                case 'r': sb.append('\r'); break;
                case 't': sb.append('\t'); break;
                case 'b': sb.append('\b'); break;
                case 'f': sb.append('\f'); break;
                case 'u':
                    if (pos + 4 > text.length()) {
                        throw error("code \\u incomplet");
                    }
                    try {
                        sb.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16));
                    } catch (NumberFormatException e) {
                        throw error("code \\u invalide");
                    }
                    pos += 4;
                    break;
                default:
                    throw error("séquence d'échappement inconnue \\" + escaped);
            }
        }
        throw error("texte non fermé");
    }

    /** Lit true, false ou null. */
    private Object readKeyword() {
        if (text.startsWith("true", pos)) {
            pos += 4;
            return Boolean.TRUE;
        }
        if (text.startsWith("false", pos)) {
            pos += 5;
            return Boolean.FALSE;
        }
        if (text.startsWith("null", pos)) {
            pos += 4;
            return null;
        }
        throw error("mot-clé inconnu");
    }

    /** Lit un nombre : Long si entier, sinon Double. */
    private Object readNumber() {
        int start = pos;
        while (pos < text.length() && "+-0123456789.eE".indexOf(text.charAt(pos)) >= 0) {
            pos++;
        }
        String number = text.substring(start, pos);

        try {
            if (number.contains(".") || number.contains("e") || number.contains("E")) {
                return Double.parseDouble(number);
            }
            return Long.parseLong(number);
        } catch (NumberFormatException e) {
            throw error("nombre invalide : " + number);
        }
    }

    /** Vérifie le caractère attendu et avance. */
    private void expect(char expected) {
        if (peek() != expected) {
            throw error("'" + expected + "' attendu");
        }
        pos++;
    }

    /** Caractère courant (0 si on est à la fin). */
    private char peek() {
        return pos < text.length() ? text.charAt(pos) : 0;
    }

    /** Saute les espaces et retours à la ligne. */
    private void skipBlanks() {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
            pos++;
        }
    }

    /** Erreur avec la position du problème. */
    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException("JSON invalide (position " + pos + ") : " + message);
    }
}
