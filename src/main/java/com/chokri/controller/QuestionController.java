package com.chokri.controller;

import com.chokri.model.question.*;
import com.chokri.model.quiz.Quiz;
import com.chokri.repository.JsonDataStore;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class QuestionController {
    private final JsonDataStore dataStore;
    private Question currentQuestion;
    private final QuizController quizController;

    public QuestionController(QuizController quizController, JsonDataStore dataStore) {
        this.dataStore = dataStore;
        this.quizController = quizController;
    }

    public Question createTextQuestion(String title, String answersCSV, int points) {
        validateCommonFields(title, points);
        if (answersCSV == null || answersCSV.trim().isEmpty()) {
            throw new IllegalArgumentException("La réponse ne peut pas être vide");
        }

        currentQuestion = new QuestionText(title, answersCSV, points);
        List<Question> questions = getAllQuestions();
        questions.add(currentQuestion);
        dataStore.saveQuestions(questions);

        // Ajouter la question au quiz courant
        addQuestionToCurrentQuiz(currentQuestion.getId());

        return currentQuestion;
    }

    public Question createNumericQuestion(String title, double answer, double marginOfError, int points) {
        validateCommonFields(title, points);

        if (marginOfError <= 0) {
            throw new IllegalArgumentException("La marge d'erreur doit être positive");
        }

        currentQuestion = new QuestionNum(title, answer, marginOfError, points);
        List<Question> questions = getAllQuestions();
        questions.add(currentQuestion);
        dataStore.saveQuestions(questions);

        // Ajouter la question au quiz courant
        addQuestionToCurrentQuiz(currentQuestion.getId());

        return currentQuestion;
    }

    public Question createQCMQuestion(String title, List<String> options, List<Integer> correctIndices, int points) {
        validateCommonFields(title, points);
        if (options == null || options.size() < 2) {
            throw new IllegalArgumentException("Un QCM doit avoir au moins 2 options");
        }
        if (correctIndices == null || correctIndices.isEmpty()) {
            throw new IllegalArgumentException("Il doit y avoir au moins une bonne réponse");
        }
        if (options.stream().anyMatch(opt -> opt == null || opt.trim().isEmpty())) {
            throw new IllegalArgumentException("Les options ne peuvent pas être vides");
        }
        for (Integer idx : correctIndices) {
            if (idx == null || idx < 0 || idx >= options.size()) {
                throw new IllegalArgumentException("L'index de la/les réponse(s) correcte(s) est invalide");
            }
        }
        currentQuestion = new QuestionQCM(title, options.toArray(new String[0]), correctIndices, points);
        List<Question> questions = getAllQuestions();
        questions.add(currentQuestion);
        dataStore.saveQuestions(questions);
        addQuestionToCurrentQuiz(currentQuestion.getId());
        return currentQuestion;
    }

    // Surcharge pour QCM à réponse unique
    public Question createQCMQuestion(String title, List<String> options, int correctIndex, int points) {
        return createQCMQuestion(title, options, List.of(correctIndex), points);
    }

    public boolean canRemoveQCMOption(int totalOptions) {
        return totalOptions > 2;
    }

    public Question createYesNoQuestion(String title, boolean correctAnswer, int points) {
        validateCommonFields(title, points);
        currentQuestion = new QuestionYesNo(title, correctAnswer, points);
        List<Question> questions = getAllQuestions();
        questions.add(currentQuestion);
        dataStore.saveQuestions(questions);

        // Ajouter la question au quiz courant
        addQuestionToCurrentQuiz(currentQuestion.getId());

        return currentQuestion;
    }

    public Question createOpenQuestion(String title, int points) {
        validateCommonFields(title, points);

        currentQuestion = new Question(title, points);
        List<Question> questions = getAllQuestions();
        questions.add(currentQuestion);
        dataStore.saveQuestions(questions);

        // Ajouter la question au quiz courant
        addQuestionToCurrentQuiz(currentQuestion.getId());

        return currentQuestion;
    }

    private void addQuestionToCurrentQuiz(String questionId) {
        Quiz currentQuiz = quizController.getCurrentQuiz();
        if (currentQuiz != null) {
            currentQuiz.addQuestionById(questionId);
            dataStore.updateQuiz(currentQuiz);
        }
    }

    private void validateCommonFields(String title, int points) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre ne peut pas être vide");
        }
        if (points <= 0) {
            throw new IllegalArgumentException("Le nombre de points doit être un entier positif");
        }
    }

    public Question getCurrentQuestion() {
        return currentQuestion;
    }

    public List<Question> getAllQuestions() {
        List<Question> questions = dataStore.getAllQuestions();
        return (questions != null) ? questions : new ArrayList<>();
    }

    public Optional<Question> getQuestionById(String id) {
        return getAllQuestions().stream()
                .filter(q -> q.getId().equals(id))
                .findFirst();
    }

    public List<Question> getQuestionsByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        List<Question> allQuestions = getAllQuestions();
        return allQuestions.stream()
                .filter(q -> ids.contains(q.getId()))
                .sorted(Comparator.comparingInt(q -> ids.indexOf(q.getId())))
                .collect(java.util.stream.Collectors.toList());
    }

    public void deleteQuestion(String id) {
        List<Question> questions = getAllQuestions();
        questions.removeIf(q -> q.getId().equals(id));
        dataStore.saveQuestions(questions);
    }

    public boolean validateAnswer(Question question, String answer) {
        if (question == null || answer == null) {
            return false;
        }

        // La validation est déléguée à chaque type de question
        return question.checkAnswer(answer);
    }

    public int calculatePoints(Question question, String answer) {
        if (validateAnswer(question, answer)) {
            return question.getPoints();
        }
        return 0;
    }

    public boolean updateQuestion(Question question) {
        if (question == null || question.getId() == null) {
            return false;
        }

        List<Question> questions = getAllQuestions();
        boolean found = false;

        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getId().equals(question.getId())) {
                questions.set(i, question);
                found = true;
                break;
            }
        }

        if (found) {
            try {
                dataStore.saveQuestions(questions);
                return true;
            } catch (Exception e) {
                System.err.println("Error updating question: " + e.getMessage());
                return false;
            }
        }

        return false;
    }
}
