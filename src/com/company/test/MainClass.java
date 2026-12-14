package com.company.test;

// Commentaires : Aziz Soltani
import com.company.jsonlib.INF1035Json;

// Démo : 6 tests, une exception explique ce qui ne marche pas
public class MainClass {

    private static final int CODE_ETUDIANT = 0; // Remplacer par ton code étudiant

    // lance les 6 tests
    public static void main(String[] args) {
        INF1035Json json = new INF1035Json();

        System.out.println("INF1035 - Démonstration du sérialiseur JSON");
        System.out.println("Ange Nana - Code étudiant : " + CODE_ETUDIANT);

        testerSerialisationCours(json);
        testerDeserialisationCours(json);
        testerAnnotationsEtudiant(json);
        testerInscriptions(json);
        testerCompositionProgramme(json);
        testerAllerRetourProgramme(json);

        System.out.println("\nLes six tests ont réussi.");
    }

    // 1. cours -> JSON
    private static void testerSerialisationCours(INF1035Json json) {
        System.out.println("\n1. Sérialisation d'un cours");

        CoursDTO cours = new CoursDTO(
                "INF1035", "Concepts avancés en objet", "Java et JSON", 30);

        String resultat = json.toJson(cours);

        System.out.println(resultat);
        verifier(resultat.contains("\"maxStudents\""),
                "La clé maxStudents est absente.");
    }

    // 2. JSON -> cours (virgule dans un texte)
    private static void testerDeserialisationCours(INF1035Json json) {
        System.out.println("\n2. Désérialisation d'un cours");

        String texte = "{\"code\":\"INF1035\","
                + "\"name\":\"Concepts avancés en objet\","
                + "\"description\":\"Java, objets et JSON\","
                + "\"maxStudents\":30}";

        CoursDTO cours = json.toDTO(CoursDTO.class, texte);

        verifier("INF1035".equals(cours.getCode()), "Le code du cours est incorrect.");
        verifier("Java, objets et JSON".equals(cours.getDescription()),
                "La description doit conserver la virgule.");
        verifier(cours.getMaxStudents() == 30, "La capacité attendue est 30.");

        System.out.println(cours.getCode() + " - " + cours.getDescription());
    }

    // 3. @JsonField et @Exclude
    private static void testerAnnotationsEtudiant(INF1035Json json) {
        System.out.println("\n3. Renommage et exclusion des champs");

        StudentDTO etudiante = new StudentDTO(CODE_ETUDIANT, "Ange", "Nana", 25, "F");
        String resultat = json.toJson(etudiante);

        System.out.println(resultat);
        verifier(resultat.contains("\"first name\""), "L'alias du prénom est absent.");
        verifier(resultat.contains("\"last name\""), "L'alias du nom est absent.");
        verifier(!resultat.contains("\"id\""), "L'identifiant doit être exclu.");

        StudentDTO copie = json.toDTO(StudentDTO.class, resultat);
        verifier("Ange".equals(copie.getFirsName()), "Le prénom a été mal reconstruit.");
        verifier("Nana".equals(copie.getLastName()), "Le nom a été mal reconstruit.");
    }

    // 4. aller-retour d'une List de cours
    private static void testerInscriptions(INF1035Json json) {
        System.out.println("\n4. Aller-retour d'une liste d'inscriptions");

        StudentDTO etudiante = new StudentDTO(CODE_ETUDIANT, "Ange", "Nana", 25, "F");
        etudiante.getInscriptions().add(
                new CoursDTO("INF1035", "Concepts avancés en objet", "Java et JSON", 30));

        String resultat = json.toJson(etudiante);
        StudentDTO copie = json.toDTO(StudentDTO.class, resultat);

        verifier(copie.getInscriptions() != null && copie.getInscriptions().size() == 1,
                "Une inscription est attendue.");
        verifier("INF1035".equals(copie.getInscriptions().get(0).getCode()),
                "Le cours de la liste a été mal reconstruit.");

        System.out.println("Cours retrouvé : " + copie.getInscriptions().get(0).getCode());
    }

    // 5. tableau CoursDTO[] depuis le JSON
    private static void testerCompositionProgramme(INF1035Json json) {
        System.out.println("\n5. Reconstruction d'un tableau de cours");

        ProgramDTO programme = lireProgramme(json);
        CoursDTO[] cours = programme.getComposition();

        verifier(programme.getDomain() == 200, "Le domaine attendu est 200.");
        verifier(cours != null && cours.length == 2, "Deux cours sont attendus.");
        verifier("INF1035".equals(cours[0].getCode()), "Le premier cours est incorrect.");
        verifier("INF1006".equals(cours[1].getCode()), "Le deuxième cours est incorrect.");

        System.out.println("Nombre de cours retrouvés : " + cours.length);
    }

    // 6. aller-retour d'un programme complet
    private static void testerAllerRetourProgramme(INF1035Json json) {
        System.out.println("\n6. Aller-retour d'un programme");

        ProgramDTO programme = lireProgramme(json);
        String resultat = json.toJson(programme);
        ProgramDTO copie = json.toDTO(ProgramDTO.class, resultat);

        verifier("7084".equals(copie.getCode()), "Le code du programme a changé.");
        verifier(copie.isLimited(), "Le programme doit rester à capacité limitée.");
        verifier(copie.getComposition() != null && copie.getComposition().length == 2,
                "Le tableau reconstruit doit contenir deux cours.");
        verifier(copie.getComposition()[1].getMaxStudents() == 40,
                "La capacité du deuxième cours a changé.");

        System.out.println(resultat);
    }

    // programme de test écrit à la main
    private static ProgramDTO lireProgramme(INF1035Json json) {
        String texte = "{\"name\":\"Informatique\",\"code\":\"7084\","
                + "\"domain\":200,\"limited\":true,\"composition\":["
                + "{\"code\":\"INF1035\",\"name\":\"Concepts avancés en objet\","
                + "\"description\":\"Java et JSON\",\"maxStudents\":30},"
                + "{\"code\":\"INF1006\",\"name\":\"Analyse et modélisation\","
                + "\"description\":\"Modélisation UML\",\"maxStudents\":40}]}";

        return json.toDTO(ProgramDTO.class, texte);
    }

    // stoppe avec un message si ça échoue
    private static void verifier(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}