package com.chokri.controller;

import com.chokri.repository.JsonDataStore;
import com.chokri.controller.QuestionController;
import com.chokri.controller.QuizController;
import com.chokri.model.question.QuestionText;
import com.chokri.model.question.QuestionQCM;
import com.chokri.model.question.Question;

import org.junit.jupiter.api.*;
import java.util.Arrays;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TestQuestionUpdate {

    private Path tempDir;
    private JsonDataStore dataStore;
    private QuizController quizController;
    private QuestionController questionController;

    @BeforeAll
    void setup() throws Exception {
        tempDir = Files.createTempDirectory("quiz-test");
        dataStore = JsonDataStore.createForTest(tempDir);
        String teacherId = "prof-test";
        quizController = new QuizController(null, dataStore, teacherId);
        questionController = new QuestionController(quizController, dataStore);
    }

    @AfterAll
    void cleanup() throws Exception {
        Files.walk(tempDir).sorted((a, b) -> b.compareTo(a)).forEach(path -> {
            try { Files.delete(path); } catch (Exception e) {}
        });
    }

    @Test
    void testTextQuestionUpdate() {
        QuestionText textQuestion = (QuestionText) questionController.createTextQuestion("Original Title", "answer1,answer2", 5);
        String originalId = textQuestion.getId();

        textQuestion.setTitle("Updated Title");
        textQuestion.setPoints(10);
        textQuestion.setAnswersFromCSV("new_answer1,new_answer2,new_answer3");

        boolean updateResult = questionController.updateQuestion(textQuestion);
        assertTrue(updateResult, "La mise à jour doit réussir");

        Question retrievedQuestion = questionController.getQuestionById(originalId).orElse(null);
        assertNotNull(retrievedQuestion, "La question doit être retrouvée");
        assertInstanceOf(QuestionText.class, retrievedQuestion);

        QuestionText updatedText = (QuestionText) retrievedQuestion;
        assertEquals("Updated Title", updatedText.getTitle());
        assertEquals(10, updatedText.getPoints());
        assertEquals("new_answer1, new_answer2, new_answer3", updatedText.getAnswersAsCSV());
    }

    @Test
    void testQCMQuestionUpdate() {
        QuestionQCM qcmQuestion = (QuestionQCM) questionController.createQCMQuestion(
                "Original QCM",
                Arrays.asList("Option1", "Option2", "Option3"),
                Arrays.asList(0, 2),
                15
        );

        qcmQuestion.setTitle("Updated QCM");
        qcmQuestion.setPoints(20);
        qcmQuestion.setOptions(Arrays.asList("New Option1", "New Option2", "New Option3", "New Option4"));
        qcmQuestion.setCorrectOptionIndices(Arrays.asList(1, 3));

        boolean qcmUpdateResult = questionController.updateQuestion(qcmQuestion);
        assertTrue(qcmUpdateResult, "La mise à jour QCM doit réussir");

        Question retrievedQCM = questionController.getQuestionById(qcmQuestion.getId()).orElse(null);
        assertNotNull(retrievedQCM, "La question QCM doit être retrouvée");
        assertInstanceOf(QuestionQCM.class, retrievedQCM);

        QuestionQCM updatedQCM = (QuestionQCM) retrievedQCM;
        assertEquals("Updated QCM", updatedQCM.getTitle());
        assertEquals(20, updatedQCM.getPoints());
        assertEquals(4, updatedQCM.getOptions().size());
        assertEquals("New Option1", updatedQCM.getOptions().get(0));
        assertTrue(updatedQCM.getCorrectOptionIndices().contains(1));
        assertTrue(updatedQCM.getCorrectOptionIndices().contains(3));
    }
}
