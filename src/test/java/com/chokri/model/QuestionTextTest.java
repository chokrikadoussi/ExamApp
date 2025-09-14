package com.chokri.model;

import com.chokri.model.question.QuestionText;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuestionTextTest {
    private QuestionText question;
    private String expectedTitle;
    private int expectedPoints;
    private String expectedCorrectAnswer;

    @BeforeEach
    void setUp() {
        expectedTitle = "Quelle est la capitale de la France ?";
        expectedPoints = 2;
        expectedCorrectAnswer = "Paris";
        question = new QuestionText(expectedTitle, expectedCorrectAnswer, expectedPoints);
    }

    @Test
    void constructor_ShouldInitializeCorrectly() {
        assertNotNull(question.getId(), "L'ID ne devrait pas être null");
        assertEquals(expectedTitle, question.getTitle(), "Le titre devrait correspondre");
        assertEquals(expectedPoints, question.getPoints(), "Les points devraient correspondre");
        assertEquals(expectedCorrectAnswer, question.getAnswersAsCSV(), "La réponse correcte devrait correspondre");
    }

    @Test
    void validateAnswer_WithCorrectAnswer_ShouldReturnTrue() {
        assertTrue(question.checkAnswer("Paris"), "La validation devrait retourner true pour la bonne réponse");
    }

    @Test
    void validateAnswer_WithIncorrectAnswer_ShouldReturnFalse() {
        assertFalse(question.checkAnswer("Londres"), "La validation devrait retourner false pour une mauvaise réponse");
    }

    @Test
    void validateAnswer_WithCaseInsensitiveCorrectAnswer_ShouldReturnTrue() {
        assertTrue(question.checkAnswer("paris"), "La validation devrait ignorer la casse");
    }

    @Test
    void validateAnswer_WithNullAnswer_ShouldReturnFalse() {
        assertFalse(question.checkAnswer(null), "La validation devrait retourner false pour une réponse null");
    }
}
