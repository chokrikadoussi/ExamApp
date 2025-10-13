package com.chokri.utils;

/**
 * Classe utilitaire pour centraliser les validations courantes
 * et fournir des messages d'erreur cohérents en français.
 */
public class Validators {

    /**
     * Vérifie que la chaîne n'est pas null ou vide après suppression des espaces.
     * @param value La valeur à vérifier
     * @param fieldName Le nom du champ pour le message d'erreur
     * @return La chaîne d'origine si elle est valide
     * @throws IllegalArgumentException Si la valeur est null ou vide
     */
    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Le champ '" + fieldName + "' ne peut pas être vide.");
        }
        return value;
    }

    /**
     * Vérifie que la valeur entière est positive (> 0).
     * @param value La valeur à vérifier
     * @param fieldName Le nom du champ pour le message d'erreur
     * @return La valeur si elle est positive
     * @throws IllegalArgumentException Si la valeur n'est pas positive
     */
    public static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException("Le champ '" + fieldName + "' doit être positif.");
        }
        return value;
    }

    /**
     * Vérifie que la valeur entière est non négative (>= 0).
     * @param value La valeur à vérifier
     * @param fieldName Le nom du champ pour le message d'erreur
     * @return La valeur si elle est non négative
     * @throws IllegalArgumentException Si la valeur est négative
     */
    public static double requireNonNegative(double value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException("Le champ '" + fieldName + "' ne peut pas être négatif.");
        }
        return value;
    }

    /**
     * Vérifie qu'un objet n'est pas null.
     * @param value L'objet à vérifier
     * @param fieldName Le nom du champ pour le message d'erreur
     * @return L'objet s'il n'est pas null
     * @throws IllegalArgumentException Si l'objet est null
     */
    public static <T> T requireNonNull(T value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException("Le champ '" + fieldName + "' est requis.");
        }
        return value;
    }

    /**
     * Vérifie qu'une valeur est dans une plage spécifiée (inclusif).
     * @param value La valeur à vérifier
     * @param min La valeur minimale (inclusive)
     * @param max La valeur maximale (inclusive)
     * @param fieldName Le nom du champ pour le message d'erreur
     * @throws IllegalArgumentException Si la valeur n'est pas dans la plage
     */
    public static void requireInRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            throw new IllegalArgumentException("Le champ '" + fieldName + "' doit être entre " + min + " et " + max + ".");
        }
    }

    /**
     * Vérifie que la valeur double est positive (> 0).
     * @param value La valeur à vérifier
     * @param fieldName Le nom du champ pour le message d'erreur
     * @return La valeur si elle est positive
     * @throws IllegalArgumentException Si la valeur n'est pas positive
     */
    public static double requirePositive(double value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException("Le champ '" + fieldName + "' doit être positif.");
        }
        return value;
    }
}
