package com.chokri.view.teacher;

import com.chokri.controller.QuizController;
import com.chokri.model.quiz.Quiz;
import com.chokri.view.common.BaseViewPanel;
import com.chokri.view.components.ButtonPanelBuilder;
import com.chokri.view.components.MessageHelper;
import com.chokri.view.components.TableHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ManageQuizView extends BaseViewPanel {
    private final TeacherView teacherView;
    private final QuizController quizController;
    private final String teacherId;
    private JTable quizTable;
    private DefaultTableModel tableModel;

    public ManageQuizView(TeacherView teacherView, QuizController quizController, String teacherId) {
        super();
        this.teacherView = teacherView;
        this.quizController = quizController;
        this.teacherId = teacherId;
        initUI();
    }

    @Override
    protected void initUI() {
        // 1. Header standardisé
        buildHeader("Gestion des Quiz", () -> teacherView.showTeacherView());

        // 2. Table principale
        setupTable();

        // 3. Actions footer
        buildFooterActions(new ButtonPanelBuilder()
            .alignment(ButtonPanelBuilder.Alignment.CENTER)
            .addEditButton(e -> editSelectedQuiz())
            .addDeleteButton(e -> deleteSelectedQuiz())
            .addButton("Publier / Dépublier", e -> togglePublishStatus())
            .addRefreshButton(e -> loadQuizzes())
        );

        // 4. Chargement initial
        loadQuizzes();
    }


    private void setupTable() {
        // Utilisation TableHelper.QuizTables pour cohérence
        quizTable = TableHelper.QuizTables.createQuizTable();
        tableModel = (DefaultTableModel) quizTable.getModel();

        // Ajout au contenu principal via BaseViewPanel
        content.setLayout(new BorderLayout());
        content.add(scroll(quizTable), BorderLayout.CENTER);
    }


    public void loadQuizzes() {
        List<Quiz> quizzes = quizController.getAllQuizzesByTeacher(teacherId);

        // Utilisation TableHelper pour cohérence
        TableHelper.updateTableData(quizTable, quizzes, quiz -> new Object[]{
            quiz.getId(),
            quiz.getTitle(),
            quiz.getTimeLimit() + " min",
            quiz.getQuestionCount(),
            quiz.isPublished() ? "Oui" : "Non"
        });
    }

    private String getSelectedQuizId() {
        return selectedIdOrWarn(quizTable, "quiz");
    }

    private void editSelectedQuiz() {
        String quizId = getSelectedQuizId();
        if (quizId != null) {
            teacherView.showQuizDetailsView(quizId);
        }
    }

    private void deleteSelectedQuiz() {
        String quizId = getSelectedQuizId();
        if (quizId == null) return;

        String quizTitle = (String) tableModel.getValueAt(quizTable.getSelectedRow(), 1);

        if (MessageHelper.QuizMessages.confirmQuizDeletion(this, quizTitle)) {
            if (quizController.deleteQuiz(quizId)) {
                loadQuizzes();
                MessageHelper.CrudMessages.showDeleteSuccess(this, "Quiz");
            } else {
                MessageHelper.CrudMessages.showDeleteError(this, "Quiz", "Opération non autorisée ou erreur interne");
            }
        }
    }

    private void togglePublishStatus() {
        String quizId = getSelectedQuizId();
        if (quizId == null) return;

        boolean isCurrentlyPublished = tableModel.getValueAt(quizTable.getSelectedRow(), 4).equals("Oui");
        String quizTitle = (String) tableModel.getValueAt(quizTable.getSelectedRow(), 1);

        if (quizController.setQuizPublishStatus(quizId, !isCurrentlyPublished)) {
            loadQuizzes();
            if (!isCurrentlyPublished) {
                MessageHelper.QuizMessages.showQuizPublished(this, quizTitle);
            } else {
                MessageHelper.QuizMessages.showQuizUnpublished(this, quizTitle);
            }
        } else {
            MessageHelper.CrudMessages.showUpdateError(this, "Quiz", "Impossible de changer le statut de publication");
        }
    }
}

