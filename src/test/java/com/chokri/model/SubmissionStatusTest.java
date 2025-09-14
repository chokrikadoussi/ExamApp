package com.chokri.model;

import com.chokri.controller.QuestionController;
import com.chokri.controller.QuizController;
import com.chokri.model.question.Question;
import com.chokri.model.quiz.Quiz;
import com.chokri.model.submission.Submission;
import com.chokri.model.submission.SubmissionStatus;
import com.chokri.repository.JsonDataStore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.util.Arrays;

/**
 * Test pour vérifier le bon fonctionnement du changement de statut des soumissions
 * après la correction manuelle.
 */
public class SubmissionStatusTest {

    @TempDir
    Path tempDir;

    private Submission submission;
    private Quiz quiz;
    private JsonDataStore dataStore;
    private QuestionController questionController;

    @BeforeEach
    void setUp() {
        dataStore = JsonDataStore.createForTest(tempDir);
        String teacherId = "teacher123";
        QuizController quizController = new QuizController(null, dataStore, teacherId);
        questionController = new QuestionController(quizController, dataStore);

        // Créer un quiz avec des questions ouvertes (nécessitant correction manuelle)
        quiz = new Quiz();
        quiz.setTitle("Test Quiz avec questions ouvertes");
        quiz.setTeacherId("teacher123");

        // Créer une question ouverte (classe Question de base)
        Question openQuestion1 = new Question();
        openQuestion1.setTitle("Question ouverte 1");
        openQuestion1.setPoints(10);

        Question openQuestion2 = new Question();
        openQuestion2.setTitle("Question ouverte 2");
        openQuestion2.setPoints(15);

        // Ajouter les questions directement dans le datastore (pour le test)
        dataStore.getAllQuestions().add(openQuestion1);
        dataStore.getAllQuestions().add(openQuestion2);

        quiz.setQuestionIds(Arrays.asList(openQuestion1.getId(), openQuestion2.getId()));
        dataStore.saveQuiz(quiz);

        // Créer une soumission
        submission = new Submission(quiz);
        submission.setStudentId("student123");
    }

    @Test
    void testSubmissionStatusAfterPartialManualGrading() {
        // Marquer manuellement les questions ouvertes comme nécessitant correction manuelle
        String firstQuestionId = quiz.getQuestionIds().get(0);
        String secondQuestionId = quiz.getQuestionIds().get(1);

        submission.setManualGradingForQuestion(firstQuestionId, true);
        submission.setManualGradingForQuestion(secondQuestionId, true);

        submission.updateStatusAfterSubmission();

        // APRÈS NOTRE CORRECTIF: Le statut devrait être GRADING car il y a des questions ouvertes non notées
        assertEquals(SubmissionStatus.GRADING, submission.getStatus());
        assertFalse(submission.isFullyGraded());

        // Noter seulement la première question
        submission.setManualScoreForQuestion(firstQuestionId, 8);

        // Recalculer le statut
        submission.calculateAutomaticScore(dataStore);
        submission.updateStatusAfterSubmission();

        // Le statut devrait encore être GRADING car la 2ème question n'est pas notée
        assertEquals(SubmissionStatus.GRADING, submission.getStatus());
        assertFalse(submission.isFullyGraded());
    }

    @Test
    void testSubmissionStatusAfterCompleteManualGrading() {
        // Marquer manuellement les questions ouvertes comme nécessitant correction manuelle
        String firstQuestionId = quiz.getQuestionIds().get(0);
        String secondQuestionId = quiz.getQuestionIds().get(1);

        submission.setManualGradingForQuestion(firstQuestionId, true);
        submission.setManualGradingForQuestion(secondQuestionId, true);

        submission.updateStatusAfterSubmission();

        // Le statut devrait être GRADING car il y a des questions ouvertes non notées
        assertEquals(SubmissionStatus.GRADING, submission.getStatus());
        assertFalse(submission.isFullyGraded());

        // Noter toutes les questions
        submission.setManualScoreForQuestion(firstQuestionId, 8);
        submission.setManualScoreForQuestion(secondQuestionId, 12);

        // Recalculer le statut
        submission.calculateAutomaticScore(dataStore);
        submission.updateStatusAfterSubmission();

        // Le statut devrait maintenant être DONE car toutes les questions sont notées
        assertEquals(SubmissionStatus.DONE, submission.getStatus());
        assertTrue(submission.isFullyGraded());
    }

    @Test
    void testSubmissionWithoutManualGradingRequired() {
        // Créer un quiz avec des questions automatiques
        Quiz autoQuiz = new Quiz();
        autoQuiz.setTitle("Quiz automatique");
        autoQuiz.setTeacherId("teacher123");
        autoQuiz.setQuestionIds(Arrays.asList()); // Pas de questions pour simplifier

        Submission autoSubmission = new Submission(autoQuiz);
        autoSubmission.setStudentId("student456");

        // Calculer le score et mettre à jour le statut
        autoSubmission.calculateAutomaticScore(dataStore);
        autoSubmission.updateStatusAfterSubmission();

        // Le statut devrait être DONE immédiatement car pas de correction manuelle requise
        assertEquals(SubmissionStatus.DONE, autoSubmission.getStatus());
        assertTrue(autoSubmission.isFullyGraded());
    }
}