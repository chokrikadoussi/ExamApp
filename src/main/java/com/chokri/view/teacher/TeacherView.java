package com.chokri.view.teacher;

import com.chokri.controller.QuizController;
import com.chokri.controller.QuestionController;
import com.chokri.controller.SubmissionController;
import com.chokri.model.quiz.Quiz;
import com.chokri.repository.JsonDataStore;
import com.chokri.view.common.BaseViewPanel;
import com.chokri.view.HomeView;

import javax.swing.*;
import java.awt.*;
public class TeacherView extends BaseViewPanel {
    private final HomeView homeView;
    private final QuizController quizController;
    private final QuestionController questionController;
    private final SubmissionController submissionController;
    private final JsonDataStore dataStore;
    private final String userId;
    private CreateQuizView createQuizView;
    private CreateQuestionView createQuestionView;
    private ManageQuizView manageQuizView;
    private QuizDetailsView quizDetailsView;
    private GradeSubmissionsView gradeSubmissionsView;

    private static final String CREATE_QUIZ_VIEW = "CREATE_QUIZ";
    private static final String CREATE_QUESTION_VIEW = "CREATE_QUESTION";
    private static final String MANAGE_QUIZ_VIEW = "MANAGE_QUIZ";
    private static final String QUIZ_DETAILS_VIEW = "QUIZ_DETAILS";
    private static final String GRADE_SUBMISSIONS_VIEW = "GRADE_SUBMISSIONS";
    private static final String QUIZ_STATISTICS_VIEW = "QUIZ_STATISTICS_VIEW";

    public TeacherView(HomeView homeView, JsonDataStore dataStore, String userId) {
        super();
        this.homeView = homeView;
        this.dataStore = dataStore;
        this.quizController = new QuizController(this, dataStore, userId);
        this.questionController = new QuestionController(quizController, dataStore);
        this.submissionController = new SubmissionController(dataStore);
        this.userId = userId;

        initUI();
    }

    @Override
    protected void initUI() {
        // 1. Header
        buildHeader("Espace Enseignant"); // Pas de bouton retour, navigation via menu latéral

        // 2. Navigation verticale + CardLayout
        enableVerticalNavigation("Navigation");
        enableCardLayout();

        // 3. Initialiser les vues
        initializeViews();

        // 4. Configuration navigation
        setupNavigation();

        // 5. Vue par défaut
        showDashboard();
    }

    private void initializeViews() {
        createQuizView = new CreateQuizView(this, quizController, userId);
        createQuestionView = new CreateQuestionView(this, questionController);
        manageQuizView = new ManageQuizView(this, quizController, userId);
        quizDetailsView = new QuizDetailsView(this, quizController, questionController);
        gradeSubmissionsView = new GradeSubmissionsView(this, submissionController, userId);

        // Dashboard principal
        JPanel dashboard = createDashboard();

        // Ajout des vues au CardLayout
        addCardView("MAIN", dashboard);
        addCardView(CREATE_QUIZ_VIEW, createQuizView);
        addCardView(CREATE_QUESTION_VIEW, createQuestionView);
        addCardView(MANAGE_QUIZ_VIEW, manageQuizView);
        addCardView(QUIZ_DETAILS_VIEW, quizDetailsView);
        addCardView(GRADE_SUBMISSIONS_VIEW, gradeSubmissionsView);
    }

    private void setupNavigation() {
        addNavigationItem("Dashboard", this::showDashboard);
        addNavigationItem("Créer Quiz", this::showCreateQuizView);
        addNavigationItem("Gérer Quiz", this::showManageQuizView);
        addNavigationItem("Corrections", this::showGradeSubmissionsView);

        // Espacement avant déconnexion
        if (navigationZone != null) {
            navigationZone.add(Box.createVerticalStrut(30));
        }

        // Bouton déconnexion en bas
        addNavigationItem("Déconnexion", () -> homeView.returnToHome());
    }

    private JPanel createDashboard() {
        JPanel dashboard = new JPanel();
        dashboard.setLayout(new BoxLayout(dashboard, BoxLayout.Y_AXIS));

        // Stats rapides avec vraies valeurs
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        updateDashboardStats(statsPanel);

        dashboard.add(Box.createVerticalStrut(20));
        dashboard.add(statsPanel);
        dashboard.add(Box.createVerticalGlue());

        return dashboard;
    }

    // Navigation
    public void showDashboard() {
        showCardView("MAIN");
        setActiveNavigationItem("Dashboard");
        // Actualiser les statistiques à chaque affichage du dashboard
        refreshDashboardStats();
    }

    /**
     * Met à jour les statistiques du dashboard avec les vraies valeurs
     */
    private void updateDashboardStats(JPanel statsPanel) {
        // Calculer les vraies statistiques
        int totalQuizzes = getTotalQuizzesForTeacher();
        int activeQuizzes = getActiveQuizzesForTeacher();
        int totalStudents = getTotalStudentsCount();
        int totalSubmissions = getTotalSubmissionsForTeacher();

        // Ajouter les statistiques avec les vraies valeurs
        addStatistic(statsPanel, "Quiz créés", String.valueOf(totalQuizzes));
        addStatistic(statsPanel, "Quiz actifs", String.valueOf(activeQuizzes));
        addStatistic(statsPanel, "Étudiants", String.valueOf(totalStudents));
        addStatistic(statsPanel, "Soumissions", String.valueOf(totalSubmissions));
    }

    /**
     * Actualise les statistiques du dashboard
     */
    private void refreshDashboardStats() {
        // Trouver le panel des statistiques dans le dashboard
        JPanel mainPanel = (JPanel) content.getComponent(0); // Le premier composant est le dashboard
        if (mainPanel != null) {
            Component[] components = mainPanel.getComponents();
            for (Component comp : components) {
                if (comp instanceof JPanel panel && panel.getLayout() instanceof GridLayout) {
                    panel.removeAll();
                    updateDashboardStats(panel);
                    panel.revalidate();
                    panel.repaint();
                    break;
                }
            }
        }
    }

    public void showCreateQuizView() {
        showCardView(CREATE_QUIZ_VIEW);
        setActiveNavigationItem("Créer Quiz");
    }

    public void showCreateQuestionView() {
        showCardView(CREATE_QUESTION_VIEW);
    }

    public void showTeacherView() {
        showDashboard();
    }

    public void showManageQuizView() {
        showCardView(MANAGE_QUIZ_VIEW);
        setActiveNavigationItem("Gérer Quiz");
    }

    /**
     * Méthode publique pour actualiser le dashboard depuis d'autres vues
     */
    public void refreshDashboard() {
        refreshDashboardStats();
    }

    public void showQuizDetailsView(String quizId) {
        quizDetailsView.loadQuiz(quizId);
        showCardView(QUIZ_DETAILS_VIEW);
    }

    public void showGradeSubmissionsView() {
        showCardView(GRADE_SUBMISSIONS_VIEW);
        setActiveNavigationItem("Corrections");
    }

    /**
     * Calcule le nombre total de quiz créés par cet enseignant
     */
    private int getTotalQuizzesForTeacher() {
        return dataStore.getAllQuizzes().stream()
                .mapToInt(quiz -> quiz.getTeacherId().equals(userId) ? 1 : 0)
                .sum();
    }

    /**
     * Calcule le nombre de quiz actifs (publiés) de cet enseignant
     */
    private int getActiveQuizzesForTeacher() {
        return dataStore.getAllQuizzes().stream()
                .mapToInt(quiz -> quiz.getTeacherId().equals(userId) && quiz.isPublished() ? 1 : 0)
                .sum();
    }

    /**
     * Calcule le nombre total d'étudiants uniques ayant soumis des quiz de cet enseignant
     */
    private int getTotalStudentsCount() {
        return (int) dataStore.getAllSubmissions().stream()
                .filter(submission -> {
                    // Vérifier si la soumission appartient à un quiz de cet enseignant
                    return dataStore.getAllQuizzes().stream()
                            .anyMatch(quiz -> quiz.getId().equals(submission.getQuizId())
                                    && quiz.getTeacherId().equals(userId));
                })
                .map(submission -> submission.getStudentId())
                .distinct()
                .count();
    }

    /**
     * Calcule le nombre total de soumissions pour les quiz de cet enseignant
     */
    private int getTotalSubmissionsForTeacher() {
        return (int) dataStore.getAllSubmissions().stream()
                .filter(submission -> {
                    // Vérifier si la soumission appartient à un quiz de cet enseignant
                    return dataStore.getAllQuizzes().stream()
                            .anyMatch(quiz -> quiz.getId().equals(submission.getQuizId())
                                    && quiz.getTeacherId().equals(userId));
                })
                .count();
    }

    private void addStatistic(JPanel panel, String label, String value) {
        JPanel statPanel = new JPanel();
        statPanel.setLayout(new BoxLayout(statPanel, BoxLayout.Y_AXIS));
        statPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(valueLabel.getFont().deriveFont(24f));
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel(label);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        statPanel.add(valueLabel);
        statPanel.add(Box.createVerticalStrut(5));
        statPanel.add(titleLabel);

        panel.add(statPanel);
    }

    /**
     * Récupère l'instance de QuizController utilisée par cette vue
     * @return L'instance de QuizController
     */
    public QuizController getQuizController() {
        return quizController;
    }

    public QuestionController getQuestionController() {
        return questionController;
    }

    public SubmissionController getSubmissionController() {
        return submissionController;
    }

    public JsonDataStore getDataStore() {
        return dataStore;
    }

}