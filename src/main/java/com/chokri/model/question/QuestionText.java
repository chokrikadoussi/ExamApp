package com.chokri.model.question;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;

/**
 * Question textuelle avec une ou plusieurs réponses acceptées.
 * La comparaison des réponses est insensible à la casse et aux espaces superflus.
 *
 * @author Chokri Kadoussi
 * @since 2025-09-14
 */
public class QuestionText extends Question {

    private List<String> answers;

    /**
     * Constructeur par défaut requis pour la désérialisation JSON.
     */
    public QuestionText() {
        this.answers = new ArrayList<>();
    }

    /**
     * Constructeur principal.
     * @param title le titre de la question
     * @param answersCSV les réponses acceptées au format CSV (ex: "Paris,paris, PARIS ")
     * @param points les points attribués pour une réponse correcte
     */
    public QuestionText(String title, String answersCSV, int points) {
        super(title, points);
        this.answers = new ArrayList<>();
        setAnswersFromCSV(answersCSV);
    }

    public List<String> getAnswers() {
        return new ArrayList<>(answers);
    }

    public void setAnswers(List<String> answers) {
        this.answers = new ArrayList<>(answers);
    }

    /**
     * Définit les réponses acceptées à partir d'une chaîne CSV.
     * @param answersCSV chaîne CSV des réponses (ex: "Paris,paris, PARIS ")
     */
    public void setAnswersFromCSV(String answersCSV) {
        if (this.answers == null) {
            this.answers = new ArrayList<>();
        } else {
            answers.clear();
        }
        if (answersCSV != null && !answersCSV.trim().isEmpty()) {
            String[] answerArray = answersCSV.split(",");
            for (String answer : answerArray) {
                String trimmedAnswer = answer.trim();
                if (!trimmedAnswer.isEmpty()) {
                    answers.add(trimmedAnswer);
                }
            }
        }
    }

    @JsonIgnore
    public String getAnswersAsCSV() {
        if (answers == null || answers.isEmpty()) {
            return "";
        }
        return String.join(", ", answers);
    }

    /**
     * Vérifie si la réponse fournie par l'utilisateur correspond à l'une des réponses acceptées.
     * @param userAnswer La réponse fournie par l'utilisateur sous forme de chaîne.
     * @return true si la réponse est correcte, false sinon.
     */
    @Override
    public boolean checkAnswer(String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) {
            return false;
        }
        String trimmedUserAnswer = userAnswer.trim();
        return answers.stream()
                .anyMatch(answer -> answer.equalsIgnoreCase(trimmedUserAnswer));
    }

    @Override
    public String toString() {
        return "Question textuelle : " + getTitle() +
                " (Points: " + getPoints() +
                ", Réponse(s) acceptée(s): " + getAnswersAsCSV() + ")";
    }
}
