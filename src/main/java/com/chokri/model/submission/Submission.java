package com.chokri.model.submission;

import com.chokri.model.question.Question;
import com.chokri.model.question.QuestionQCM;
import com.chokri.model.quiz.Quiz;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.chokri.repository.JsonDataStore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Submission {
    private String id;
    private String quizId; // Stocke l'ID du quiz plutôt que l'objet complet
    private String studentId; // Identifiant de l'étudiant (pour les futures fonctionnalités)
    private Map<String, String> answersByQuestionId; // Clé = ID de question, Valeur = réponse
    private Map<String, Boolean> manualGradingRequired; // Indique si une question nécessite une correction manuelle
    private Map<String, Integer> manualScores; // Scores attribués manuellement par l'enseignant
    private Map<String, String> teacherFeedback; // Commentaires de l'enseignant par question
    private LocalDateTime submissionTime;
    private double score;
    private int timeSpentMinutes;
    private boolean fullyGraded; // Indique si toutes les questions ont été notées
    private SubmissionStatus status;

    // Constructeur par défaut pour Jackson
    public Submission() {
        this.id = UUID.randomUUID().toString();
        this.answersByQuestionId = new HashMap<>();
        this.manualGradingRequired = new HashMap<>();
        this.manualScores = new HashMap<>();
        this.teacherFeedback = new HashMap<>();
        this.submissionTime = LocalDateTime.now();
        this.fullyGraded = false;
        this.status = SubmissionStatus.TODO;
    }

    public Submission(Quiz quiz) {
        this();
        if (quiz != null) {
            this.quizId = quiz.getId();

            // Initialiser les questions nécessitant une correction manuelle
            for (String questionId : quiz.getQuestionIds()) {
                // Par défaut, aucune question ne nécessite de correction manuelle
                // Cela sera défini par le type de question
                manualGradingRequired.put(questionId, false);
            }
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getQuizId() {
        return quizId;
    }

    public void setQuizId(String quizId) {
        this.quizId = quizId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    // Nouvelle méthode pour Jackson - utilise les IDs des questions
    public Map<String, String> getAnswersByQuestionId() {
        return new HashMap<>(answersByQuestionId);
    }

    public void setAnswersByQuestionId(Map<String, String> answersByQuestionId) {
        this.answersByQuestionId = new HashMap<>(answersByQuestionId);
    }

    public Map<String, Boolean> getManualGradingRequired() {
        return new HashMap<>(manualGradingRequired);
    }

    public void setManualGradingRequired(Map<String, Boolean> manualGradingRequired) {
        this.manualGradingRequired = new HashMap<>(manualGradingRequired);
    }

    public Map<String, Integer> getManualScores() {
        return new HashMap<>(manualScores);
    }

    public void setManualScores(Map<String, Integer> manualScores) {
        this.manualScores = new HashMap<>(manualScores);
    }

    public Map<String, String> getTeacherFeedback() {
        return new HashMap<>(teacherFeedback);
    }

    public void setTeacherFeedback(Map<String, String> teacherFeedback) {
        this.teacherFeedback = new HashMap<>(teacherFeedback);
    }

    public boolean isFullyGraded() {
        return fullyGraded;
    }

    public void setFullyGraded(boolean fullyGraded) {
        this.fullyGraded = fullyGraded;
    }

    public SubmissionStatus getStatus() {
        return status;
    }
    public void setStatus(SubmissionStatus status) {
        this.status = status;
    }

    /**
     * Met à jour le statut selon la correction manuelle
     * Appeler après la soumission ou la correction
     */
    public void updateStatusAfterSubmission() {
        boolean needsManualGrading = false;

        // Vérifier s'il y a des questions nécessitant une correction manuelle qui n'ont pas encore été notées
        for (Map.Entry<String, Boolean> entry : manualGradingRequired.entrySet()) {
            if (entry.getValue() && !manualScores.containsKey(entry.getKey())) {
                needsManualGrading = true;
                break;
            }
        }

        if (needsManualGrading) {
            this.status = SubmissionStatus.GRADING;
            this.fullyGraded = false;
        } else {
            this.status = SubmissionStatus.DONE;
            this.fullyGraded = true;
        }
    }

    /**
     * Appeler par l'enseignant après validation de la correction
     */
    public void validateCorrection() {
        this.status = SubmissionStatus.DONE;
    }

    // Méthodes de compatibilité avec l'ancien code — ignorées par Jackson
    @JsonIgnore
    public Quiz getQuiz(JsonDataStore dataStore) {
        if (quizId != null && dataStore != null) {
            return dataStore.getQuizById(quizId).orElse(null);
        }
        return null;
    }

    @JsonIgnore
    public void setQuiz(Quiz quiz) {
        if (quiz != null) {
            this.quizId = quiz.getId();
        }
    }

    // Méthodes de compatibilité avec l'ancien code — ignorées par Jackson
    @JsonIgnore
    public void setAnswers(Map<Question, String> answers) {
        this.answersByQuestionId.clear();
        for (Map.Entry<Question, String> entry : answers.entrySet()) {
            if (entry.getKey().getId() != null) {
                this.answersByQuestionId.put(entry.getKey().getId(), entry.getValue());
            }
        }
    }

    @JsonIgnore
    public Map<Question, String> getAnswers(JsonDataStore dataStore) {
        Map<Question, String> result = new HashMap<>();
        Quiz quiz = getQuiz(dataStore);

        if (quiz != null) {
            List<Question> questions = dataStore.getQuestionsForQuiz(quiz.getId());
            for (Question question : questions) {
                String answer = answersByQuestionId.get(question.getId());
                if (answer != null) {
                    result.put(question, answer);
                }
            }
        }
        return result;
    }

    // Méthode utilitaire pour obtenir la réponse d'une question spécifique
    @JsonIgnore
    public String getAnswerForQuestion(Question question) {
        return question.getId() != null ? answersByQuestionId.get(question.getId()) : null;
    }

    // Méthode utilitaire pour définir la réponse d'une question spécifique
    @JsonIgnore
    public void setAnswerForQuestion(Question question, String answer) {
        if (question.getId() != null) {
            answersByQuestionId.put(question.getId(), answer);
        }
    }

    // Méthode pour marquer une question comme nécessitant une correction manuelle
    public void setManualGradingForQuestion(String questionId, boolean required) {
        manualGradingRequired.put(questionId, required);
    }

    // Méthode pour vérifier si une question nécessite une correction manuelle
    public boolean isManualGradingRequired(String questionId) {
        Boolean required = manualGradingRequired.get(questionId);
        return required != null && required;
    }

    // Méthode pour attribuer un score manuel à une question
    public void setManualScoreForQuestion(String questionId, int score) {
        manualScores.put(questionId, score);
    }

    // Méthode pour obtenir le score manuel d'une question
    public Integer getManualScoreForQuestion(String questionId) {
        return manualScores.get(questionId);
    }

    // Méthode pour ajouter un commentaire de l'enseignant à une question
    public void setTeacherFeedbackForQuestion(String questionId, String feedback) {
        teacherFeedback.put(questionId, feedback);
    }

    // Méthode pour obtenir le commentaire de l'enseignant pour une question
    public String getTeacherFeedbackForQuestion(String questionId) {
        return teacherFeedback.get(questionId);
    }

    public LocalDateTime getSubmissionTime() {
        return submissionTime;
    }

    public void setSubmissionTime(LocalDateTime submissionTime) {
        this.submissionTime = submissionTime;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public int getTimeSpentMinutes() {
        return timeSpentMinutes;
    }

    public void setTimeSpentMinutes(int timeSpentMinutes) {
        this.timeSpentMinutes = timeSpentMinutes;
    }

    // Méthode pour calculer le score automatiquement (pour les questions non manuelles)
    @JsonIgnore
    public void calculateAutomaticScore(JsonDataStore dataStore) {
        Quiz quiz = getQuiz(dataStore);
        if (quiz == null) return;

        List<Question> questions = dataStore.getQuestionsForQuiz(quiz.getId());
        double totalPoints = 0;
        double earnedPoints = 0;

        for (Question question : questions) {
            String questionId = question.getId();
            totalPoints += question.getPoints();

            // Détecter automatiquement les questions ouvertes (type "open")
            // Si c'est une instance directe de Question (sans être une sous-classe spécifique)
            if (question.getClass() == Question.class) {
                setManualGradingForQuestion(questionId, true);
            }

            // Si la question nécessite une correction manuelle, on utilise le score attribué par l'enseignant
            if (isManualGradingRequired(questionId)) {
                Integer manualScore = getManualScoreForQuestion(questionId);
                if (manualScore != null) {
                    earnedPoints += manualScore;
                }
            } else {
                // Correction automatique
                String userAnswer = getAnswerForQuestion(question);
                if (userAnswer != null) {
                    if (question instanceof QuestionQCM) {
                        // Notation partielle pour QCM
                        earnedPoints += ((QuestionQCM) question).getPartialScore(userAnswer);
                    } else if (question.checkAnswer(userAnswer)) {
                        earnedPoints += question.getPoints();
                    }
                }
            }
        }

        // Calculer le score en pourcentage
        this.score = totalPoints > 0 ? (earnedPoints * 100.0) / totalPoints : 0;

        // Vérifier si toutes les questions qui nécessitent une correction manuelle ont été notées
        checkIfFullyGraded();
    }

    // Méthode pour vérifier si toutes les questions nécessitant une correction manuelle ont été notées
    @JsonIgnore
    public boolean checkIfFullyGraded() {
        for (Map.Entry<String, Boolean> entry : manualGradingRequired.entrySet()) {
            if (entry.getValue() && !manualScores.containsKey(entry.getKey())) {
                return false;
            }
        }
        this.fullyGraded = true;
        return true;
    }
}
