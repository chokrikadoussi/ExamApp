package com.chokri.controller;

import com.chokri.model.quiz.Quiz;
import com.chokri.repository.JsonDataStore;
import com.chokri.view.teacher.TeacherView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QuizControllerTest {
    private QuizController controller;
    private TeacherView teacherView;
    private JsonDataStore dataStore;

    @BeforeEach
    void setUp() {
        // Créer des mocks
        teacherView = mock(TeacherView.class);
        dataStore = mock(JsonDataStore.class);
        String teacherId = "prof-test";

        // Créer le controller avec un mock de dataStore
        controller = new QuizController(teacherView, dataStore, teacherId) {
            @Override
            protected JsonDataStore getDataStore() {
                return dataStore;
            }
        };

        // Configuration par défaut des mocks
        when(dataStore.saveQuiz(any(Quiz.class))).thenReturn(true);
        when(dataStore.updateQuiz(any(Quiz.class))).thenReturn(true);
        when(dataStore.deleteQuiz(anyString())).thenReturn(true);
    }

    @Test
    void createNewQuiz_WithValidData_ShouldReturnTrue() {
        boolean result = controller.createNewQuiz("Test Quiz", 30, "prof-test");
        assertTrue(result);

        Quiz quiz = controller.getCurrentQuiz();
        assertNotNull(quiz);
        assertEquals("Test Quiz", quiz.getTitle());
        assertEquals(30, quiz.getTimeLimit());
        assertEquals("prof-test", quiz.getTeacherId());
    }

    @Test
    void createNewQuiz_WithEmptyTitle_ShouldReturnFalse() {
        assertFalse(controller.createNewQuiz("", 30, "prof-test"));
        assertFalse(controller.createNewQuiz("   ", 30, "prof-test"));
        assertNull(controller.getCurrentQuiz());
    }

    @Test
    void createNewQuiz_WithNullTitle_ShouldReturnFalse() {
        assertFalse(controller.createNewQuiz(null, 30, "prof-test"));
        assertNull(controller.getCurrentQuiz());
    }

    @Test
    void saveQuiz_ShouldCallDataStoreSaveQuiz() {
        // Créer un quiz
        controller.createNewQuiz("Test Quiz", 30, "prof-test");
        Quiz quiz = controller.getCurrentQuiz();

        // Configurer le mock
        when(dataStore.saveQuiz(quiz)).thenReturn(true);

        // Appeler la méthode à tester
        boolean result = controller.saveQuiz();

        // Vérifier le résultat
        assertTrue(result);
        verify(dataStore).saveQuiz(quiz);
    }

    @Test
    void saveQuiz_WithSpecificQuiz_ShouldCallDataStoreSaveQuiz() {
        // Créer un quiz spécifique
        Quiz quiz = new Quiz("Specific Quiz", 45, "prof-test");

        // Configurer le mock
        when(dataStore.saveQuiz(quiz)).thenReturn(true);

        // Appeler la méthode à tester
        boolean result = controller.saveQuiz(quiz);

        // Vérifier le résultat
        assertTrue(result);
        verify(dataStore).saveQuiz(quiz);
    }

    @Test
    void getAllQuizzes_ShouldReturnQuizzesFromDataStore() {
        // Créer des quiz de test
        List<Quiz> quizzes = Arrays.asList(
            new Quiz("Quiz 1", 30, "prof-test"),
            new Quiz("Quiz 2", 45, "prof-test")
        );

        // Configurer le mock
        when(dataStore.getAllQuizzes()).thenReturn(quizzes);

        // Appeler la méthode à tester
        List<Quiz> result = controller.getAllQuizzes();

        // Vérifier le résultat
        assertEquals(quizzes, result);
        verify(dataStore).getAllQuizzes();
    }

    @Test
    void getQuizById_ShouldReturnQuizFromDataStore() {
        // Créer un quiz de test
        Quiz quiz = new Quiz("Test Quiz", 30, "prof-test");
        String id = quiz.getId();

        // Configurer le mock
        when(dataStore.getQuizById(id)).thenReturn(Optional.of(quiz));

        // Appeler la méthode à tester
        Optional<Quiz> result = controller.getQuizById(id);

        // Vérifier le résultat
        assertTrue(result.isPresent());
        assertEquals(quiz, result.get());
        verify(dataStore).getQuizById(id);
    }

    @Test
    void deleteQuiz_ShouldRemoveQuizFromDataStore() {
        // Créer un quiz
        String id = "test-id";

        // Configurer le mock
        when(dataStore.deleteQuiz(id)).thenReturn(true);

        // Appeler la méthode à tester
        boolean result = controller.deleteQuiz(id);

        // Vérifier le résultat
        assertTrue(result);
        verify(dataStore).deleteQuiz(id);
    }

    @Test
    void updateQuiz_ShouldUpdateExistingQuiz() {
        // Créer un quiz
        Quiz quiz = new Quiz("Original Quiz", 30, "prof-test");

        // Configurer le mock
        when(dataStore.updateQuiz(quiz)).thenReturn(true);

        // Modifier le quiz
        quiz.setTitle("Updated Quiz");
        quiz.setTimeLimit(45);

        // Appeler la méthode à tester
        boolean result = controller.updateQuiz(quiz);

        // Vérifier le résultat
        assertTrue(result);
        verify(dataStore).updateQuiz(quiz);
    }

    @Test
    void setQuizPublishStatus_WithExistingQuiz_ShouldUpdateAndReturnTrue() {
        // Créer un quiz
        Quiz quiz = new Quiz("Test Quiz", 30, "prof-test");
        String id = quiz.getId();

        // Configurer le mock
        when(dataStore.getQuizById(id)).thenReturn(Optional.of(quiz));
        when(dataStore.updateQuiz(any(Quiz.class))).thenReturn(true);

        // Appeler la méthode à tester
        boolean result = controller.setQuizPublishStatus(id, true);

        // Vérifier le résultat
        assertTrue(result);
        verify(dataStore).updateQuiz(any(Quiz.class));
    }

    @Test
    void setQuizPublishStatus_WithNonExistingQuiz_ShouldReturnFalse() {
        // Appeler la méthode à tester avec un ID inexistant
        boolean result = controller.setQuizPublishStatus("non-existing-quiz-id", true);

        // Vérifier le résultat
        assertFalse(result);
    }

    @Test
    void addQuestionToCurrentQuiz_WithValidQuestionAndQuiz_ShouldUpdateAndReturnTrue() {
        // Créer un quiz
        controller.createNewQuiz("Test Quiz", 30, "prof-test");
        Quiz quiz = controller.getCurrentQuiz();

        // Configurer le mock
        when(dataStore.updateQuiz(any(Quiz.class))).thenReturn(true);

        // Appeler la méthode à tester
        boolean result = controller.addQuestionToCurrentQuiz("question-id");

        // Vérifier le résultat
        assertTrue(result);
        verify(dataStore).updateQuiz(quiz);
    }

    @Test
    void addQuestionToCurrentQuiz_WithNullQuiz_ShouldReturnFalse() {
        // S'assurer que le quiz courant est null
        controller.setCurrentQuiz(null);

        // Appeler la méthode à tester
        boolean result = controller.addQuestionToCurrentQuiz("test-question-id");

        // Vérifier le résultat
        assertFalse(result);
    }

    @Test
    void removeQuestionFromCurrentQuiz_WithValidQuestionAndQuiz_ShouldUpdateAndReturnTrue() {
        // Créer un quiz et ajouter une question
        controller.createNewQuiz("Test Quiz", 30, "prof-test");
        Quiz quiz = controller.getCurrentQuiz();
        String questionId = "question-id";
        quiz.addQuestionById(questionId);

        // Configurer le mock
        when(dataStore.updateQuiz(any(Quiz.class))).thenReturn(true);

        // Appeler la méthode à tester
        boolean result = controller.removeQuestionFromCurrentQuiz(questionId);

        // Vérifier le résultat
        assertTrue(result);
        verify(dataStore).updateQuiz(quiz);
    }

    @Test
    void removeQuestionFromCurrentQuiz_WithNullQuiz_ShouldReturnFalse() {
        // S'assurer que le quiz courant est null
        controller.setCurrentQuiz(null);

        // Appeler la méthode à tester
        boolean result = controller.removeQuestionFromCurrentQuiz("test-question-id");

        // Vérifier le r��sultat
        assertFalse(result);
    }

    @Test
    void moveQuestion_IdAbsent_ShouldReturnFalse() {
        controller.createNewQuiz("Quiz", 10, "prof-test");
        Quiz quiz = controller.getCurrentQuiz();
        quiz.setQuestionIds(Arrays.asList("q1", "q2", "q3"));
        assertFalse(controller.moveQuestion("absent", true));
        assertFalse(controller.moveQuestion("absent", false));
    }

    @Test
    void moveQuestion_AlreadyFirst_ShouldReturnFalse() {
        controller.createNewQuiz("Quiz", 10, "prof-test");
        Quiz quiz = controller.getCurrentQuiz();
        quiz.setQuestionIds(Arrays.asList("q1", "q2", "q3"));
        assertFalse(controller.moveQuestion("q1", true));
    }

    @Test
    void moveQuestion_AlreadyLast_ShouldReturnFalse() {
        controller.createNewQuiz("Quiz", 10, "prof-test");
        Quiz quiz = controller.getCurrentQuiz();
        quiz.setQuestionIds(Arrays.asList("q1", "q2", "q3"));
        assertFalse(controller.moveQuestion("q3", false));
    }


    @Test
    void moveQuestion_NormalMoveUpAndDown_ShouldSucceed() {
        controller.createNewQuiz("Quiz", 10, "prof-test");
        Quiz quiz = controller.getCurrentQuiz();
        quiz.addQuestionById("q1");
        quiz.addQuestionById("q2");
        quiz.addQuestionById("q3");
        assertTrue(controller.moveQuestion("q2", true));
        assertEquals(Arrays.asList("q2", "q1", "q3"), quiz.getQuestionIds());
        assertTrue(controller.moveQuestion("q1", false));
        assertEquals(Arrays.asList("q2", "q3", "q1"), quiz.getQuestionIds());
    }

}
