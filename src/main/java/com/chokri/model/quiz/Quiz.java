package com.chokri.model.quiz;

import com.chokri.model.question.Question;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.chokri.utils.Validators;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Représente un quiz avec ses questions, son titre,
 * sa durée, son état de publication et l'ID de l'enseignant.
 *
 * @since 2024-06-15
 * @author Chokri Kadoussi
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Quiz {
    private final String id;
    private String title;
    private List<String> questionIds; // Stocke uniquement les IDs des questions
    @JsonIgnore
    private transient List<Question> questions; // Champ transitoire pour faciliter la manipulation en mémoire
    private int timeLimit; // en minutes
    private boolean isPublished;
    private String teacherId;
    private boolean manualGrading; // Indique si le quiz nécessite une correction manuelle

    /**
     * Constructeur par défaut pour la sérialisation/désérialisation JSON.
     * Initialise les listes et génère un ID unique.
     */
    public Quiz() {
        this.teacherId = "Anonyme";
        this.id = UUID.randomUUID().toString();
        this.questionIds = new ArrayList<>();
        this.questions = new ArrayList<>();
        this.isPublished = false;
        this.manualGrading = false;
    }

    /**
     * Constructeur principal.
     * @param title Le titre du quiz
     * @param timeLimit Le temps limite en minutes
     * @param teacherId L'ID de l'enseignant créant le quiz
     */
    public Quiz(String title, int timeLimit, String teacherId) {
        this.id = UUID.randomUUID().toString();
        setTitle(title);
        setTimeLimit(timeLimit);
        this.questionIds = new ArrayList<>();
        this.questions = new ArrayList<>();
        this.isPublished = false;
        this.teacherId = teacherId;
        this.manualGrading = false;
    }

    // Getters et Setters
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    /**
     * Définit le titre du quiz.
     * @param title Le titre du quiz (non vide)
     * @throws IllegalArgumentException si le titre est vide ou null
     */
    public void setTitle(String title) {
        this.title = Validators.requireNonBlank(title, "Titre du quiz");
    }

    public int getTimeLimit() {
        return timeLimit;
    }

    /**
     * Définit le temps limite pour compléter le quiz.
     * @param timeLimit Le temps limite en minutes (doit être positif)
     * @throws IllegalArgumentException si le temps limite n'est pas positif
     */
    public void setTimeLimit(int timeLimit) {
        this.timeLimit = Validators.requirePositive(timeLimit, "Temps limite");
    }

    public boolean isPublished() {
        return isPublished;
    }

    public void setPublished(boolean published) {
        isPublished = published;
    }

    public List<String> getQuestionIds() {
        return new ArrayList<>(questionIds);
    }

    public void setQuestionIds(List<String> questionIds) {
        this.questionIds = new ArrayList<>(questionIds);
    }

    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }

    public boolean isManualGrading() {
        return manualGrading;
    }

    public void setManualGrading(boolean manualGrading) {
        this.manualGrading = manualGrading;
    }

    @JsonIgnore
    public List<Question> getQuestions() {
        return new ArrayList<>(questions);
    }

    /**
     * Définit la liste des questions du quiz.
     * @param questions La liste des questions (non null)
     */
    public void setQuestions(List<Question> questions) {
        this.questions = new ArrayList<>(questions);
        this.questionIds.clear();
        for (Question q : questions) {
            if (q.getId() != null) {
                this.questionIds.add(q.getId());
            }
        }
    }

    /**
     * Ajoute une question au quiz.
     * @param question La question à ajouter (non null, avec ID non null)
     * @return true si la question a été ajoutée, false si elle existait déjà ou si l'ID est null
     * @throws IllegalArgumentException si la question est null
     */
    public boolean addQuestion(Question question) {
        Validators.requireNonNull(question, "Question");
        if (question.getId() != null) {
            this.questions.add(question);
            return this.questionIds.add(question.getId());
        }
        return false;
    }

    /**
     * Supprime une question du quiz.
     * @param question La question à supprimer (non null, avec ID non null)
     * @return true si la question a été supprimée, false si elle n'existait pas ou si l'ID est null
     */
    public boolean removeQuestion(Question question) {
        if (question != null && question.getId() != null) {
            this.questions.remove(question);
            return this.questionIds.remove(question.getId());
        }
        return false;
    }

    /**
     * Ajoute une question au quiz par son ID.
     * @param questionId L'ID de la question à ajouter (non vide)
     * @return true si l'ID a été ajouté, false s'il existait déjà ou était vide
     */
    public boolean addQuestionById(String questionId) {
        if (questionId != null && !questionId.isEmpty() && !questionIds.contains(questionId)) {
            return questionIds.add(questionId);
        }
        return false;
    }

    /**
     * Supprime une question du quiz par son ID.
     * @param questionId L'ID de la question à supprimer (non vide)
     * @return true si l'ID a été supprimé, false s'il n'existait pas ou était vide
     */
    public boolean removeQuestionById(String questionId) {
        if (questionId != null && !questionId.isEmpty()) {
            return questionIds.remove(questionId);
        }
        return false;
    }

    public int getQuestionCount() {
        return questionIds.size();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Quiz quiz = (Quiz) o;
        return Objects.equals(id, quiz.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Quiz{id='%s', title='%s', questions=%d, published=%b}",
                           id, title, questions.size(), isPublished);
    }
}
