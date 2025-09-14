
package com.chokri.model.question;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.chokri.utils.Validators;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Question à choix multiple (QCM) avec support pour plusieurs bonnes réponses.
 * Les options sont indexées de 0 à n-1.
 * La réponse utilisateur est une chaîne CSV d'indices sélectionnés (ex: "0,2,3").
 *
 * @author Chokri Kadoussi
 * @since 2025-09-14
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class QuestionQCM extends Question {
    private List<String> options;
    private List<Integer> correctOptionIndices;

    public QuestionQCM() {}

    /**
     * Constructeur pour une seule bonne réponse (index unique).
     * @param title titre de la question
     * @param options liste des options
     * @param correctOptionIndex index de la bonne option (0-based)
     * @param points points attribués pour une réponse correcte
     */
    public QuestionQCM(String title, String[] options, int correctOptionIndex, int points) {
        super(title, points);
        this.options = new ArrayList<>();
        Validators.requireNonNull(options, "Options");
        this.options.addAll(Arrays.asList(options));
        // initialiser la liste d'indices corrects avec un seul élément
        this.correctOptionIndices = new ArrayList<>();
        setCorrectOptionIndices(List.of(correctOptionIndex));
    }

    /**
     * Constructeur pour plusieurs bonnes réponses (liste d'indices).
     * @param title titre de la question
     * @param options liste des options
     * @param correctOptionIndices liste des indices des bonnes options (0-based)
     * @param points points attribués pour une réponse correcte
     */
    public QuestionQCM(String title, String[] options, List<Integer> correctOptionIndices, int points) {
        super(title, points);
        this.options = new ArrayList<>();
        Validators.requireNonNull(options, "Options");
        this.options.addAll(Arrays.asList(options));
        this.correctOptionIndices = new ArrayList<>();
        setCorrectOptionIndices(correctOptionIndices);
    }

    public List<String> getOptions() {
        return new ArrayList<>(options); // Retourne une copie pour préserver l'encapsulation
    }

    public void setOptions(List<String> options) {
        this.options = new ArrayList<>(Validators.requireNonNull(options, "Options"));
    }

    /**
     * Retourne la liste des indices corrects (0-based)
     * @return liste des indices des bonnes options
     */
    public List<Integer> getCorrectOptionIndices() {
        return correctOptionIndices == null ? new ArrayList<>() : new ArrayList<>(correctOptionIndices);
    }

    /**
     * Définir la liste des indices corrects avec validation
     * @param indices liste des indices des bonnes options (0-based)
     * @throws IllegalArgumentException si les indices sont invalides
     */
    public void setCorrectOptionIndices(List<Integer> indices) {
        if (options == null || options.isEmpty()) {
            throw new IllegalArgumentException("La liste d'options ne peut pas être vide");
        }
        if (indices == null || indices.isEmpty()) {
            throw new IllegalArgumentException("Il doit y avoir au moins une bonne réponse");
        }
        // Valider les indices
        for (Integer idx : indices) {
            Validators.requireNonNull(idx, "Index de bonne réponse");
            if (idx < 0 || idx >= options.size()) {
                throw new IllegalArgumentException("L'index de la bonne réponse est invalide: " + idx);
            }
        }
        // Normaliser et stocker sans doublons
        Set<Integer> unique = new HashSet<>(indices);
        this.correctOptionIndices = unique.stream().sorted().collect(Collectors.toList());
    }

    /**
     * Retourne les options formatées pour affichage (indexées)
     * @return chaîne formatée des options
     */
    @JsonIgnore
    public String getFormattedOptions() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < options.size(); i++) {
            sb.append(i).append(". ").append(options.get(i));
            if (i < options.size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * Vérifie si la réponse utilisateur (CSV d'indices ou single index) correspond exactement à l'ensemble des indices corrects
     * @param userAnswer réponse utilisateur (ex: "0,2,3")
     * @return true si la réponse est correcte, false sinon
     */
    @Override
    public boolean checkAnswer(String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) {
            return false;
        }
        Set<Integer> selected = parseIndices(userAnswer);
        Set<Integer> correct = new HashSet<>(getCorrectOptionIndices());
        return selected.equals(correct);
    }

    /**
     * Calcule le score (points) obtenu pour une réponse utilisateur, permet notation partielle.
     * @param userAnswer réponse utilisateur (ex: "0,2,3")
     * @return score entre 0 et points
     */
    @JsonIgnore
    public double calculateScoreForAnswer(String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) return 0.0;
        Set<Integer> selected = parseIndices(userAnswer);
        Set<Integer> correct = new HashSet<>(getCorrectOptionIndices());
        if (correct.isEmpty()) return 0.0;
        long correctSelected = selected.stream().filter(correct::contains).count();
        if (correctSelected == 0) return 0.0;
        double perCorrect = ((double) getPoints()) / correct.size();
        double score = perCorrect * correctSelected;
        // Option: penaliser pour choix erronés — ici on ne pénalise pas mais on ne donne pas plus que max
        if (score > getPoints()) score = getPoints();
        return score;
    }

    /**
     * Calcule le score partiel pour une réponse QCM multi-réponses.
     * Chaque bonne réponse cochée rapporte points/nbBonnesRéponses.
     * Les mauvaises réponses cochées ne rapportent rien.
     * @param userAnswer réponse utilisateur (ex: "0,2,3")
     * @return score partiel entre 0 et points
     */
    public double getPartialScore(String userAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) return 0.0;
        List<Integer> correctIndices = getCorrectOptionIndices();
        if (correctIndices.isEmpty()) return 0.0;
        double pointsPerCorrect = (double) getPoints() / correctIndices.size();
        Set<Integer> selectedIndices = Arrays.stream(userAnswer.split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .map(idxStr -> {
                try { return Integer.parseInt(idxStr); } catch (NumberFormatException e) { return null; }
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        double score = 0.0;
        for (Integer idx : correctIndices) {
            if (selectedIndices.contains(idx)) {
                score += pointsPerCorrect;
            }
        }
        return Math.min(score, getPoints());
    }

    /**
     * Parse une chaîne CSV d'indices en un ensemble d'entiers.
     * Ignore les entrées non numériques ou invalides.
     * @param userAnswer chaîne CSV d'indices (ex: "0,2,3")
     * @return ensemble d'indices sélectionnés
     * @throws NumberFormatException si un index n'est pas un entier valide
     */
    private Set<Integer> parseIndices(String userAnswer) {
        Set<Integer> result = new HashSet<>();
        String[] parts = userAnswer.split(",");
        for (String p : parts) {
            String t = p.trim();
            if (t.isEmpty()) continue;
            try {
                result.add(Integer.parseInt(t));
            } catch (NumberFormatException ignored) {
            }
        }
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Question QCM: ").append(getTitle())
          .append(" (Points: ").append(getPoints()).append(")\n");
        for (int i = 0; i < options.size(); i++) {
            sb.append(i).append(". ").append(options.get(i)).append("\n");
        }
        return sb.toString();
    }
}