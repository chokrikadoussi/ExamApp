package com.chokri.view;

import com.chokri.controller.LoginController;
import com.chokri.model.user.UserRole;
import com.chokri.view.common.UITheme;
import com.chokri.repository.JsonDataStore;
import com.chokri.view.student.StudentView;
import com.chokri.view.teacher.TeacherView;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Vue principale de l'application, offrant des options de navigation
 * vers les espaces Étudiant et Enseignant.
 *
 * @version 1.0
 * @since 2025-09-14
 * @author Chokri Kadoussi
 */
public class HomeView extends JFrame {
    private final CardLayout cardLayout;
    private final JPanel mainPanel;
    private final JsonDataStore dataStore;
    private final LoginController loginController;
    private JButton studentButton;
    private JButton teacherButton;

    public HomeView() {
        UITheme.setupFrame(this, "Application Quiz");
        this.dataStore = new JsonDataStore("data");
        this.loginController = new LoginController(dataStore);
        this.cardLayout = new CardLayout();
        this.mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(UITheme.SECONDARY_COLOR);
        mainPanel.add(createWelcomePanel(), "HOME");
        add(mainPanel);
    }

    private JPanel createWelcomePanel() {
        JPanel welcomePanel = new JPanel(new GridBagLayout());
        UITheme.setupPanel(welcomePanel);

        GridBagConstraints gbc = UITheme.createGridBagConstraints();

        // Création et configuration du label de bienvenue
        JLabel welcomeLabel = new JLabel("Bienvenue dans l'application Quiz", SwingConstants.CENTER);
        UITheme.setupTitle(welcomeLabel);

        // Panel pour les boutons
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonsPanel.setBackground(UITheme.SECONDARY_COLOR);

        // Création et configuration des boutons
        studentButton = new JButton("Espace Étudiant");
        teacherButton = new JButton("Espace Enseignant");

        UITheme.setupButton(studentButton);
        UITheme.setupButton(teacherButton);

        studentButton.setPreferredSize(new Dimension(200, 50));
        teacherButton.setPreferredSize(new Dimension(200, 50));

        studentButton.addActionListener(this::userLogin);
        teacherButton.addActionListener(this::userLogin);

        // Assemblage de l'interface
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 50, 0);
        welcomePanel.add(welcomeLabel, gbc);

        buttonsPanel.add(studentButton);
        buttonsPanel.add(teacherButton);

        gbc.gridy = 1;
        welcomePanel.add(buttonsPanel, gbc);

        return welcomePanel;
    }

    public void userLogin(ActionEvent actionEvent) {
        String userId = JOptionPane.showInputDialog(
                this,
                "Entrez votre identifiant :",
                "Authentification",
                JOptionPane.PLAIN_MESSAGE
        );
        if (userId == null || userId.trim().isEmpty()) {
            return;
        }
        UserRole role = (actionEvent.getSource() == studentButton) ? UserRole.STUDENT : UserRole.TEACHER;
        if (loginController.authenticate(userId, role) != null) {
            if (role == UserRole.STUDENT) {
                StudentView newStudentView = new StudentView(this, dataStore, userId);
                mainPanel.add(newStudentView, "STUDENT" + userId);
                cardLayout.show(mainPanel, "STUDENT" + userId);
            } else {
                TeacherView newTeacherView = new TeacherView(this, dataStore, userId);
                mainPanel.add(newTeacherView, "TEACHER" + userId);
                cardLayout.show(mainPanel, "TEACHER" + userId);
            }
            return;
        }
        int option = JOptionPane.showConfirmDialog(
                this,
                "Identifiant incorrect ou role invalide. \n\n Voulez-vous créer un nouveau compte avec cet identifiant en tant que " + role + " ?",
                "Créer un compte",
                JOptionPane.YES_NO_OPTION
        );
        if (option == JOptionPane.YES_OPTION) {
            String userName = JOptionPane.showInputDialog(
                    this,
                    "Entrez votre nom complet :",
                    "Enregistrement",
                    JOptionPane.PLAIN_MESSAGE
            );
            loginController.createUser(userId, userName, role);
            if (role == UserRole.STUDENT) {
                StudentView newStudentView = new StudentView(this, dataStore, userId);
                mainPanel.add(newStudentView, "STUDENT" + userId);
                cardLayout.show(mainPanel, "STUDENT" + userId);
            } else {
                TeacherView newTeacherView = new TeacherView(this, dataStore, userId);
                mainPanel.add(newTeacherView, "TEACHER" + userId);
                cardLayout.show(mainPanel, "TEACHER" + userId);
            }
        }
    }

    /**
     * Affiche une vue spécifique en utilisant son nom dans le CardLayout
     * @param viewName Le nom de la vue à afficher
     */
    public void showView(String viewName) {
        cardLayout.show(mainPanel, viewName);
    }

    /**
     * Retourne à la vue d'accueil principale
     */
    public void returnToHome() {
        cardLayout.show(mainPanel, "HOME");
    }

    /**
     * Affiche une vue personnalisée en l'ajoutant dynamiquement au CardLayout
     * @param customView La vue personnalisée à afficher
     */
    public void showCustomView(JPanel customView) {
        // Générer un ID unique pour la vue
        String viewId = "VIEW_" + System.currentTimeMillis();

        // Supprimer les anciennes vues personnalisées s'il y en a
        for (Component comp : mainPanel.getComponents()) {
            String name = mainPanel.getLayout().getClass().getName();
            if (name.startsWith("VIEW_") && !name.equals(viewId)) {
                mainPanel.remove(comp);
            }
        }

        // Ajouter la nouvelle vue et l'afficher
        mainPanel.add(customView, viewId);
        cardLayout.show(mainPanel, viewId);

        // Rafraîchir l'interface
        mainPanel.revalidate();
        mainPanel.repaint();
    }
}