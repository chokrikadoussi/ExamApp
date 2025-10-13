package com.chokri.controller;

import com.chokri.model.question.Question;
import com.chokri.model.question.QuestionQCM;
import com.chokri.model.quiz.Quiz;
import com.chokri.model.submission.Submission;
import com.chokri.model.submission.SubmissionInfo;
import com.chokri.repository.JsonDataStore;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class SubmissionController {
    private final JsonDataStore dataStore;

    public SubmissionController(JsonDataStore dataStore) {
        this.dataStore = dataStore;
    }

    public JsonDataStore getDataStore() {
        return dataStore;
    }

    public List<Submission> getAllSubmissions() {
        return dataStore.getAllSubmissions();
    }

    public List<Submission> getAllSubmissionsForTeacher(String teacherId) {
        return dataStore.getAllSubmissions().stream()
                .filter(submission -> {
                    Quiz quiz = submission.getQuiz(dataStore);
                    return quiz != null && quiz.getTeacherId().equals(teacherId);
                })
                .toList();
    }

    public List<Submission> getAllSubmissionsForStudent(String studentId) {
        return dataStore.getAllSubmissions().stream()
                .filter(submission -> submission.getStudentId() != null && submission.getStudentId().equals(studentId))
                .toList();
    }

    public List<Submission> getSubmissionsForQuiz(String quizId) {
        return dataStore.getAllSubmissions().stream()
                .filter(submission -> submission.getQuizId().equals(quizId))
                .toList();
    }

    public Optional<Quiz> getQuizForSubmission(Submission submission) {
        return Optional.ofNullable(submission.getQuiz(dataStore));
    }

    public List<Question> getQuestionsForQuiz(Quiz quiz) {
        return dataStore.getQuestionsForQuiz(quiz.getId());
    }

    public String getFormattedAnswer(Question question, String rawAnswer) {
        if (rawAnswer == null) {
            return "Non répondu";
        }
        if (question instanceof QuestionQCM qcmQuestion) {
            try {
                int selectedIndex = Integer.parseInt(rawAnswer);
                if (selectedIndex >= 0 && selectedIndex < qcmQuestion.getOptions().size()) {
                    return qcmQuestion.getOptions().get(selectedIndex);
                }
            } catch (NumberFormatException ignored) {
                // Si la conversion échoue, on retourne la réponse brute
            }
        }
        return rawAnswer;
    }

    public boolean requiresManualGrading(Submission submission, Question question) {
        // Une question ouverte (classe de base Question) nécessite toujours une correction manuelle
        if (question.getClass() == Question.class) {
            return true;
        }
        // Vérifie si la soumission a déjà marqué cette question pour une correction manuelle
        return submission.isManualGradingRequired(question.getId());
    }

    public void setManualScore(Submission submission, String questionId, int score) {
        submission.setManualScoreForQuestion(questionId, score);
    }

    public double recalculateAndSaveScore(Submission submission) {
        submission.calculateAutomaticScore(dataStore); // Recalcule en prenant en compte les notes manuelles
        submission.updateStatusAfterSubmission(); // Met à jour le statut (GRADING -> DONE si entièrement corrigé)
        dataStore.saveSubmission(submission);
        return submission.getScore();
    }

    public void updateSubmission(Submission submission) {
        dataStore.saveSubmission(submission);
    }

    private double calculateAverage(double[] scores) {
        return scores.length > 0 ? Arrays.stream(scores).average().orElse(0.0) : 0.0;
    }

    private double calculateMedian(double[] scores) {
        if (scores.length == 0) return 0.0;
        if (scores.length % 2 == 0) {
            return (scores[scores.length / 2 - 1] + scores[scores.length / 2]) / 2.0;
        } else {
            return scores[scores.length / 2];
        }
    }

    private double calculateStandardDeviation(double[] scores, double mean) {
        if (scores.length < 2) return 0.0;
        double variance = Arrays.stream(scores)
                .map(score -> Math.pow(score - mean, 2))
                .average()
                .orElse(0.0);
        return Math.sqrt(variance);
    }

    private double[] calculateScoreDistribution(double[] scores) {
        double[] distribution = new double[10];
        for (double score : scores) {
            int bucket = Math.min(9, (int) (score / 10));
            distribution[bucket]++;
        }
        // Convertir en pourcentages
        for (int i = 0; i < distribution.length; i++) {
            distribution[i] = (distribution[i] / scores.length) * 100;
        }
        return distribution;
    }

    /**
     * Prépare la liste des soumissions enrichies pour la vue (DTO SubmissionInfo)
     */
    public List<SubmissionInfo> getAllSubmissionInfos() {
        return getAllSubmissions().stream()
                .filter(Submission::isFullyGraded)
                .map(submission -> {
                    Optional<Quiz> quizOpt = getQuizForSubmission(submission);
                    String quizTitle = quizOpt.map(Quiz::getTitle).orElse("Quiz inconnu");
                    return new SubmissionInfo(
                        submission.getId(),
                        quizTitle,
                        submission.getSubmissionTime(),
                        submission.getScore(),
                        submission.getTimeSpentMinutes(),
                        submission.isFullyGraded() ? "DONE" : "TODO"
                    );
                })
                .toList();
    }
}
