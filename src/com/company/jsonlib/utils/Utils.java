package com.company.jsonlib.utils;
// Michael Sirois

// Classe pour methodes utilitaires static
public class Utils {

    // Methode pour gerer les caracteres speciaux
    static public String escapeJson(String text) {
        // Variable StringBuilder pour le resultat
        StringBuilder result = new StringBuilder();

        // Pour chaque caractere du text
        for (char c : text.toCharArray()) {

            if (c == '"') {
                result.append("\\\"");
            }
            else if (c == '\\') {
                result.append("\\\\");
            }
            else {
                result.append(c);
            }
        }

        return result.toString();
    }
}