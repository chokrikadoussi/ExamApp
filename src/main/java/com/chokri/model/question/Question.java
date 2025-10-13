package com.chokri.model.question;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.chokri.utils.Validators;

import java.util.Objects;
import java.util.UUID;

/**
 * Classe de base abstraite pour les questions de quiz.
 * Utilise la sérialisation polymorphe de Jackson pour gérer les sous-types.
 */
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = QuestionText.class, name = "text"),
    @JsonSubTypes.Type(value = QuestionQCM.class, name = "qcm"),
    @JsonSubTypes.Type(value = QuestionNum.class, name = "numeric"),
    @JsonSubTypes.Type(value = QuestionYesNo.class, name = "yesno"),
    @JsonSubTypes.Type(value = Question.class, name = "open")
})
public class Question {
    private final String id;
    private String title;
    private int points;
    private String teacherFeedback;
    private Integer manualScore;

    /**
     * Constructeur par défaut générant un ID unique.
     * Utilisé par Jackson lors de la désérialisation.
     */
    public Question() {
        this.id = UUID.randomUUID().toString();
        this.teacherFeedback = "";
        this.manualScore = null;
    }

    /**
     * Constructeur avec titre et points.
     * Génère un ID unique.
     *
     * @param title  Le titre de la question (non vide).
     * @param points Le nombre de points (positif).
     */
    public Question(String title, int points) {
        this.id = UUID.randomUUID().toString();
        setTitle(title);
        setPoints(points);
        this.teacherFeedback = "";
        this.manualScore = null;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    /**
     * Définit le titre de la question.
     * @param title Le titre (non vide).
     * @throws IllegalArgumentException si le titre est vide ou null.
     */
    public void setTitle(String title) {
        this.title = Validators.requireNonBlank(title, "Titre");
    }

    public int getPoints() {
        return points;
    }

    /**
     * Définit le nombre de points pour la question.
     * @param points Le nombre de points (doit être positif).
     * @throws IllegalArgumentException si les points ne sont pas positifs.
     */
    public void setPoints(int points) {
        this.points = Validators.requirePositive(points, "Points");
    }

    public String getTeacherFeedback() {
        return teacherFeedback;
    }

    public void setTeacherFeedback(String teacherFeedback) {
        this.teacherFeedback = teacherFeedback;
    }

    public Integer getManualScore() {
        return manualScore;
    }

    /**
     * Définit le score manuel attribué par l'enseignant.
     * @param manualScore Le score manuel (null ou entre 0 et points).
     * @throws IllegalArgumentException si le score n'est pas dans la plage valide.
     */
    public void setManualScore(Integer manualScore) {
        if (manualScore != null) {
            Validators.requireInRange(manualScore, 0, this.points, "Score manuel");
        }
        this.manualScore = manualScore;
    }

    /**
     * Vérifie si la réponse de l'utilisateur est correcte.
     * Par défaut, une question sans type spécifique est considérée comme une question ouverte.
     * Les sous-classes doivent 'override' cette méthode pour fournir une logique de validation spécifique.
     *
     * @param userAnswer La réponse fournie par l'utilisateur sous forme de chaîne.
     * @return true si la réponse est correcte, false sinon.
     */
    public boolean checkAnswer(String userAnswer) {
        return false;
    }

    @Override
    public String toString() {
        return String.format("Question ouverte : %s (Points: %d)", title, points);
    }
}
