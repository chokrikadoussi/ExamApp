package com.chokri.model.question;

import com.chokri.utils.Validators;

/**
 * Classe représentant une question numérique avec une marge d'erreur.
 * Hérite de la classe Question.
 *
 * @author Chokri Kadoussi
 * @since 2025-09-14
 */
public class QuestionNum extends Question {

    private double answer;
    private double marginOfError;

    /**
     * Constructeur par défaut (nécessaire pour Jackson).
     */
    public QuestionNum() {}

    /**
     * Constructeur avec paramètres.
     * @param title Titre de la question
     * @param answer Réponse correcte
     * @param marginOfError Marge d'erreur acceptable
     * @param points Points attribués pour une réponse correcte
     */
    public QuestionNum(String title, double answer, double marginOfError, int points) {
        super(title, points);
        this.answer = answer;
        setMarginOfError(marginOfError);
    }

    public double getMarginOfError() {
        return this.marginOfError;
    }

    /**
     * Définit la marge d'erreur acceptable.
     * @param marginOfError Marge d'erreur (doit être positive)
     * @throws IllegalArgumentException si la marge d'erreur n'est pas positive
     */
    public void setMarginOfError(double marginOfError) {
        this.marginOfError = Validators.requireNonNegative(marginOfError, "Marge d'erreur");
    }

    public double getAnswer() {
        return this.answer;
    }

    public void setAnswer(double answer) {
        this.answer = answer;
    }

    /**
     * Vérifie si la réponse fournie par l'utilisateur est correcte en tenant compte de la marge d'erreur.
     * @param userAnswer La réponse fournie par l'utilisateur sous forme de chaîne.
     * @return true si la réponse est correcte dans la marge d'erreur, false sinon.
     * @throws IllegalArgumentException si la réponse n'est pas un nombre valide.
     */
    @Override
    public boolean checkAnswer(String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) {
            return false;
        }
        try {
            double userValue = Double.parseDouble(userAnswer.trim());
            return Math.abs(userValue - answer) <= marginOfError;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public String toString() {
        return "Question numérique: " + getTitle() +
               " (Points: " + getPoints() +
               ", Réponse: " + answer +
               ", Marge d'erreur: ±" + marginOfError + ")";
    }
}
