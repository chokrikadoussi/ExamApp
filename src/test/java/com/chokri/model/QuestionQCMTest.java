package com.chokri.model;

import com.chokri.model.question.QuestionQCM;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuestionQCMTest {
    private QuestionQCM question;
    private String expectedTitle;
    private int expectedPoints;
    private String[] expectedOptions;
    private List<Integer> expectedCorrectAnswers;

    @BeforeEach
    void setUp() {
        expectedTitle = "Quels sont les langages de programmation orientés objet ?";
        expectedPoints = 3;
        expectedOptions = new String[]{"Java", "C", "Python", "Assembly"};
        expectedCorrectAnswers = List.of(1);
        question = new QuestionQCM(expectedTitle, expectedOptions, expectedCorrectAnswers, expectedPoints);
    }

    @Test
    void constructor_ShouldInitializeCorrectly() {
        assertNotNull(question.getId(), "L'ID ne devrait pas être null");
        assertEquals(expectedTitle, question.getTitle(), "Le titre devrait correspondre");
        assertEquals(expectedPoints, question.getPoints(), "Les points devraient correspondre");
        assertEquals(List.of(expectedOptions), question.getOptions(), "Les options devraient correspondre");
        assertEquals(expectedCorrectAnswers, question.getCorrectOptionIndices(), "Les réponses correctes devraient correspondre");
    }

    @Test
    void validateAnswer_WithAllCorrectAnswers_ShouldReturnTrue() {
        expectedCorrectAnswers = List.of(0, 2);
        question = new QuestionQCM(expectedTitle, expectedOptions, expectedCorrectAnswers, expectedPoints);
        assertTrue(question.checkAnswer("0,2"),
            "La validation devrait retourner true pour toutes les bonnes réponses");
    }

    @Test
    void validateAnswer_WithPartialCorrectAnswers_ShouldReturnFalse() {
        assertFalse(question.checkAnswer("Java"),
            "La validation devrait retourner false pour une réponse partielle");
    }

    @Test
    void validateAnswer_WithIncorrectAnswers_ShouldReturnFalse() {
        assertFalse(question.checkAnswer("C,Assembly"),
            "La validation devrait retourner false pour des mauvaises réponses");
    }

    @Test
    void validateAnswer_WithMixedCorrectAndIncorrectAnswers_ShouldReturnFalse() {
        assertFalse(question.checkAnswer("Java,C"),
            "La validation devrait retourner false pour un mélange de bonnes et mauvaises réponses");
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
