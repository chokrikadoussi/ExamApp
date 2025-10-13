package com.chokri.view.teacher;

import com.chokri.controller.SubmissionController;
import com.chokri.model.question.Question;
import com.chokri.model.quiz.Quiz;
import com.chokri.model.submission.Submission;
import com.chokri.model.question.QuestionQCM;
import com.chokri.view.common.UITheme;
import com.chokri.view.components.TableHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Optional;

/**
 * Vue permettant à l'enseignant de consulter et corriger manuellement
 * les soumissions des étudiants aux quiz
 */
public class GradeSubmissionsView extends JPanel {
    private final TeacherView teacherView;
    private final SubmissionController controller;
    private final String teacherId;

    private JTable submissionsTable;
    private DefaultTableModel tableModel;
    private JPanel detailPanel;
    private Submission selectedSubmission;

    public GradeSubmissionsView(TeacherView teacherView, SubmissionController controller, String teacherId) {
        this.teacherView = teacherView;
        this.controller = controller;
        this.teacherId = teacherId;

        initializeUI();
        loadSubmissions();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        UITheme.setupPanel(this);

        // En-tête
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.SECONDARY_COLOR);

        JLabel titleLabel = new JLabel("Corriger les soumissions", SwingConstants.CENTER);
        UITheme.setupTitle(titleLabel);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        // Panel pour les boutons d'en-tête
        JPanel headerButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerButtonsPanel.setOpaque(false);

        JButton backButton = new JButton("Retour");
        UITheme.setupButton(backButton);
        backButton.addActionListener(e -> teacherView.showTeacherView());
        headerButtonsPanel.add(backButton);

        JButton refreshButton = new JButton("Actualiser");
        UITheme.setupButton(refreshButton);
        refreshButton.addActionListener(e -> {
            loadSubmissions();
            JOptionPane.showMessageDialog(this,
                    "Liste des soumissions actualisée",
                    "Actualisation",
                    JOptionPane.INFORMATION_MESSAGE);
        });
        headerButtonsPanel.add(refreshButton);

        headerPanel.add(headerButtonsPanel, BorderLayout.WEST);

        // Tableau des soumissions avec TableHelper.QuizTables
        submissionsTable = TableHelper.QuizTables.createSubmissionTable();
        tableModel = (DefaultTableModel) submissionsTable.getModel();

        submissionsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && submissionsTable.getSelectedRow() >= 0) {
                showSubmissionDetails(submissionsTable.getSelectedRow());
            }
        });

        JScrollPane tableScrollPane = new JScrollPane(submissionsTable);

        // Panel de détails (vide par défaut)
        detailPanel = new JPanel();
        detailPanel.setLayout(new BorderLayout());
        UITheme.setupPanel(detailPanel);

        JLabel emptyLabel = new JLabel("Sélectionnez une soumission pour voir les détails", SwingConstants.CENTER);
        emptyLabel.setFont(UITheme.HEADER_FONT);
        detailPanel.add(emptyLabel, BorderLayout.CENTER);

        // Panel divisé entre la liste et les détails
        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                tableScrollPane,
                new JScrollPane(detailPanel)
        );
        splitPane.setDividerLocation(200);
        splitPane.setResizeWeight(0.3);

        // Assemblage
        add(headerPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }

    private void loadSubmissions() {
        List<Submission> submissions = controller.getAllSubmissionsForTeacher(teacherId);

        // Utilisation de TableHelper pour mise à jour cohérente
        TableHelper.updateTableData(submissionsTable, submissions, submission -> {
            Optional<Quiz> quizOpt = controller.getQuizForSubmission(submission);
            if (quizOpt.isEmpty()) return null;

            Quiz quiz = quizOpt.get();
            return new Object[]{
                submission.getId(), // ID (caché)
                submission.getStudentId() != null ? submission.getStudentId() : "Anonyme", // Étudiant
                quiz.getTitle(), // Quiz
                String.format("%.1f%%", submission.getScore()), // Score
                submission.getSubmissionTime().toString().replace("T", " ").substring(0, 16), // Date
                submission.isFullyGraded() ? "Corrigé" : "En attente" // Statut
            };
        });
    }

    private void showSubmissionDetails(int rowIndex) {
        String submissionId = (String) tableModel.getValueAt(rowIndex, 0);
        selectedSubmission = controller.getAllSubmissions().stream()
                .filter(s -> s.getId().equals(submissionId))
                .findFirst().orElse(null);

        if (selectedSubmission == null) return;

        Optional<Quiz> quizOpt = controller.getQuizForSubmission(selectedSubmission);
        if (quizOpt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Quiz non trouvé.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Quiz selectedQuiz = quizOpt.get();

        detailPanel.removeAll();
        detailPanel.setLayout(new BorderLayout(10, 10));

        // En-tête des détails
        JPanel detailHeaderPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        detailHeaderPanel.setOpaque(false);

        JLabel quizTitleLabel = new JLabel("Quiz: " + selectedQuiz.getTitle());
        quizTitleLabel.setFont(UITheme.HEADER_FONT);

        JLabel scoreLabel = new JLabel("Score: " + String.format("%.1f%%", selectedSubmission.getScore()));
        scoreLabel.setFont(UITheme.HEADER_FONT);
        scoreLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        detailHeaderPanel.add(quizTitleLabel);
        detailHeaderPanel.add(scoreLabel);

        // Panel pour les questions et réponses
        JPanel questionsPanel = new JPanel();
        questionsPanel.setLayout(new BoxLayout(questionsPanel, BoxLayout.Y_AXIS));
        questionsPanel.setOpaque(false);

        List<Question> questions = controller.getQuestionsForQuiz(selectedQuiz);
        for (Question question : questions) {
            questionsPanel.add(createQuestionPanel(question));
            questionsPanel.add(Box.createVerticalStrut(15));
        }

        // Bouton pour recalculer le score après correction manuelle
        JButton recalculateButton = new JButton("Sauvegarder et Recalculer");
        UITheme.setupButton(recalculateButton);
        recalculateButton.addActionListener(e -> recalculateScore());

        // Assemblage des détails
        detailPanel.add(detailHeaderPanel, BorderLayout.NORTH);
        detailPanel.add(new JScrollPane(questionsPanel), BorderLayout.CENTER);
        detailPanel.add(recalculateButton, BorderLayout.SOUTH);

        detailPanel.revalidate();
        detailPanel.repaint();
    }

    private JPanel createQuestionPanel(Question question) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.PRIMARY_COLOR),
                new EmptyBorder(10, 10, 10, 10)
        ));
        panel.setOpaque(true);
        panel.setBackground(UITheme.BACKGROUND_COLOR);

        JLabel titleLabel = new JLabel(question.getTitle());
        titleLabel.setFont(UITheme.HEADER_FONT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel pointsLabel = new JLabel("Points: " + question.getPoints());
        pointsLabel.setFont(UITheme.LABEL_FONT);
        pointsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String rawAnswer = selectedSubmission.getAnswerForQuestion(question);
        String questionId = question.getId();

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(pointsLabel);
        panel.add(Box.createVerticalStrut(5));

        // QCM display adaptation
        if (question instanceof QuestionQCM qcm) {
            JLabel answerLabel = new JLabel("Réponse de l'étudiant:");
            answerLabel.setFont(UITheme.LABEL_FONT);
            answerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(answerLabel);
            panel.add(Box.createVerticalStrut(3));

            java.util.Set<Integer> studentIndices = new java.util.HashSet<>();
            if (rawAnswer != null && !rawAnswer.isEmpty()) {
                for (String idxStr : rawAnswer.split(",")) {
                    try {
                        studentIndices.add(Integer.parseInt(idxStr.trim()));
                    } catch (NumberFormatException ignored) {}
                }
            }
            java.util.List<Integer> correctIndices = qcm.getCorrectOptionIndices();
            java.util.List<String> options = qcm.getOptions();
            JPanel optionsPanel = new JPanel();
            optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
            optionsPanel.setOpaque(false);
            for (int i = 0; i < options.size(); i++) {
                JCheckBox checkBox = new JCheckBox(options.get(i));
                checkBox.setEnabled(false);
                checkBox.setFont(UITheme.LABEL_FONT);
                checkBox.setSelected(studentIndices.contains(i));
                if (correctIndices.contains(i)) {
                    checkBox.setForeground(new Color(0, 128, 0)); // vert pour bonne réponse
                    checkBox.setToolTipText("Bonne réponse");
                } else {
                    checkBox.setForeground(Color.BLACK);
                }
                optionsPanel.add(checkBox);
            }
            panel.add(optionsPanel);
            // Optionally, show a summary below
            JLabel summaryLabel = new JLabel("Réponses correctes: "
                    + correctIndices.stream().map(options::get).reduce((a, b)->a+", "+b).orElse("aucune")
            );
            summaryLabel.setFont(UITheme.LABEL_FONT.deriveFont(Font.ITALIC));
            summaryLabel.setForeground(new Color(0,128,0));
            summaryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(Box.createVerticalStrut(5));
            panel.add(summaryLabel);
        } else {
            // Utiliser un JTextArea pour les réponses potentiellement longues
            JTextArea answerTextArea = new JTextArea(3, 30);
            answerTextArea.setText(controller.getFormattedAnswer(question, rawAnswer));
            answerTextArea.setEditable(false);
            answerTextArea.setLineWrap(true);
            answerTextArea.setWrapStyleWord(true);
            answerTextArea.setFont(UITheme.LABEL_FONT);
            answerTextArea.setBackground(new Color(245, 245, 245));

            JScrollPane answerScrollPane = new JScrollPane(answerTextArea);
            answerScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel answerLabel = new JLabel("Réponse de l'étudiant:");
            answerLabel.setFont(UITheme.LABEL_FONT);
            answerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(answerLabel);
            panel.add(Box.createVerticalStrut(3));
            panel.add(answerScrollPane);
        }

        // Vérifier si c'est une question ouverte (instance directe de Question)
        boolean isOpenQuestion = question.getClass() == Question.class;

        // Si c'est une question ouverte ou si la question nécessite déjà une correction manuelle
        questionId = question.getId();
        boolean requiresManualGrading = selectedSubmission.isManualGradingRequired(questionId) || isOpenQuestion;

        // Si c'est une question ouverte, marquer comme nécessitant une notation manuelle
        if (isOpenQuestion && !selectedSubmission.isManualGradingRequired(questionId)) {
            selectedSubmission.setManualGradingForQuestion(questionId, true);
        }

        if (requiresManualGrading) {
            panel.setBackground(new Color(255, 245, 230)); // Fond légèrement orangé pour les questions à correction manuelle

            JLabel manualLabel = new JLabel(isOpenQuestion ?
                    "Question ouverte - Notation manuelle requise" :
                    "Cette question nécessite une correction manuelle");
            manualLabel.setFont(UITheme.LABEL_FONT.deriveFont(Font.ITALIC));
            manualLabel.setForeground(UITheme.ACCENT_COLOR);
            manualLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            // Champ pour le score manuel
            JPanel scorePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            scorePanel.setOpaque(false);

            JLabel scoreInputLabel = new JLabel("Score attribué:");
            scoreInputLabel.setFont(UITheme.LABEL_FONT);

            SpinnerModel spinnerModel = new SpinnerNumberModel(
                    selectedSubmission.getManualScoreForQuestion(question.getId()) != null ?
                            selectedSubmission.getManualScoreForQuestion(question.getId()) : 0,
                    0, question.getPoints(), 1);
            JSpinner scoreSpinner = new JSpinner(spinnerModel);

            scoreSpinner.addChangeListener(e -> {
                int score = (Integer) scoreSpinner.getValue();
                controller.setManualScore(selectedSubmission, question.getId(), score);
            });

            scorePanel.add(scoreInputLabel);
            scorePanel.add(scoreSpinner);

            // Champ pour les commentaires
            JPanel feedbackPanel = new JPanel(new BorderLayout());
            feedbackPanel.setOpaque(false);

            JLabel feedbackLabel = new JLabel("Commentaire de l'enseignant:");
            feedbackLabel.setFont(UITheme.LABEL_FONT);
            feedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JTextArea feedbackArea = new JTextArea(4, 30);
            feedbackArea.setLineWrap(true);
            feedbackArea.setWrapStyleWord(true);
            feedbackArea.setFont(UITheme.LABEL_FONT);

            // Remplir avec le commentaire existant s'il y en a un
            String feedback = selectedSubmission.getTeacherFeedbackForQuestion(questionId);
            if (feedback != null) {
                feedbackArea.setText(feedback);
            }

            String finalQuestionId = questionId;
            feedbackArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    updateFeedback();
                }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    updateFeedback();
                }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                    updateFeedback();
                }

                private void updateFeedback() {
                    selectedSubmission.setTeacherFeedbackForQuestion(finalQuestionId, feedbackArea.getText());
                    // Sauvegarder la modification immédiatement
                    controller.updateSubmission(selectedSubmission);
                }
            });

            JScrollPane feedbackScrollPane = new JScrollPane(feedbackArea);

            feedbackPanel.add(feedbackLabel, BorderLayout.NORTH);
            feedbackPanel.add(feedbackScrollPane, BorderLayout.CENTER);

            // Ajouter les éléments de correction manuelle
            panel.add(Box.createVerticalStrut(10));
            panel.add(manualLabel);
            panel.add(Box.createVerticalStrut(5));
            panel.add(scorePanel);
            panel.add(Box.createVerticalStrut(5));
            panel.add(feedbackPanel);
        } else {
            // Pour les questions à correction automatique
            boolean isCorrect = false;
            if (rawAnswer != null) {
                isCorrect = question.checkAnswer(rawAnswer);
            }

            JLabel correctnessLabel = new JLabel(isCorrect ? "Réponse correcte" : "Réponse incorrecte");
            correctnessLabel.setFont(UITheme.LABEL_FONT);
            correctnessLabel.setForeground(isCorrect ? new Color(0, 150, 0) : UITheme.ACCENT_COLOR);
            correctnessLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            panel.add(Box.createVerticalStrut(5));
            panel.add(correctnessLabel);
        }

        return panel;
    }

    private void recalculateScore() {
        if (selectedSubmission == null) return;

        double newScore = controller.recalculateAndSaveScore(selectedSubmission);
        loadSubmissions();

        JOptionPane.showMessageDialog(this, "Score mis à jour : " + String.format("%.1f%%", newScore), "Succès", JOptionPane.INFORMATION_MESSAGE);

        int selectedRow = submissionsTable.getSelectedRow();
        if (selectedRow >= 0) {
            showSubmissionDetails(selectedRow);
        }
    }
}
