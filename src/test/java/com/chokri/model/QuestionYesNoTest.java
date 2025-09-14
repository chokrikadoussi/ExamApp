package com.chokri.model;

import com.chokri.model.question.QuestionYesNo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuestionYesNoTest {
    private QuestionYesNo question;
    private String expectedTitle;
    private int expectedPoints;
    private boolean expectedCorrectAnswer;

    @BeforeEach
    void setUp() {
        expectedTitle = "Java est-il un langage orienté objet ?";
        expectedPoints = 1;
        expectedCorrectAnswer = true;
        question = new QuestionYesNo(expectedTitle, expectedCorrectAnswer, expectedPoints);
    }

    @Test
    void constructor_ShouldInitializeCorrectly() {
        assertNotNull(question.getId(), "L'ID ne devrait pas être null");
        assertEquals(expectedTitle, question.getTitle(), "Le titre devrait correspondre");
        assertEquals(expectedPoints, question.getPoints(), "Les points devraient correspondre");
        assertEquals(expectedCorrectAnswer, question.isCorrectAnswer(), "La réponse correcte devrait correspondre");
        assertEquals("Vrai", question.getCorrectAnswerText(), "Le texte de la réponse devrait être 'Vrai'");
    }

    @Test
    void checkAnswer_WithCorrectVrai_ShouldReturnTrue() {
        assertTrue(question.checkAnswer("vrai"),
            "La validation devrait retourner true pour 'vrai' quand la réponse correcte est true");
    }

    @Test
    void checkAnswer_WithCorrectFaux_ShouldReturnTrue() {
        QuestionYesNo noQuestion = new QuestionYesNo("Python est-il un langage compilé ?", false, 1);
        assertTrue(noQuestion.checkAnswer("faux"),
            "La validation devrait retourner true pour 'faux' quand la réponse correcte est false");
    }

    @Test
    void checkAnswer_WithAlternativeInputs_ShouldReturnTrue() {
        // Test des différentes variantes pour "vrai"
        assertTrue(question.checkAnswer("v"), "Devrait accepter 'v'");
        assertTrue(question.checkAnswer("true"), "Devrait accepter 'true'");
        assertTrue(question.checkAnswer("1"), "Devrait accepter '1'");
        assertTrue(question.checkAnswer("t"), "Devrait accepter 't'");
    }

    @Test
    void checkAnswer_WithIncorrectAnswer_ShouldReturnFalse() {
        assertFalse(question.checkAnswer("faux"),
            "La validation devrait retourner false pour une mauvaise réponse");
    }

    @Test
    void checkAnswer_WithInvalidFormat_ShouldReturnFalse() {
        assertFalse(question.checkAnswer("peut-être"),
            "La validation devrait retourner false pour une réponse invalide");
    }

    @Test
    void checkAnswer_WithDifferentCase_ShouldReturnTrue() {
        assertTrue(question.checkAnswer("VRAI"),
            "La validation devrait être insensible à la casse");
        assertTrue(question.checkAnswer("Vrai"),
            "La validation devrait être insensible à la casse");
        assertTrue(question.checkAnswer("vRAi"),
            "La validation devrait être insensible à la casse");
    }

    @Test
    void checkAnswer_WithEmptyAnswer_ShouldReturnFalse() {
        assertFalse(question.checkAnswer(""),
            "La validation devrait retourner false pour une réponse vide");
        assertFalse(question.checkAnswer("   "),
            "La validation devrait retourner false pour une réponse avec uniquement des espaces");
    }

    @Test
    void checkAnswer_WithNullAnswer_ShouldReturnFalse() {
        assertFalse(question.checkAnswer(null),
            "La validation devrait retourner false pour une réponse null");
    }

    @Test
    void getCorrectAnswerText_ShouldReturnCorrectString() {
        assertEquals("Vrai", question.getCorrectAnswerText(),
            "Devrait retourner 'Vrai' quand correctAnswer est true");

        QuestionYesNo falseQuestion = new QuestionYesNo("Test", false, 1);
        assertEquals("Faux", falseQuestion.getCorrectAnswerText(),
            "Devrait retourner 'Faux' quand correctAnswer est false");
    }
}
