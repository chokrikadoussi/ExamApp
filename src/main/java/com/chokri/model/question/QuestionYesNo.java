package com.chokri.model.question;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Question de type Vrai/Faux.
 * La réponse correcte est stockée sous forme de booléen.
 * La vérification de la réponse utilisateur accepte plusieurs formats (ex: "Vrai", "F", "1", etc.).
 *
 * @author Chokri Kadoussi
 * @since 2025-09-14
 */
public class QuestionYesNo extends Question {

    private boolean correctAnswer; // true pour "Vrai", false pour "Faux"

    /**
     * Constructeur par défaut requis pour la désérialisation JSON.
     */
    public QuestionYesNo() {
        super();
    }

    /**
     * Constructeur avec paramètres.
     *
     * @param title         le titre de la question
     * @param correctAnswer la réponse correcte (true pour "Vrai", false pour "Faux")
     * @param points        les points attribués pour une réponse correcte
     */
    public QuestionYesNo(String title, boolean correctAnswer, int points) {
        super(title, points);
        this.correctAnswer = correctAnswer;
    }

    public boolean isCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(boolean correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    @JsonIgnore
    public String getCorrectAnswerText() {
        return correctAnswer ? "Vrai" : "Faux";
    }

    /**
     * Vérifie si la réponse utilisateur est correcte.
     * @param userAnswer La réponse fournie par l'utilisateur sous forme de chaîne.
     * @return true si la réponse est correcte, false sinon.
     */
    @Override
    public boolean checkAnswer(String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) {
            return false;
        }

        String trimmedAnswer = userAnswer.trim().toLowerCase();
        if (trimmedAnswer.equals("vrai") || trimmedAnswer.equals("true") || trimmedAnswer.equals("v") || trimmedAnswer.equals("t") || trimmedAnswer.equals("1")) {
            return correctAnswer;
        } else if (trimmedAnswer.equals("faux") || trimmedAnswer.equals("false") || trimmedAnswer.equals("f") || trimmedAnswer.equals("0")) {
            return !correctAnswer;
        }

        return false;
    }

    @Override
    public String toString() {
        return "Question Vrai/Faux: " + getTitle() +
               " (Points: " + getPoints() + ")\n" +
               "Options: Vrai/Faux\n" +
               "Réponse correcte: " + getCorrectAnswerText();
    }
}
