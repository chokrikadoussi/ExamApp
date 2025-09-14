package com.chokri.view.student;

import com.chokri.repository.JsonDataStore;
import com.chokri.view.HomeView;
import com.chokri.view.common.BaseViewPanel;
import com.chokri.view.components.QuizListPanel;

import javax.swing.*;

/**
 * Vue étudiant harmonisée utilisant BaseViewPanel
 * Navigation verticale + CardLayout pour les sous-vues
 */
public class StudentView extends BaseViewPanel {
    private final HomeView homeView;
    private final JsonDataStore dataStore;
    private final String userId;

    // Vues managées par CardLayout
    private QuizListPanel quizListPanel;
    private StudentSubmissionsView submissionsView;

    private static final String QUIZ_LIST_VIEW = "QUIZ_LIST";
    private static final String SUBMISSIONS_VIEW = "SUBMISSIONS";

    public StudentView(HomeView homeView, JsonDataStore dataStore, String userId) {
        super();
        this.homeView = homeView;
        this.dataStore = dataStore;
        this.userId = userId;
        initUI();
    }

    @Override
    protected void initUI() {
        // 1. Header principal
        buildHeader("Espace Étudiant"); // Pas de bouton retour, navigation via menu latéral

        // 2. Activer navigation verticale + CardLayout
        enableVerticalNavigation("Navigation");
        enableCardLayout();

        // 3. Créer les vues
        initializeViews();

        // 4. Configurer la navigation
        setupNavigation();

        // 5. Vue par défaut
        showQuizListView();
    }

    private void initializeViews() {
        // Vue des quiz avec le composant QuizListPanel
        quizListPanel = new QuizListPanel(dataStore, userId);
        quizListPanel.setOnQuizSelected(quiz -> {
            homeView.showCustomView(new StudentQuizView(homeView, quiz, dataStore, userId));
        });
        // IMPORTANT: Recharger les quiz après avoir défini le callback
        quizListPanel.loadQuizzes();

        JScrollPane quizScrollPane = scroll(quizListPanel);
        quizScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        addCardView(QUIZ_LIST_VIEW, quizScrollPane);

        // Vue des soumissions
        submissionsView = new StudentSubmissionsView(homeView, dataStore, userId);
        addCardView(SUBMISSIONS_VIEW, submissionsView);
    }

    private void setupNavigation() {
        // Quiz disponibles
        addNavigationItem("Quiz disponibles", () -> {
            showQuizListView();
        });

        // Mes soumissions
        addNavigationItem("Mes soumissions", () -> {
            showSubmissionsView();
        });

        // Espacement avant déconnexion
        if (navigationZone != null) {
            navigationZone.add(Box.createVerticalStrut(30));
        }

        // Bouton déconnexion en bas
        addNavigationItem("Déconnexion", () -> homeView.returnToHome());
    }

    /**
     * Affiche la vue des quiz et met à jour la navigation
     */
    public void refreshQuizList() {
        if (quizListPanel != null) {
            quizListPanel.refresh();
        }
        showQuizListView();
    }

    /**
     * Affiche la vue des quiz
     */
    private void showQuizListView() {
        showCardView(QUIZ_LIST_VIEW);
        setActiveNavigationItem("Quiz disponibles");
    }

    /**
     * Affiche la vue des soumissions
     */
    public void showSubmissionsView() {
        if (submissionsView != null) {
            submissionsView.loadSubmissions();
        }
        showCardView(SUBMISSIONS_VIEW);
        setActiveNavigationItem("Mes soumissions");
    }
}