package com.chokri.controller;

import com.chokri.model.question.*;
import com.chokri.model.quiz.Quiz;
import com.chokri.repository.JsonDataStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuestionControllerTest {
    private QuestionController controller;
    private QuizController quizController;
    private JsonDataStore dataStore;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        // Utiliser un répertoire temporaire pour les tests
        dataStore = JsonDataStore.createForTest(tempDir);
        String teacherId = "prof-test";
        // Créer un quiz pour les tests
        Quiz quiz = new Quiz("Test Quiz", 30, teacherId);
        quizController = new QuizController(null, dataStore, teacherId);
        quizController.createNewQuiz(quiz.getTitle(), quiz.getTimeLimit(), quiz.getTeacherId());
        quizController.saveQuiz(); // Ajout de cette ligne pour sauvegarder le quiz
        quizController.setCurrentQuiz(quizController.getAllQuizzes().getFirst());

        controller = new QuestionController(quizController, dataStore);
    }

    @Test
    void createTextQuestion_WithValidData_ShouldCreateQuestion() {
        String title = "Quelle est la capitale de la France ?";
        String answer = "Paris";
        int points = 2;

        Question question = controller.createTextQuestion(title, answer, points);

        assertNotNull(question);
        assertInstanceOf(QuestionText.class, question);
        assertEquals(title, question.getTitle());
        assertEquals(points, question.getPoints());
        assertEquals(answer, ((QuestionText) question).getAnswersAsCSV());
    }

    @Test
    void createTextQuestion_WithEmptyTitle_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            controller.createTextQuestion("", "Paris", 2));
        assertThrows(IllegalArgumentException.class, () ->
            controller.createTextQuestion(null, "Paris", 2));
    }

    @Test
    void createNumericQuestion_WithValidData_ShouldCreateQuestion() {
        String title = "Combien fait 2 + 2 ?";
        double answer = 4.0;
        double errorMargin = 0.1;
        int points = 3;

        Question question = controller.createNumericQuestion(title, answer, errorMargin, points);

        assertNotNull(question);
        assertInstanceOf(QuestionNum.class, question);
        assertEquals(title, question.getTitle());
        assertEquals(points, question.getPoints());
        assertEquals(4.0, ((QuestionNum) question).getAnswer(), 0.001);
        assertEquals(0.1, ((QuestionNum) question).getMarginOfError(), 0.001);
    }

    @Test
    void createQCMQuestion_WithValidData_ShouldCreateQuestion() {
        String title = "Quelles sont les couleurs primaires ?";
        String[] options = {"Rouge", "Vert", "Bleu", "Jaune"};
        List<String> optionsList = List.of(options);
        int correctIndex = 0;
        int points = 2;

        Question question = controller.createQCMQuestion(title, optionsList, correctIndex, points);

        assertNotNull(question);
        assertInstanceOf(QuestionQCM.class, question);
        assertEquals(title, question.getTitle());
        assertEquals(points, question.getPoints());
        // assertEquals("Rouge", ((QuestionQCM) question).getCorrectOptionIndices());
        assertEquals(4, ((QuestionQCM) question).getOptions().size());
    }

    @Test
    void createQCMQuestion_WithInvalidIndex_ShouldThrowException() {
        String[] options = {"Option 1", "Option 2"};
        List<String> optionsList = List.of(options);
        assertThrows(IllegalArgumentException.class, () ->
            controller.createQCMQuestion("Title", optionsList, -1, 1));
        assertThrows(IllegalArgumentException.class, () ->
            controller.createQCMQuestion("Title", optionsList, 2, 1));
    }

    @Test
    void createYesNoQuestion_WithValidData_ShouldCreateQuestion() {
        String title = "La Terre est-elle plate ?";
        boolean correctAnswer = false;
        int points = 1;

        Question question = controller.createYesNoQuestion(title, correctAnswer, points);

        assertNotNull(question);
        assertInstanceOf(QuestionYesNo.class, question);
        assertEquals(title, question.getTitle());
        assertEquals(points, question.getPoints());
        assertFalse(((QuestionYesNo) question).isCorrectAnswer());
    }

    @Test
    void createAnyQuestion_WithInvalidPoints_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
            controller.createTextQuestion("Title", "Answer", 0));
        assertThrows(IllegalArgumentException.class, () ->
            controller.createTextQuestion("Title", "Answer", -1));
    }

    @Test
    void getCurrentQuestion_AfterCreation_ShouldReturnLastCreatedQuestion() {
        Question question = controller.createTextQuestion("Test", "Answer", 1);
        assertSame(question, controller.getCurrentQuestion());
    }
}
