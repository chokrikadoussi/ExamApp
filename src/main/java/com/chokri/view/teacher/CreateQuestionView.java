package com.chokri.view.teacher;

import com.chokri.controller.QuestionController;
import com.chokri.model.quiz.Quiz;
import com.chokri.view.common.UITheme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CreateQuestionView extends JPanel {
    private final TeacherView teacherView;
    private final QuestionController questionController;

    // Champs communs
    private JTextField questionTitleField;
    private JTextField pointsField;

    // Champs pour questions textuelles et numériques
    private JTextField answerField;
    private JLabel answerLabel;
    private JTextField errorMarginField;
    private JLabel errorMarginLabel;

    // Boutons radio pour le type de question
    private JRadioButton textRadioButton;
    private JRadioButton numericRadioButton;
    private JRadioButton qcmRadioButton;
    private JRadioButton yesNoRadioButton;
    private JRadioButton openRadioButton;

    // Composants QCM
    private JPanel qcmPanel;
    private List<JTextField> qcmOptions;
    private List<JCheckBox> qcmCorrectChecks;
    private JPanel qcmOptionsPanel;

    // Composants Vrai/Faux
    private JPanel yesNoPanel;
    private JRadioButton trueRadioButton;
    private JRadioButton falseRadioButton;

    public CreateQuestionView(TeacherView teacherView, QuestionController questionController) {
        this.teacherView = teacherView;
        this.questionController = questionController;
        this.qcmOptions = new ArrayList<>();
        this.qcmCorrectChecks = new ArrayList<>();
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        UITheme.setupPanel(this);

        // Panel principal avec GridBagLayout
        JPanel mainPanel = new JPanel(new GridBagLayout());
        UITheme.setupPanel(mainPanel);
        GridBagConstraints gbc = UITheme.createGridBagConstraints();

        // En-tête
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Section type de question
        addQuestionTypeSection(mainPanel, gbc);

        // Section titre et points
        addTitleAndPointsSection(mainPanel, gbc);

        // Section réponse
        addAnswerSection(mainPanel, gbc);

        // Section QCM
        addQCMSection(mainPanel, gbc);

        // Section Vrai/Faux
        addYesNoSection(mainPanel, gbc);

        // Bouton de création
        addCreateButton(mainPanel, gbc);

        // Ajout du panel principal avec scroll
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        // Initialiser l'affichage
        updateFieldsVisibility();
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.SECONDARY_COLOR);

        JLabel titleLabel = new JLabel("Création d'une nouvelle question", SwingConstants.CENTER);
        UITheme.setupTitle(titleLabel);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        JButton backButton = new JButton("Retour");
        UITheme.setupButton(backButton);
        backButton.addActionListener(e -> teacherView.showTeacherView());
        headerPanel.add(backButton, BorderLayout.WEST);

        return headerPanel;
    }

    private void addQuestionTypeSection(JPanel mainPanel, GridBagConstraints gbc) {
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        UITheme.setupPanel(typePanel);

        ButtonGroup typeGroup = new ButtonGroup();
        textRadioButton = new JRadioButton("Texte");
        numericRadioButton = new JRadioButton("Numérique");
        qcmRadioButton = new JRadioButton("QCM");
        yesNoRadioButton = new JRadioButton("Vrai/Faux");
        openRadioButton = new JRadioButton("Question ouverte");

        typeGroup.add(textRadioButton);
        typeGroup.add(numericRadioButton);
        typeGroup.add(qcmRadioButton);
        typeGroup.add(yesNoRadioButton);
        typeGroup.add(openRadioButton);

        typePanel.add(textRadioButton);
        typePanel.add(numericRadioButton);
        typePanel.add(qcmRadioButton);
        typePanel.add(yesNoRadioButton);
        typePanel.add(openRadioButton);

        textRadioButton.addActionListener(e -> updateFieldsVisibility());
        numericRadioButton.addActionListener(e -> updateFieldsVisibility());
        qcmRadioButton.addActionListener(e -> updateFieldsVisibility());
        yesNoRadioButton.addActionListener(e -> updateFieldsVisibility());
        openRadioButton.addActionListener(e -> updateFieldsVisibility());

        mainPanel.add(new JLabel("Type de question :"), gbc);
        gbc.gridy++;
        mainPanel.add(typePanel, gbc);
        gbc.gridy++;
    }

    private void addTitleAndPointsSection(JPanel panel, GridBagConstraints gbc) {
        // Titre
        JLabel titleLabel = new JLabel("Titre :");
        UITheme.setupLabel(titleLabel);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(titleLabel, gbc);

        questionTitleField = new JTextField(20);
        UITheme.setupTextField(questionTitleField);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        panel.add(questionTitleField, gbc);

        // Points
        JLabel pointsLabel = new JLabel("Points :");
        UITheme.setupLabel(pointsLabel);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        panel.add(pointsLabel, gbc);

        pointsField = new JTextField(5);
        UITheme.setupTextField(pointsField);
        pointsField.setText("1");
        gbc.gridx = 1;
        panel.add(pointsField, gbc);
    }

    private void addAnswerSection(JPanel panel, GridBagConstraints gbc) {
        // Réponse
        answerLabel = new JLabel("Réponse :");
        UITheme.setupLabel(answerLabel);
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(answerLabel, gbc);

        answerField = new JTextField(20);
        UITheme.setupTextField(answerField);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        panel.add(answerField, gbc);

        // Marge d'erreur
        errorMarginLabel = new JLabel("Marge d'erreur :");
        UITheme.setupLabel(errorMarginLabel);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        panel.add(errorMarginLabel, gbc);

        errorMarginField = new JTextField(5);
        UITheme.setupTextField(errorMarginField);
        errorMarginField.setText("0.1");
        gbc.gridx = 1;
        panel.add(errorMarginField, gbc);
    }

    private void addQCMSection(JPanel panel, GridBagConstraints gbc) {
        qcmPanel = new JPanel(new GridBagLayout());
        qcmPanel.setBackground(UITheme.SECONDARY_COLOR);
        qcmPanel.setBorder(BorderFactory.createTitledBorder("Options QCM"));

        qcmOptionsPanel = new JPanel(new GridBagLayout());
        qcmOptionsPanel.setBackground(UITheme.SECONDARY_COLOR);

        JButton addOptionButton = new JButton("Ajouter une option");
        UITheme.setupButton(addOptionButton);
        addOptionButton.addActionListener(e -> addQCMOption());

        GridBagConstraints qcmGbc = new GridBagConstraints();
        qcmGbc.gridx = 0;
        qcmGbc.gridy = 0;
        qcmGbc.gridwidth = 2;
        qcmGbc.fill = GridBagConstraints.HORIZONTAL;
        qcmPanel.add(qcmOptionsPanel, qcmGbc);

        qcmGbc.gridy = 1;
        qcmGbc.gridwidth = 1;
        qcmPanel.add(addOptionButton, qcmGbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 3;
        panel.add(qcmPanel, gbc);

        // Ajouter les deux premières options par défaut
        addQCMOption();
        addQCMOption();
    }

    private void addYesNoSection(JPanel panel, GridBagConstraints gbc) {
        yesNoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        yesNoPanel.setBackground(UITheme.SECONDARY_COLOR);
        yesNoPanel.setBorder(BorderFactory.createTitledBorder("Réponse correcte"));

        trueRadioButton = new JRadioButton("Vrai");
        falseRadioButton = new JRadioButton("Faux");

        ButtonGroup yesNoGroup = new ButtonGroup();
        yesNoGroup.add(trueRadioButton);
        yesNoGroup.add(falseRadioButton);
        trueRadioButton.setSelected(true);

        yesNoPanel.add(trueRadioButton);
        yesNoPanel.add(falseRadioButton);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 3;
        panel.add(yesNoPanel, gbc);
    }

    private void addCreateButton(JPanel panel, GridBagConstraints gbc) {
        JButton createButton = new JButton("Créer la question");
        UITheme.setupButton(createButton);
        createButton.addActionListener(e -> createQuestion());

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 0, 20, 0);
        panel.add(createButton, gbc);
    }

    private void addQCMOption() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = qcmOptions.size();
        gbc.insets = new Insets(2, 2, 2, 2);
        gbc.anchor = GridBagConstraints.WEST;

        JPanel optionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        optionPanel.setBackground(UITheme.SECONDARY_COLOR);

        JTextField optionField = new JTextField(20);
        UITheme.setupTextField(optionField);
        qcmOptions.add(optionField);

        JCheckBox correctCheck = new JCheckBox("Bonne réponse");
        qcmCorrectChecks.add(correctCheck);

        JButton deleteButton = new JButton("×");
        UITheme.setupButton(deleteButton);
        deleteButton.setForeground(Color.RED);
        deleteButton.addActionListener(e -> removeQCMOption(optionPanel, optionField));

        optionPanel.add(optionField);
        optionPanel.add(correctCheck);
        optionPanel.add(deleteButton);

        qcmOptionsPanel.add(optionPanel, gbc);
        revalidate();
        repaint();
    }

    private void removeQCMOption(JPanel optionPanel, JTextField optionField) {
        if (!questionController.canRemoveQCMOption(qcmOptions.size())) {
            JOptionPane.showMessageDialog(this,
                    "Un QCM doit contenir au moins deux options.",
                    "Impossible de supprimer", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int removeIndex = -1;
        for (int i = 0; i < qcmOptionsPanel.getComponentCount(); i++) {
            if (qcmOptionsPanel.getComponent(i) == optionPanel) { removeIndex = i; break; }
        }

        qcmOptions.remove(optionField);
        JCheckBox check = (JCheckBox) optionPanel.getComponent(1);
        boolean wasSelected = check.isSelected();
        qcmCorrectChecks.remove(check);
        qcmOptionsPanel.remove(optionPanel);

        // Si l'option supprimée était la bonne réponse, on sélectionne la première par défaut
        if (wasSelected && qcmOptionsPanel.getComponentCount() > 0) {
            JPanel firstOptionPanel = (JPanel) qcmOptionsPanel.getComponent(0);
            JCheckBox firstCheck = (JCheckBox) firstOptionPanel.getComponent(1);
            firstCheck.setSelected(true);
        }

        reorganizeQCMOptions();
        revalidate();
        repaint();
    }

    private void updateFieldsVisibility() {
        boolean isText = textRadioButton.isSelected();
        boolean isNumeric = numericRadioButton.isSelected();
        boolean isQCM = qcmRadioButton.isSelected();
        boolean isYesNo = yesNoRadioButton.isSelected();
        boolean isOpen = openRadioButton.isSelected();

        // Gérer la visibilité des champs selon le type de question
        answerLabel.setVisible(isText || isNumeric);
        answerField.setVisible(isText || isNumeric);
        errorMarginLabel.setVisible(isNumeric);
        errorMarginField.setVisible(isNumeric);
        qcmPanel.setVisible(isQCM);
        yesNoPanel.setVisible(isYesNo);

        // Les points sont visibles pour tous les types de questions
        pointsField.setVisible(true);

        revalidate();
        repaint();
    }

    private void reorganizeQCMOptions() {
        Component[] components = qcmOptionsPanel.getComponents();
        qcmOptionsPanel.removeAll();

        for (int i = 0; i < components.length; i++) {
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.insets = new Insets(2, 2, 2, 2);
            gbc.anchor = GridBagConstraints.WEST;
            qcmOptionsPanel.add(components[i], gbc);
        }
    }

    private void createQuestion() {
        String title = questionTitleField.getText().trim();
        int points;

        try {
            points = Integer.parseInt(pointsField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Le nombre de points doit être un entier valide.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if (textRadioButton.isSelected()) {
                String answer = answerField.getText().trim();
                questionController.createTextQuestion(title, answer, points);
            } else if (numericRadioButton.isSelected()) {
                double numericAnswer = Double.parseDouble(answerField.getText().trim());
                double marginOfError = Double.parseDouble(errorMarginField.getText().trim());
                questionController.createNumericQuestion(title, numericAnswer, marginOfError, points);
            } else if (qcmRadioButton.isSelected()) {
                createQCMQuestionFromFields(title, points);
            } else if (yesNoRadioButton.isSelected()) {
                boolean correctAnswer = trueRadioButton.isSelected();
                questionController.createYesNoQuestion(title, correctAnswer, points);
            } else if (openRadioButton.isSelected()) {
                questionController.createOpenQuestion(title, points);
            }

            clearFields();
            JOptionPane.showMessageDialog(this, "Question créée avec succès !");

            Quiz currentQuiz = teacherView.getQuizController().getCurrentQuiz();
            if (currentQuiz != null) {
                teacherView.showQuizDetailsView(currentQuiz.getId());
            }

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la création : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void createQCMQuestionFromFields(String title, int points) {
        List<String> options = new ArrayList<>();
        List<Integer> correctIndices = new ArrayList<>();

        Component[] components = qcmOptionsPanel.getComponents();
        for (int i = 0; i < components.length; i++) {
            if (components[i] instanceof JPanel) {
                JPanel optionPanel = (JPanel) components[i];
                JTextField optionField = (JTextField) optionPanel.getComponent(0);
                JCheckBox checkBox = (JCheckBox) optionPanel.getComponent(1);

                String optionText = optionField.getText().trim();
                if (optionText.isEmpty()) {
                    throw new IllegalArgumentException("Toutes les options QCM doivent être remplies.");
                }
                options.add(optionText);

                if (checkBox.isSelected()) {
                    correctIndices.add(i);
                }
            }
        }

        if (correctIndices.isEmpty()) {
            throw new IllegalArgumentException("Veuillez sélectionner au moins une bonne réponse pour le QCM.");
        }

        questionController.createQCMQuestion(title, options, correctIndices, points);
    }

    private void clearFields() {
        questionTitleField.setText("");
        pointsField.setText("1");
        answerField.setText("");
        errorMarginField.setText("0.1");

        // Réinitialiser les options QCM
        qcmOptionsPanel.removeAll();
        qcmOptions.clear();
        qcmCorrectChecks.clear();
        addQCMOption();
        addQCMOption();

        // Réinitialiser le type de question
        textRadioButton.setSelected(true);
        updateFieldsVisibility();

        revalidate();
        repaint();
    }
}
