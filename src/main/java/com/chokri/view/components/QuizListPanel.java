package com.chokri.view.components;

import com.chokri.controller.StudentQuizController;
import com.chokri.model.quiz.Quiz;
import com.chokri.model.submission.Submission;
import com.chokri.model.user.User;
import com.chokri.repository.JsonDataStore;
import com.chokri.view.common.UITheme;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/**
 * Composant réutilisable pour afficher les listes de quiz étudiant
 * Séparation claire entre présentation et navigation
 */
public class QuizListPanel extends JPanel {

    public static class QuizLists {
        public final java.util.List<Quiz> quizTODO;
        public final java.util.List<Quiz> quizGRADING;
        public final java.util.List<Quiz> quizDONE;

        public QuizLists(java.util.List<Quiz> todo, java.util.List<Quiz> grading, java.util.List<Quiz> done) {
            this.quizTODO = todo;
            this.quizGRADING = grading;
            this.quizDONE = done;
        }
    }

    private final JsonDataStore dataStore;
    private final String userId;
    private Consumer<Quiz> onQuizSelected;

    public QuizListPanel(JsonDataStore dataStore, String userId) {
        this.dataStore = dataStore;
        this.userId = userId;

        initializeUI();
        loadQuizzes();
    }

    /**
     * Définit le callback appelé quand un quiz est sélectionné
     */
    public void setOnQuizSelected(Consumer<Quiz> callback) {
        this.onQuizSelected = callback;
    }

    private void initializeUI() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        UITheme.setupPanel(this);
    }

    public void loadQuizzes() {
        removeAll();

        if (userId == null) {
            JLabel noUserLabel = new JLabel("Veuillez vous connecter pour voir les quiz", SwingConstants.CENTER);
            UITheme.setupLabel(noUserLabel);
            noUserLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            add(noUserLabel);
            revalidate();
            repaint();
            return;
        }

        StudentQuizController.QuizLists lists = StudentQuizController.getQuizListsForStudent(userId, dataStore);

        // Section Quiz à faire / en cours
        addQuizSection("Quiz à faire / en cours", lists.quizTODO, true);

        // Section Quiz en attente de correction
        addQuizSection("Quiz en attente de correction", lists.quizGRADING, false);

        // Section Quiz terminés
        addCompletedQuizSection("Quiz terminés", lists.quizDONE);

        revalidate();
        repaint();
    }

    private void addQuizSection(String title, java.util.List<Quiz> quizzes, boolean clickable) {
        if (quizzes.isEmpty()) return;

        add(Box.createVerticalStrut(20));

        JLabel sectionLabel = new JLabel(title);
        UITheme.setupHeader(sectionLabel);
        sectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(sectionLabel);

        add(Box.createVerticalStrut(15));

        for (Quiz quiz : quizzes) {
            JPanel quizCard = createQuizCard(quiz, clickable ? "available" : "grading");
            add(quizCard);
            add(Box.createVerticalStrut(10));
        }
    }

    private void addCompletedQuizSection(String title, java.util.List<Quiz> quizzes) {
        if (quizzes.isEmpty()) return;

        add(Box.createVerticalStrut(20));

        JLabel sectionLabel = new JLabel(title);
        UITheme.setupHeader(sectionLabel);
        sectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(sectionLabel);

        add(Box.createVerticalStrut(15));

        for (Quiz quiz : quizzes) {
            JPanel quizCard = createQuizCard(quiz, "completed");
            add(quizCard);
            add(Box.createVerticalStrut(10));
        }
    }

    /**
     * Force le rechargement des données
     */
    public void refresh() {
        loadQuizzes();
    }

    /**
     * Retourne le nombre total de quiz dans toutes les catégories
     */
    public int getTotalQuizCount() {
        if (userId == null) return 0;

        StudentQuizController.QuizLists lists = StudentQuizController.getQuizListsForStudent(userId, dataStore);
        return lists.quizTODO.size() + lists.quizGRADING.size() + lists.quizDONE.size();
    }

    /**
     * Récupère le nom de l'enseignant à partir de son ID
     */
    private String getTeacherName(String teacherId) {
        if (teacherId == null || teacherId.isEmpty()) {
            return "Enseignant inconnu";
        }

        return dataStore.getUserById(teacherId)
                .map(User::getFullName)
                .orElse("Enseignant inconnu");
    }

    /**
     * Formate le titre du quiz avec le nom de l'enseignant
     */
    private String formatQuizTitle(Quiz quiz) {
        String teacherName = getTeacherName(quiz.getTeacherId());
        return quiz.getTitle() + " - " + teacherName;
    }

    /**
     * Crée une carte visuelle pour représenter un quiz
     */
    private JPanel createQuizCard(Quiz quiz, String status) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(getStatusColor(status), 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        card.setBackground(Color.WHITE);

        // Titre du quiz
        JLabel titleLabel = new JLabel(quiz.getTitle());
        titleLabel.setFont(UITheme.LABEL_FONT.deriveFont(Font.BOLD, 14f));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(titleLabel);

        card.add(Box.createVerticalStrut(8));

        // Enseignant
        JLabel teacherLabel = new JLabel("Enseignant: " + getTeacherName(quiz.getTeacherId()));
        teacherLabel.setFont(UITheme.LABEL_FONT.deriveFont(12f));
        teacherLabel.setForeground(new Color(100, 100, 100));
        teacherLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(teacherLabel);

        card.add(Box.createVerticalStrut(8));

        // Informations du quiz
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        infoPanel.setOpaque(false);
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Durée
        if (quiz.getTimeLimit() > 0) {
            JLabel timeLabel = new JLabel(quiz.getTimeLimit() + " min");
            timeLabel.setFont(UITheme.LABEL_FONT.deriveFont(11f));
            timeLabel.setForeground(new Color(120, 120, 120));
            infoPanel.add(timeLabel);
            infoPanel.add(Box.createHorizontalStrut(15));
        }

        // Nombre de questions
        JLabel questionsLabel = new JLabel(quiz.getQuestionCount() + " questions");
        questionsLabel.setFont(UITheme.LABEL_FONT.deriveFont(11f));
        questionsLabel.setForeground(new Color(120, 120, 120));
        infoPanel.add(questionsLabel);

        // Score pour les quiz terminés
        if ("completed".equals(status)) {
            Submission submission = dataStore.getSubmissionsForStudent(userId).stream()
                    .filter(s -> s.getQuizId().equals(quiz.getId()))
                    .findFirst().orElse(null);

            if (submission != null) {
                infoPanel.add(Box.createHorizontalStrut(15));
                JLabel scoreLabel = new JLabel("Score: " + String.format("%.1f%%", submission.getScore()));
                scoreLabel.setFont(UITheme.LABEL_FONT.deriveFont(Font.BOLD, 11f));
                scoreLabel.setForeground(getScoreColor(submission.getScore()));
                infoPanel.add(scoreLabel);
            }
        }

        card.add(infoPanel);

        // Statut et interactivité
        if ("available".equals(status)) {
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            card.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    if (onQuizSelected != null) {
                        onQuizSelected.accept(quiz);
                    }
                }
                @Override
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    card.setBackground(new Color(248, 249, 250));
                }
                @Override
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    card.setBackground(Color.WHITE);
                }
            });
        } else if ("grading".equals(status)) {
            JLabel statusLabel = new JLabel("En attente de correction");
            statusLabel.setFont(UITheme.LABEL_FONT.deriveFont(Font.ITALIC, 11f));
            statusLabel.setForeground(new Color(255, 140, 0));
            statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(Box.createVerticalStrut(8));
            card.add(statusLabel);
        } else if ("completed".equals(status)) {
            card.setBackground(new Color(250, 250, 250));
        }

        // Définir la taille maximale après avoir ajouté tous les composants
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height + 10));

        return card;
    }

    /**
     * Retourne la couleur associée au statut du quiz
     */
    private Color getStatusColor(String status) {
        return switch (status) {
            case "available" -> UITheme.PRIMARY_COLOR;
            case "grading" -> new Color(255, 140, 0);
            case "completed" -> new Color(150, 150, 150);
            default -> Color.GRAY;
        };
    }

    /**
     * Retourne la couleur associée au score
     */
    private Color getScoreColor(double score) {
        if (score >= 80) return new Color(34, 139, 34);      // Vert
        if (score >= 60) return new Color(255, 140, 0);      // Orange
        return new Color(220, 20, 60);                       // Rouge
    }
}