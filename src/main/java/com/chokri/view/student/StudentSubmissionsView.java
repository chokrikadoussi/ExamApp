package com.chokri.view.student;

import com.chokri.controller.SubmissionController;
import com.chokri.model.quiz.Quiz;
import com.chokri.model.submission.Submission;
import com.chokri.model.submission.SubmissionInfo;
import com.chokri.model.user.User;
import com.chokri.repository.JsonDataStore;
import com.chokri.view.common.BaseViewPanel;
import com.chokri.view.HomeView;
import com.chokri.view.components.ButtonPanelBuilder;
import com.chokri.view.components.MessageHelper;
import com.chokri.view.components.TableHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class StudentSubmissionsView extends BaseViewPanel {
    private final HomeView homeView;
    private final SubmissionController submissionController;
    private JTable submissionsTable;
    private DefaultTableModel tableModel;
    private List<SubmissionInfo> submissionInfos;
    private final String userId;

    private static final String[] COLUMN_NAMES = {"Quiz", "Date", "Score", "Durée", "État"};
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public StudentSubmissionsView(HomeView homeView, JsonDataStore dataStore, String userId) {
        super();
        this.homeView = homeView;
        this.submissionController = new SubmissionController(dataStore);
        this.userId = userId;
        initUI();
    }

    @Override
    protected void initUI() {
        // 1. Header standardisé
        buildHeader("Mes soumissions"); // Navigation gérée par StudentView parent

        // 2. Table des soumissions
        setupSubmissionsTable();

        // 3. Actions footer
        buildFooterActions(new ButtonPanelBuilder()
            .alignment(ButtonPanelBuilder.Alignment.CENTER)
            .addRefreshButton(e -> loadSubmissions())
            .addButton("Voir les détails", e -> showSubmissionDetails())
        );

        // 4. Chargement initial
        loadSubmissions();
    }

    private void setupSubmissionsTable() {
        // Table configurée avec colonnes spécifiques
        submissionsTable = TableHelper.createTableWithColumns(
            new TableHelper.TableConfig().readOnly(true),
            new TableHelper.ColumnConfig("Quiz", 200, TableHelper.ColumnAlignment.LEFT),
            new TableHelper.ColumnConfig("Date", 120, TableHelper.ColumnAlignment.CENTER),
            new TableHelper.ColumnConfig("Score", 80, TableHelper.ColumnAlignment.RIGHT),
            new TableHelper.ColumnConfig("Durée", 80, TableHelper.ColumnAlignment.CENTER),
            new TableHelper.ColumnConfig("État", 100, TableHelper.ColumnAlignment.CENTER)
        );

        tableModel = (DefaultTableModel) submissionsTable.getModel();

        // Ajout au contenu via BaseViewPanel
        content.setLayout(new BorderLayout());
        content.add(scroll(submissionsTable), BorderLayout.CENTER);
    }

    public void loadSubmissions() {
        // Vider la table
        tableModel.setRowCount(0);

        // Charger uniquement les soumissions de l'étudiant actuel
        List<Submission> studentSubmissions = submissionController.getAllSubmissionsForStudent(userId);
        submissionInfos = studentSubmissions.stream()
                .map(submission -> {
                    Optional<Quiz> quizOpt = submissionController.getQuizForSubmission(submission);
                    String quizTitle = quizOpt.map(this::formatQuizTitle).orElse("Quiz inconnu");
                    return new SubmissionInfo(
                            submission.getId(),
                            quizTitle,
                            submission.getSubmissionTime(),
                            submission.getScore(),
                            submission.getTimeSpentMinutes(),
                            submission.getStatus().toString()
                    );
                })
                .toList();

        // Ajouter les soumissions à la table
        for (SubmissionInfo info : submissionInfos) {
            String quizTitle = info.quizTitle();
            String submissionDate = formatDateTime(info.submissionTime());
            String score = String.format("%.1f%%", info.score());
            String duration = info.timeSpentMinutes() + " min";
            String state = info.state();

            tableModel.addRow(new Object[]{quizTitle, submissionDate, score, duration, state});
        }
    }

    private void showSubmissionDetails() {
        int selectedRow = submissionsTable.getSelectedRow();
        if (selectedRow == -1 || submissionInfos == null || selectedRow >= submissionInfos.size()) {
            return;
        }

        SubmissionInfo info = submissionInfos.get(selectedRow);

        // Retrouver la soumission et le quiz via le contrôleur
        List<Submission> submissions = submissionController.getAllSubmissionsForStudent(userId);
        Submission submission = submissions.stream()
            .filter(s -> s.getId().equals(info.submissionId()))
            .findFirst()
            .orElse(null);
        if (submission == null) {
            MessageHelper.showError(this, "Impossible de trouver les détails de cette soumission.");
            return;
        }
        Optional<Quiz> quizOpt = submissionController.getQuizForSubmission(submission);
        if (quizOpt.isEmpty()) {
            MessageHelper.showError(this, "Quiz introuvable pour cette soumission.");
            return;
        }

        // Créer et afficher la vue de détails avec callback de retour vers les soumissions
        SubmissionDetailsView detailsView = new SubmissionDetailsView(homeView, submissionController, quizOpt.get(), submission, () -> {
            // Créer une nouvelle instance de StudentView et afficher directement les soumissions
            com.chokri.view.student.StudentView studentView = new com.chokri.view.student.StudentView(homeView, submissionController.getDataStore(), userId);
            studentView.showSubmissionsView();
            homeView.showCustomView(studentView);
        });
        homeView.showCustomView(detailsView);
    }

    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "N/A";
        }
        return dateTime.format(DATE_FORMATTER);
    }

    /**
     * Récupère le nom de l'enseignant à partir de son ID
     */
    private String getTeacherName(String teacherId) {
        if (teacherId == null || teacherId.isEmpty()) {
            return "Enseignant inconnu";
        }

        return submissionController.getDataStore().getUserById(teacherId)
                .map(User::getFullName)
                .orElse("Enseignant inconnu");
    }

    /**
     * Formate le titre du quiz avec le nom de l'enseignant
     */
    private String formatQuizTitle(Quiz quiz) {
        if (quiz == null) {
            return "Quiz inconnu";
        }
        String teacherName = getTeacherName(quiz.getTeacherId());
        return quiz.getTitle() + " - " + teacherName;
    }

}
