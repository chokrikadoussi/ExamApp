package com.chokri.view.teacher;

import com.chokri.controller.QuizController;
import com.chokri.model.quiz.Quiz;
import com.chokri.view.common.BaseViewPanel;
import com.chokri.view.components.ButtonPanelBuilder;

import javax.swing.*;

/**
 * Vue de création de quiz harmonisée avec BaseViewPanel
 */
public class CreateQuizView extends BaseViewPanel {
    private final TeacherView teacherView;
    private final QuizController quizController;
    private final String userId;

    private QuizInfoHelper quizInfoHelper;

    public CreateQuizView(TeacherView teacherView, QuizController quizController, String userId) {
        super();
        this.teacherView = teacherView;
        this.quizController = quizController;
        this.userId = userId;
        initUI();
    }

    @Override
    protected void initUI() {
        // 1. Header standardisé
        buildHeader("Création d'un nouveau Quiz", () -> teacherView.showTeacherView());

        // 2. Formulaire avec helpers BaseViewPanel
        buildForm();

        // 3. Boutons d'actions avec ButtonPanelBuilder
        buildFooterActions(new ButtonPanelBuilder()
            .alignment(ButtonPanelBuilder.Alignment.CENTER)
            .spacing(20, 20)
            .addButton("Continuer vers les questions",
                       e -> createQuiz(userId),
                       ButtonPanelBuilder.ButtonStyle.SUCCESS)
        );
    }

    private void buildForm() {
        // Utilisation du helper spécialisé pour quiz
        int row = 0;
        quizInfoHelper = addQuizInfoSection(content, row, null, 30);
        row += 3;

        // Instructions avec helper section
        addSectionTitle(content, row++, "Instructions");

        JTextArea instructions = new JTextArea(
            "1. Donnez un titre descriptif à votre quiz\n" +
            "2. Définissez la durée limite en minutes\n" +
            "3. Cliquez sur 'Continuer' pour ajouter des questions"
        );
        instructions.setEditable(false);
        instructions.setOpaque(false);
        instructions.setFont(instructions.getFont().deriveFont(12f));

        addLabeledField(content, row++, "", instructions);
    }

    private void createQuiz(String teacherId) {
        // Validation avec le helper
        if (!quizInfoHelper.validate(this)) {
            return;
        }

        String title = quizInfoHelper.getTitle();
        int timeLimit = quizInfoHelper.getTimeLimit();

        try {
            Quiz quiz = quizController.createAndSaveQuiz(title, timeLimit, teacherId);
            if (quiz != null) {
                showInfo("Quiz '" + title + "' créé avec succès !");
                teacherView.showQuizDetailsView(quiz.getId());
            } else {
                showError("Erreur lors de la création du quiz.");
            }
        } catch (Exception e) {
            showError("Erreur lors de la création du quiz : " + e.getMessage());
        }
    }
}