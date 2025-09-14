/**
 *
 */

package com.chokri.controller;

import com.chokri.model.question.Question;
import com.chokri.model.quiz.Quiz;
import com.chokri.model.submission.Submission;
import com.chokri.model.submission.SubmissionStatus;
import com.chokri.repository.JsonDataStore;
import com.chokri.view.HomeView;
import com.chokri.view.student.StudentQuizView;
import com.chokri.view.student.StudentView;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentQuizController {
    private final HomeView homeView;
    private final Quiz quiz;
    private final JsonDataStore dataStore;
    private StudentQuizView view;

    private final List<Question> questions;
    private int currentQuestionIndex = 0;
    private final Map<String, String> userAnswers = new HashMap<>();
    private Timer quizTimer;
    private int remainingTimeInSeconds;
    private final String studentId;

    public StudentQuizController(HomeView homeView, Quiz quiz, JsonDataStore dataStore, String studentId) {
        this.homeView = homeView;
        this.quiz = quiz;
        this.dataStore = dataStore;
        this.questions = loadQuestions();
        this.studentId = studentId;
        if (quiz.getTimeLimit() > 0) {
            this.remainingTimeInSeconds = quiz.getTimeLimit() * 60;
        } else {
            this.remainingTimeInSeconds = -1; // Pas de limite de temps
        }
    }

    /**
     *
     * @param view
     */
    public void setView(StudentQuizView view) {
        this.view = view;
    }

    /**
     *
     */
    public void startQuiz() {
        if (!questions.isEmpty()) {
            view.displayQuestion(questions.get(currentQuestionIndex));
            updateNavigation();
        } else {
            view.displayNoQuestionsMessage();
        }
        if (remainingTimeInSeconds != -1) {
            startTimer();
        } else {
            view.updateTimerLabel("Temps illimité");
        }
    }

    /**
     *
     * @return
     */
    private List<Question> loadQuestions() {
        List<Question> loadedQuestions = new ArrayList<>();
        List<String> questionIds = quiz.getQuestionIds();

        if (questionIds == null || questionIds.isEmpty()) {
            return loadedQuestions;
        }

        // Récupérer toutes les questions
        List<Question> allQuestions = dataStore.getAllQuestions();

        // Créer une map pour un accès en O(1)
        Map<String, Question> questionMap = new HashMap<>();
        for (Question question : allQuestions) {
            questionMap.put(question.getId(), question);
        }

        // Récupérer les questions demandées en O(1) par accès
        for (String id : questionIds) {
            Question question = questionMap.get(id);
            if (question != null) {
                loadedQuestions.add(question);
            }
        }

        return loadedQuestions;
    }

    /**
     *
     */
    public void nextQuestion() {
        if (currentQuestionIndex < questions.size() - 1) {
            currentQuestionIndex++;
            view.displayQuestion(questions.get(currentQuestionIndex));
            updateNavigation();
        } else {

            confirmAndFinishQuiz();
        }
    }

    /**
     *
     */
    public void previousQuestion() {
        if (currentQuestionIndex > 0) {
            currentQuestionIndex--;
            view.displayQuestion(questions.get(currentQuestionIndex));
            updateNavigation();
        }
    }

    /**
     *
     * @param questionId
     * @param answer
     */
    public void updateUserAnswer(String questionId, String answer) {
        userAnswers.put(questionId, answer);
    }

    /**
     *
     * @param questionId
     * @return
     */
    public String getUserAnswer(String questionId) {
        return userAnswers.get(questionId);
    }

    /**
     *
     */
    private void updateNavigation() {
        boolean hasPrevious = currentQuestionIndex > 0;
        boolean isLast = currentQuestionIndex == questions.size() - 1;
        String countLabel = "Question " + (currentQuestionIndex + 1) + "/" + questions.size();

        view.updateNavigationControls(hasPrevious, isLast, countLabel);
    }

    /**
     *
     */
    private void startTimer() {
        // Utiliser javax.swing.Timer qui s'exécute sur l'EDT
        quizTimer = new Timer(1000, e -> {
            if (remainingTimeInSeconds > 0) {
                remainingTimeInSeconds--;
                view.updateTimerLabel("Temps restant: " + formatTime(remainingTimeInSeconds));
                if (remainingTimeInSeconds < 60) {
                    view.setTimerColor(Color.RED);
                }
            } else {
                stopTimer();
                JOptionPane.showMessageDialog(view,
                        "Le temps est écoulé !",
                        "Fin du quiz",
                        JOptionPane.INFORMATION_MESSAGE);
                finishQuiz();
            }
        });
        quizTimer.setInitialDelay(0);
        quizTimer.start();
    }

    /**
     *
     */
    public void stopTimer() {
        if (quizTimer != null && quizTimer.isRunning()) {
            quizTimer.stop();
        }
    }

    /**
     *
     * @param seconds
     * @return
     */
    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int remainingSeconds = seconds % 60;
        return String.format("%02d:%02d", minutes, remainingSeconds);
    }

    /**
     *
     */
    public void finishQuiz() {
        // Arrêter le timer de manière idempotente
        stopTimer();

        Submission submission = new Submission(quiz);
        String studentId = view.getCurrentUserId();
        submission.setStudentId(studentId);
        if (quiz.getTimeLimit() > 0) {
            submission.setTimeSpentMinutes(quiz.getTimeLimit() - (remainingTimeInSeconds / 60));
        }

        for (Question question : questions) {
            String userAnswer = userAnswers.get(question.getId());
            if (userAnswer != null) {
                submission.setAnswerForQuestion(question, userAnswer);
            }
        }

        submission.calculateAutomaticScore(dataStore);

        // Si le quiz nécessite une correction manuelle, définir le score à 0 et changer le statut
        if (quiz.isManualGrading()) {
            submission.setScore(0.0);
            submission.setStatus(SubmissionStatus.GRADING);
        } else {
            submission.updateStatusAfterSubmission();
        }

        dataStore.saveSubmission(submission);

        // Afficher le message approprié selon le mode de correction
        String message;
        if (quiz.isManualGrading()) {
            message = String.format("Quiz terminé !\n\nVotre soumission est en attente de correction par l'enseignant.\nTemps passé : %d minutes",
                    submission.getTimeSpentMinutes());
        } else {
            message = String.format("Quiz terminé !\n\nRésultat : %.1f%%\nTemps passé : %d minutes",
                    submission.getScore(), submission.getTimeSpentMinutes());
        }

        JOptionPane.showMessageDialog(view, message,
                "Résultat du quiz",
                JOptionPane.INFORMATION_MESSAGE);

        // Rediriger vers la nouvelle StudentView harmonisée
        StudentView studentView = new StudentView(homeView, dataStore, studentId);
        homeView.showCustomView(studentView);
    }

    /**
     *
     */
    public void confirmAndFinishQuiz() {
        // Vérifier s'il y a des questions sans réponse
        List<Integer> unansweredQuestions = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            String questionId = questions.get(i).getId();
            if (userAnswers.get(questionId) == null) {
                unansweredQuestions.add(i + 1); // Ajouter le numéro de question (indexé à partir de 1 pour l'utilisateur)
            }
        }

        // S'il y a des questions sans réponse, demander confirmation
        if (!unansweredQuestions.isEmpty()) {
            StringBuilder message = new StringBuilder("Vous n'avez pas répondu aux questions suivantes :\n");
            for (int i = 0; i < Math.min(unansweredQuestions.size(), 5); i++) {
                message.append("- Question ").append(unansweredQuestions.get(i)).append("\n");
            }

            if (unansweredQuestions.size() > 5) {
                message.append("- et ").append(unansweredQuestions.size() - 5).append(" autres questions\n");
            }

            message.append("\nSouhaitez-vous tout de même voir le résumé de vos réponses ?");

            int choice = JOptionPane.showConfirmDialog(
                    view,
                    message.toString(),
                    "Questions sans réponse",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (choice != JOptionPane.YES_OPTION) {
                return; // L'utilisateur a choisi de ne pas terminer le quiz
            }
        }

        // Afficher le résumé des réponses au lieu de finir directement le quiz
        showSubmissionSummary();
    }

    /**
     *
     * @return
     */
    public List<Question> getQuestions() {
        return questions;
    }

    /**
     *
     * @return
     */
    public int getCurrentQuestionIndex() {
        return currentQuestionIndex;
    }

    /**
     * Définit l'index de la question actuelle.
     * Cette méthode est utilisée pour permettre de revenir à une question spécifique
     * depuis l'écran de résumé.
     *
     * @param index L'index de la question à afficher (base 0)
     */
    public void setCurrentQuestionIndex(int index) {
        if (index >= 0 && index < questions.size()) {
            currentQuestionIndex = index;
            // Mettre à jour la progression dans la vue
            if (view != null) {
                view.updateProgressBar(currentQuestionIndex);
            }
        }
    }

    /**
     * Retourne à la dernière question du quiz depuis l'écran de résumé.
     * Utilisée quand l'étudiant annule sa soumission.
     */
    public void returnToLastQuestion() {
        // Aller à la dernière question du quiz
        currentQuestionIndex = questions.size() - 1;
        view.displayQuestion(questions.get(currentQuestionIndex));
        updateNavigation();
    }

    /**
     * Affiche la question actuelle dans la vue.
     * Cette méthode est utilisée pour revenir à l'affichage normal des questions
     * après avoir consulté le résumé.
     */
    public void displayCurrentQuestion() {
        if (view != null && !questions.isEmpty()) {
            Question currentQuestion = questions.get(currentQuestionIndex);
            view.displayQuestion(currentQuestion);
            updateNavigation();
        }
    }

    /**
     * Affiche un résumé des réponses de l'étudiant avant la soumission finale.
     * Cette méthode est appelée lorsque l'étudiant appuie sur le bouton "Terminer".
     */
    public void showSubmissionSummary() {
        if (view != null) {
            view.displaySubmissionSummary(questions, userAnswers);
        }
    }

    /**
     * Finalise le quiz après confirmation sur l'écran de résumé.
     * Cette méthode est appelée lorsque l'étudiant confirme la soumission.
     */
    public void confirmAndSubmitQuiz() {
        finishQuiz();
    }

    /**
     */
    public static class QuizLists {
        public List<Quiz> quizTODO = new ArrayList<>();
        public List<Quiz> quizGRADING = new ArrayList<>();
        public List<Quiz> quizDONE = new ArrayList<>();
    }

    /**
     *
     * @param studentId
     * @param dataStore
     * @return
     */
    public static QuizLists getQuizListsForStudent(String studentId, JsonDataStore dataStore) {
        QuizLists lists = new QuizLists();
        List<Quiz> allPublishedQuizzes = new ArrayList<>();
        for (Quiz quiz : dataStore.getAllQuizzes()) {
            if (quiz.isPublished()) {
                allPublishedQuizzes.add(quiz);
            }
        }
        List<Submission> submissions = dataStore.getSubmissionsForStudent(studentId);
        Map<String, Submission> submissionByQuizId = new HashMap<>();
        for (Submission sub : submissions) {
            submissionByQuizId.put(sub.getQuizId(), sub);
        }
        for (Quiz quiz : allPublishedQuizzes) {
            Submission sub = submissionByQuizId.get(quiz.getId());
            if (sub == null || sub.getStatus() == SubmissionStatus.TODO) {
                lists.quizTODO.add(quiz);
            } else if (sub.getStatus() == SubmissionStatus.GRADING) {
                lists.quizGRADING.add(quiz);
            } else if (sub.getStatus() == SubmissionStatus.DONE) {
                lists.quizDONE.add(quiz);
            }
        }
        return lists;
    }
}
