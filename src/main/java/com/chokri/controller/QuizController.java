package com.chokri.controller;

import com.chokri.model.quiz.Quiz;
import com.chokri.model.user.User;
import com.chokri.repository.JsonDataStore;
import com.chokri.view.teacher.TeacherView;

import java.util.List;
import java.util.Optional;

public class QuizController {
    private Quiz currentQuiz;
    private final JsonDataStore dataStore;
    private final TeacherView teacherView;
    private final String teacherId;

    public QuizController(TeacherView teacherView, JsonDataStore dataStore, String teacherId) {
        this.teacherView = teacherView;
        this.dataStore = dataStore;
        this.teacherId = teacherId;
    }

    protected JsonDataStore getDataStore() {
        return dataStore;
    }

    public boolean createNewQuiz(String title, int timeLimit, String teacherId) {
        if (title == null || title.trim().isEmpty()) {
            return false;
        }

        currentQuiz = new Quiz(title, timeLimit, teacherId);
        return true;
    }

    public Quiz getCurrentQuiz() {
        return currentQuiz;
    }

    public boolean saveQuiz() {
        if (currentQuiz != null) {
            return getDataStore().saveQuiz(currentQuiz);
        }
        return false;
    }

    public boolean saveQuiz(Quiz quiz) {
        if (quiz != null) {
            return getDataStore().saveQuiz(quiz);
        }
        return false;
    }

    public void navigateToQuestionCreation() {
        teacherView.showCreateQuestionView();
    }

    public Quiz createAndSaveQuiz(String title, int timeLimit, String userId) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre du quiz ne peut pas être vide.");
        }
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("L'identifiant de l'enseignant ne peut pas être vide ou null.");
        }
        Quiz newQuiz = new Quiz(title, timeLimit, userId);
        if (dataStore.saveQuiz(newQuiz)) {
            this.currentQuiz = newQuiz;
            return newQuiz;
        }
        return null;
    }

    /**
     * Récupère tous les quiz disponibles
     * @return Liste des quiz
     */
    public List<Quiz> getAllQuizzes() {
        return getDataStore().getAllQuizzes();
    }

    public List<Quiz> getAllQuizzesByTeacher(String teacherId) {
        return getDataStore().getAllQuizzes()
                .stream()
                .filter(quiz -> quiz.getTeacherId().equals(teacherId))
                .toList();
    }

    /**
     * Récupère un quiz par son ID
     * @param id L'identifiant du quiz
     * @return Le quiz s'il existe, sinon empty
     */
    public Optional<Quiz> getQuizById(String id) {
        return getDataStore().getQuizById(id);
    }

    /**
     * Supprime un quiz par son ID
     * @param id L'identifiant du quiz à supprimer
     */
    public boolean deleteQuiz(String id) {
        if (id != null && !id.isEmpty()) {
            return getDataStore().deleteQuiz(id);
        }
        return false;
    }

    /**
     * Met à jour un quiz existant
     * @param quiz Le quiz avec les modifications
     */
    public boolean updateQuiz(Quiz quiz) {
        if (quiz != null) {
            return getDataStore().updateQuiz(quiz);
        }
        return false;
    }

    /**
     * Définit le quiz courant
     * @param quiz Le quiz à définir comme courant
     */
    public void setCurrentQuiz(Quiz quiz) {
        this.currentQuiz = quiz;
    }

    /**
     * Publie ou dépublie un quiz
     * @param quizId L'identifiant du quiz
     * @param published Le nouveau statut de publication
     * @return true si la mise à jour a réussi, false sinon
     */
    public boolean setQuizPublishStatus(String quizId, boolean published) {
        Optional<Quiz> optQuiz = getDataStore().getQuizById(quizId);
        if (optQuiz.isPresent()) {
            Quiz quiz = optQuiz.get();
            quiz.setPublished(published);
            return getDataStore().updateQuiz(quiz);
        }
        return false;
    }

    /**
     * Ajoute une question au quiz courant
     * @param questionId L'identifiant de la question à ajouter
     * @return true si l'ajout a réussi, false sinon
     */
    public boolean addQuestionToCurrentQuiz(String questionId) {
        if (currentQuiz != null && questionId != null && !questionId.isEmpty()) {
            if (currentQuiz.addQuestionById(questionId)) {
                return getDataStore().updateQuiz(currentQuiz);
            }
        }
        return false;
    }

    /**
     * Supprime une question du quiz courant
     * @param questionId L'identifiant de la question à supprimer
     * @return true si la suppression a réussi, false sinon
     */
    public boolean removeQuestionFromCurrentQuiz(String questionId) {
        if (currentQuiz != null && questionId != null && !questionId.isEmpty()) {
            if (currentQuiz.removeQuestionById(questionId)) {
                return getDataStore().updateQuiz(currentQuiz);
            }
        }
        return false;
    }

    public boolean moveQuestion(String questionId, boolean moveUp) {
        if (currentQuiz != null && questionId != null) {
            List<String> questionIds = currentQuiz.getQuestionIds();
            int index = questionIds.indexOf(questionId);

            if (index == -1) return false;

            if (moveUp && index > 0) {
                // Déplacer vers le haut
                String temp = questionIds.get(index - 1);
                questionIds.set(index - 1, questionId);
                questionIds.set(index, temp);
                // Mettre à jour la liste dans le quiz
                currentQuiz.setQuestionIds(questionIds);
                return updateQuiz(currentQuiz);
            } else if (!moveUp && index < questionIds.size() - 1) {
                // Déplacer vers le bas
                String temp = questionIds.get(index + 1);
                questionIds.set(index + 1, questionId);
                questionIds.set(index, temp);
                // Mettre à jour la liste dans le quiz
                currentQuiz.setQuestionIds(questionIds);
                return updateQuiz(currentQuiz);
            }
        }
        return false;
    }
}
