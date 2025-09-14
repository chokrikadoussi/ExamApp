package com.chokri.model;

import com.chokri.model.question.QuestionNum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuestionNumTest {
    private QuestionNum question;
    private String expectedTitle;
    private int expectedPoints;
    private double expectedCorrectAnswer;
    private double expectedTolerance;

    @BeforeEach
    void setUp() {
        expectedTitle = "Quelle est la racine carrée de 2 ?";
        expectedPoints = 3;
        expectedCorrectAnswer = 1.4142;
        expectedTolerance = 0.0001;
        question = new QuestionNum(expectedTitle, expectedCorrectAnswer, expectedTolerance, expectedPoints);
    }

    @Test
    void constructor_ShouldInitializeCorrectly() {
        assertNotNull(question.getId(), "L'ID ne devrait pas être null");
        assertEquals(expectedTitle, question.getTitle(), "Le titre devrait correspondre");
        assertEquals(expectedPoints, question.getPoints(), "Les points devraient correspondre");
        assertEquals(expectedCorrectAnswer, question.getAnswer(), "La réponse correcte devrait correspondre");
        assertEquals(expectedTolerance, question.getMarginOfError(), "La tolérance devrait correspondre");
    }

    @Test
    void validateAnswer_WithExactAnswer_ShouldReturnTrue() {
        assertTrue(question.checkAnswer("1.4142"),
            "La validation devrait retourner true pour la réponse exacte");
    }

    @Test
    void validateAnswer_WithinTolerance_ShouldReturnTrue() {
        assertTrue(question.checkAnswer("1.4143"),
            "La validation devrait retourner true pour une réponse dans la tolérance");
    }

    @Test
    void validateAnswer_OutsideTolerance_ShouldReturnFalse() {
        assertFalse(question.checkAnswer("1.42"),
            "La validation devrait retourner false pour une réponse hors tolérance");
    }

    @Test
    void validateAnswer_WithInvalidFormat_ShouldReturnFalse() {
        assertFalse(question.checkAnswer("abc"),
            "La validation devrait retourner false pour un format invalide");
    }

    @Test
    void validateAnswer_WithEmptyAnswer_ShouldReturnFalse() {
        assertFalse(question.checkAnswer(""),
            "La validation devrait retourner false pour une réponse vide");
    }

    @Test
    void validateAnswer_WithNullAnswer_ShouldReturnFalse() {
        assertFalse(question.checkAnswer(null),
            "La validation devrait retourner false pour une réponse null");
    }
}
