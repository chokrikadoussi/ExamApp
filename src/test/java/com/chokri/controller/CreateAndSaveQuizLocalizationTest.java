// java
package com.chokri.controller;

import com.chokri.model.quiz.Quiz;
import com.chokri.repository.JsonDataStore;
import com.chokri.view.teacher.TeacherView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CreateAndSaveQuizLocalizationTest {
    private QuizController controller;
    private TeacherView teacherView;
    private JsonDataStore dataStore;

    @BeforeEach
    void setUp() {
        teacherView = mock(TeacherView.class);
        dataStore = mock(JsonDataStore.class);
    }

    @Test
    void createNewQuiz_should_set_teacherId_from_controller() {
        String teacherId = "prof-test";
        controller = new QuizController(teacherView, dataStore, teacherId) {
            @Override
            protected JsonDataStore getDataStore() {
                return dataStore;
            }
        };

        boolean created = controller.createNewQuiz("Titre", 30, teacherId);
        assertTrue(created);

        Quiz quiz = controller.getCurrentQuiz();
        assertNotNull(quiz);
        // Attendu : teacherId du controller utilisé
        assertEquals(teacherId, quiz.getTeacherId());
    }

    @Test
    void createAndSaveQuiz_when_passedNullUserId_should_result_in_null_teacherId() {
        String teacherId = "prof-test";
        controller = new QuizController(teacherView, dataStore, teacherId) {
            @Override
            protected JsonDataStore getDataStore() {
                return dataStore;
            }
        };

        // Simuler la persistance réussie
        when(dataStore.saveQuiz(any(Quiz.class))).thenAnswer(invocation -> true);

        // Vérifie qu'une exception est levée si userId est null
        assertThrows(IllegalArgumentException.class, () -> {
            controller.createAndSaveQuiz("Titre2", 20, null);
        });
    }
}
