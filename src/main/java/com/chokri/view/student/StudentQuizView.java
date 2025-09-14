/**
 *
 */
package com.chokri.view.student;

import com.chokri.controller.StudentQuizController;
import com.chokri.model.question.*;
import com.chokri.model.quiz.Quiz;
import com.chokri.repository.JsonDataStore;
import com.chokri.view.common.UITheme;
import com.chokri.view.HomeView;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class StudentQuizView extends JPanel {
    private final StudentQuizController controller;
    private final Quiz quiz;
    private final String userId;

    private JPanel questionPanel;
    private JLabel timerLabel;
    private JButton nextButton;
    private JButton previousButton;
    private JLabel questionCountLabel;
    private JProgressBar progressBar; // Barre de progression

    /**
     * Constructeur de la vue du quiz pour les étudiants.
     *
     * @param homeView La vue principale de l'application.
     * @param quiz    Le quiz à afficher.
     * @param dataStore Le magasin de données JSON
     * @param userId  L'ID de l'utilisateur étudiant.
     */
    public StudentQuizView(HomeView homeView, Quiz quiz, JsonDataStore dataStore, String userId) {
        this.quiz = quiz;
        this.userId = userId;

        // Vérifier si l'étudiant a déjà soumis ce quiz
        if (dataStore.hasStudentSubmittedQuiz(userId, quiz.getId())) {
            JOptionPane.showMessageDialog(null,
                    "Vous avez déjà soumis ce quiz. Vous ne pouvez pas le soumettre à nouveau.",
                    "Quiz déjà soumis",
                    JOptionPane.WARNING_MESSAGE);

            // Rediriger vers la vue étudiant
            SwingUtilities.invokeLater(() -> {
                StudentView studentView = new StudentView(homeView, dataStore, userId);
                homeView.showCustomView(studentView);
            });

            // Initialiser le contrôleur quand même pour éviter les NullPointerException
            this.controller = new StudentQuizController(homeView, quiz, dataStore, userId);
            this.controller.setView(this);
            return;
        }

        this.controller = new StudentQuizController(homeView, quiz, dataStore, userId);
        this.controller.setView(this);

        initializeUI();
        controller.startQuiz();
    }


    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        UITheme.setupPanel(this);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.SECONDARY_COLOR);

        JLabel titleLabel = new JLabel(quiz.getTitle(), SwingConstants.CENTER);
        UITheme.setupTitle(titleLabel);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        timerLabel = new JLabel("", SwingConstants.RIGHT);
        timerLabel.setFont(UITheme.HEADER_FONT);
        timerLabel.setBorder(new EmptyBorder(0, 0, 0, 20));
        headerPanel.add(timerLabel, BorderLayout.EAST);

        // Ajout d'un panneau pour la barre de progression
        JPanel progressPanel = new JPanel(new BorderLayout(5, 0));
        progressPanel.setBackground(UITheme.SECONDARY_COLOR);
        progressPanel.setBorder(new EmptyBorder(5, 10, 10, 10));

        // Barre de progression pour visualiser l'avancement dans le quiz
        progressBar = new JProgressBar(0, controller.getQuestions().size());
        progressBar.setValue(1); // Commence à la première question
        progressBar.setStringPainted(true);
        progressBar.setString("Question 1/" + controller.getQuestions().size());
        progressBar.setForeground(UITheme.PRIMARY_COLOR);
        progressPanel.add(progressBar, BorderLayout.CENTER);

        headerPanel.add(progressPanel, BorderLayout.SOUTH);

        questionPanel = new JPanel();
        questionPanel.setLayout(new BoxLayout(questionPanel, BoxLayout.Y_AXIS));
        UITheme.setupPanel(questionPanel);

        JPanel navigationPanel = new JPanel(new BorderLayout());
        navigationPanel.setBackground(UITheme.BACKGROUND_COLOR);

        questionCountLabel = new JLabel("", SwingConstants.CENTER);
        questionCountLabel.setFont(UITheme.HEADER_FONT);

        previousButton = new JButton("Précédent");
        UITheme.setupButton(previousButton);
        previousButton.addActionListener(e -> controller.previousQuestion());

        nextButton = new JButton("Suivant");
        UITheme.setupButton(nextButton);
        nextButton.addActionListener(e -> controller.nextQuestion());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(UITheme.BACKGROUND_COLOR);
        buttonPanel.add(previousButton);
        buttonPanel.add(nextButton);

        navigationPanel.add(questionCountLabel, BorderLayout.NORTH);
        navigationPanel.add(buttonPanel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(new JScrollPane(questionPanel), BorderLayout.CENTER);
        add(navigationPanel, BorderLayout.SOUTH);
    }

    /**
     * Affiche un message indiquant qu'il n'y a pas de questions dans le quiz.
     *
     */
    public void displayNoQuestionsMessage() {
        questionPanel.removeAll();

        JLabel noQuestionsLabel = new JLabel("Ce quiz ne contient aucune question.", SwingConstants.CENTER);
        noQuestionsLabel.setFont(UITheme.HEADER_FONT);
        noQuestionsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        questionPanel.add(Box.createVerticalGlue());
        questionPanel.add(noQuestionsLabel);
        questionPanel.add(Box.createVerticalGlue());

        nextButton.setText("Terminer");
        nextButton.setEnabled(true);
        previousButton.setEnabled(false);

        questionPanel.revalidate();
        questionPanel.repaint();
    }

    /**
     *
     * @param question
     */
    public void displayQuestion(Question question) {
        questionPanel.removeAll();

        JLabel questionLabel = new JLabel(question.getTitle());
        questionLabel.setFont(UITheme.HEADER_FONT);
        questionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        questionLabel.setBorder(new EmptyBorder(10, 10, 20, 10));

        questionPanel.add(questionLabel);

        switch (question) {
            case QuestionQCM questionQCM -> displayQCMQuestion(questionQCM);
            case QuestionText questionText -> displayTextQuestion(questionText);
            case QuestionNum questionNum -> displayNumericQuestion(questionNum);
            case QuestionYesNo questionYesNo -> displayYesNoQuestion(questionYesNo);
            default -> displayOpenQuestion(question);
        }

        questionPanel.revalidate();
        questionPanel.repaint();
    }

    /**
     *
     * @param question
     */
    private void displayOpenQuestion(Question question) {
        JTextArea textArea = new JTextArea(8, 40);
        textArea.setFont(UITheme.LABEL_FONT);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        String previousAnswer = controller.getUserAnswer(question.getId());
        if (previousAnswer != null) {
            textArea.setText(previousAnswer);
        }

        JLabel infoLabel = new JLabel("Cette question sera notée manuellement par l'enseignant");
        infoLabel.setFont(UITheme.LABEL_FONT.deriveFont(Font.ITALIC));
        infoLabel.setForeground(Color.GRAY);
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        questionPanel.add(infoLabel);

        textArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateAnswer(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateAnswer(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateAnswer(); }
            private void updateAnswer() {
                controller.updateUserAnswer(question.getId(), textArea.getText());
            }
        });

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPane.setPreferredSize(new Dimension(500, 200));

        questionPanel.add(Box.createVerticalStrut(10));
        questionPanel.add(scrollPane);
    }

    /**
     *
     * @param question
     */
    private void displayQCMQuestion(QuestionQCM question) {
        List<String> options = question.getOptions();
        String previousAnswer = controller.getUserAnswer(question.getId());
        // On récupère les indices cochés précédemment
        java.util.Set<Integer> checkedIndices = new java.util.HashSet<>();
        if (previousAnswer != null && !previousAnswer.isEmpty()) {
            for (String idxStr : previousAnswer.split(",")) {
                try {
                    checkedIndices.add(Integer.parseInt(idxStr.trim()));
                } catch (NumberFormatException ignored) {}
            }
        }
        java.util.List<JCheckBox> checkBoxes = new java.util.ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            JCheckBox checkBox = new JCheckBox(options.get(i));
            checkBox.setFont(UITheme.LABEL_FONT);
            checkBox.setAlignmentX(Component.LEFT_ALIGNMENT);
            if (checkedIndices.contains(i)) {
                checkBox.setSelected(true);
            }
            final int optionIndex = i;
            checkBox.addActionListener(e -> {
                // Met à jour la réponse avec tous les indices cochés
                java.util.List<String> selectedIndices = new java.util.ArrayList<>();
                for (int j = 0; j < checkBoxes.size(); j++) {
                    if (checkBoxes.get(j).isSelected()) {
                        selectedIndices.add(String.valueOf(j));
                    }
                }
                controller.updateUserAnswer(question.getId(), String.join(",", selectedIndices));
            });
            checkBoxes.add(checkBox);
            questionPanel.add(checkBox);
        }
    }

    /**
     *
     * @param question
     */
    private void displayTextQuestion(QuestionText question) {
        JTextArea textArea = new JTextArea(5, 20);
        textArea.setFont(UITheme.LABEL_FONT);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        String previousAnswer = controller.getUserAnswer(question.getId());
        if (previousAnswer != null) {
            textArea.setText(previousAnswer);
        }

        textArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateAnswer(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateAnswer(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateAnswer(); }
            private void updateAnswer() {
                controller.updateUserAnswer(question.getId(), textArea.getText().trim());
            }
        });

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPane.setPreferredSize(new Dimension(400, 150));

        questionPanel.add(scrollPane);
    }

    /**
     *
     * @param question
     */
    private void displayNumericQuestion(QuestionNum question) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(0.0, 0.0, Double.MAX_VALUE, 0.01));
        spinner.setPreferredSize(new Dimension(100, spinner.getPreferredSize().height));
        spinner.setFont(UITheme.LABEL_FONT);

        String previousAnswer = controller.getUserAnswer(question.getId());
        if (previousAnswer != null) {
            try {
                spinner.setValue(Double.parseDouble(previousAnswer));
            } catch (NumberFormatException e) {
                // Ignore
            }
        }

        spinner.addChangeListener(e -> {
            Object value = spinner.getValue();
            if (value instanceof Number) {
                java.math.BigDecimal bd = new java.math.BigDecimal(value.toString());
                controller.updateUserAnswer(question.getId(), bd.stripTrailingZeros().toPlainString());
            }
        });

        JPanel spinnerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        spinnerPanel.setOpaque(false);
        spinnerPanel.add(spinner);

        questionPanel.add(spinnerPanel);
    }

    /**
     *
     * @param question
     */
    private void displayYesNoQuestion(QuestionYesNo question) {
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        radioPanel.setOpaque(false);
        ButtonGroup buttonGroup = new ButtonGroup();

        JRadioButton yesButton = new JRadioButton("Vrai");
        JRadioButton noButton = new JRadioButton("Faux");
        yesButton.setFont(UITheme.LABEL_FONT);
        noButton.setFont(UITheme.LABEL_FONT);

        String previousAnswer = controller.getUserAnswer(question.getId());
        if (previousAnswer != null) {
            if ("true".equals(previousAnswer)) {
                yesButton.setSelected(true);
            } else if ("false".equals(previousAnswer)) {
                noButton.setSelected(true);
            }
        }

        yesButton.addActionListener(e -> controller.updateUserAnswer(question.getId(), "true"));
        noButton.addActionListener(e -> controller.updateUserAnswer(question.getId(), "false"));

        buttonGroup.add(yesButton);
        buttonGroup.add(noButton);
        radioPanel.add(yesButton);
        radioPanel.add(noButton);

        questionPanel.add(radioPanel);
    }

    /**
     *
     * @param hasPrevious
     * @param isLast
     * @param countLabel
     */
    public void updateNavigationControls(boolean hasPrevious, boolean isLast, String countLabel) {
        previousButton.setEnabled(hasPrevious);
        nextButton.setText(isLast ? "Terminer" : "Suivant");
        questionCountLabel.setText(countLabel);
    }

    /**
     *
     * @param text
     */
    public void updateTimerLabel(String text) {
        timerLabel.setText(text);
    }

    /**
     *
     * @param color
     */
    public void setTimerColor(Color color) {
        timerLabel.setForeground(color);
    }

    /**
     *
     */
    @Override
    public void removeNotify() {
        // Arrêter le timer lorsque la vue est démontée pour éviter les fuites
        if (controller != null) {
            controller.stopTimer();
        }
        super.removeNotify();
    }

    public String getCurrentUserId() {
        return this.userId;
    }

    /**
     * Met à jour la barre de progression en fonction de l'index de la question actuelle.
     *
     * @param currentIndex L'index de la question actuelle (commençant à 0).
     */
    public void updateProgressBar(int currentIndex) {
        progressBar.setValue(currentIndex + 1);
        progressBar.setString("Question " + (currentIndex + 1) + "/" + controller.getQuestions().size());
    }

    /**
     * Affiche un résumé des réponses de l'étudiant avant la soumission finale.
     *
     * @param questions La liste des questions du quiz
     * @param userAnswers Les réponses fournies par l'étudiant (Map<questionId, réponse>)
     */
    public void displaySubmissionSummary(List<Question> questions, Map<String, String> userAnswers) {
        // Vider et reconfigurer le panneau principal
        questionPanel.removeAll();
        questionPanel.setLayout(new BoxLayout(questionPanel, BoxLayout.Y_AXIS));

        // Titre du résumé
        JLabel summaryTitle = new JLabel("Résumé de vos réponses", SwingConstants.CENTER);
        summaryTitle.setFont(UITheme.TITLE_FONT);
        summaryTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        summaryTitle.setBorder(new EmptyBorder(15, 0, 15, 0));
        questionPanel.add(summaryTitle);

        // Instructions
        JLabel instructions = new JLabel("Veuillez vérifier vos réponses avant de soumettre le quiz.", SwingConstants.CENTER);
        instructions.setFont(UITheme.LABEL_FONT);
        instructions.setAlignmentX(Component.CENTER_ALIGNMENT);
        instructions.setBorder(new EmptyBorder(0, 0, 15, 0));
        questionPanel.add(instructions);

        // Créer un panel avec scroll pour toutes les réponses
        JPanel answersPanel = new JPanel();
        answersPanel.setLayout(new BoxLayout(answersPanel, BoxLayout.Y_AXIS));
        UITheme.setupPanel(answersPanel);

        // Compteur de questions sans réponse
        int unansweredCount = 0;

        // Parcourir toutes les questions et afficher les réponses
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            String questionId = question.getId();
            String userAnswer = userAnswers.get(questionId);
            boolean isAnswered = (userAnswer != null && !userAnswer.trim().isEmpty());

            // Ajouter séparateur
            if (i > 0) {
                answersPanel.add(new JSeparator());
                answersPanel.add(Box.createVerticalStrut(10));
            }

            // Panneau pour chaque question/réponse
            JPanel itemPanel = new JPanel();
            itemPanel.setLayout(new BoxLayout(itemPanel, BoxLayout.Y_AXIS));
            itemPanel.setOpaque(false);
            itemPanel.setBorder(new EmptyBorder(5, 10, 5, 10));

            // Numéro et titre de la question
            JLabel questionLabel = new JLabel("Q" + (i+1) + ": " + question.getTitle());
            questionLabel.setFont(UITheme.HEADER_FONT);
            questionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            itemPanel.add(questionLabel);
            itemPanel.add(Box.createVerticalStrut(5));

            // Afficher la réponse
            JLabel answerLabel = new JLabel();
            answerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            if (isAnswered) {
                String formattedAnswer = formatAnswer(question, userAnswer);
                answerLabel.setText("Votre réponse: " + formattedAnswer);
                answerLabel.setForeground(UITheme.PRIMARY_COLOR);
            } else {
                answerLabel.setText("Aucune réponse");
                answerLabel.setForeground(Color.RED);
                unansweredCount++;
            }

            itemPanel.add(answerLabel);
            itemPanel.add(Box.createVerticalStrut(5));
            answersPanel.add(itemPanel);
            answersPanel.add(Box.createVerticalStrut(10));
        }

        // Ajouter le panneau de réponses avec défilement
        JScrollPane scrollPane = new JScrollPane(answersPanel);
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        scrollPane.setPreferredSize(new Dimension(600, 400));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        questionPanel.add(scrollPane);

        // Ajouter statistiques sur les réponses
        String statsText = String.format("%d/%d questions répondues",
                questions.size() - unansweredCount, questions.size());
        JLabel statsLabel = new JLabel(statsText, SwingConstants.CENTER);
        statsLabel.setFont(UITheme.LABEL_FONT);
        statsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsLabel.setBorder(new EmptyBorder(15, 0, 15, 0));
        questionPanel.add(statsLabel);

        // Panel pour les boutons d'action
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        UITheme.setupPanel(actionPanel);

        // Bouton pour continuer le quiz
        JButton continueButton = new JButton("Continuer le quiz");
        UITheme.setupButton(continueButton);
        continueButton.addActionListener(e -> {
            resetToQuestionMode();
            controller.returnToLastQuestion();
        });

        // Bouton pour soumettre
        JButton submitButton = new JButton("Soumettre le quiz");
        UITheme.setupButton(submitButton);
        submitButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Êtes-vous sûr de vouloir soumettre définitivement ce quiz ?",
                "Confirmation de soumission",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                // Après confirmation, mettre à jour l'interface pour montrer que le quiz est soumis
                actionPanel.removeAll();
                summaryTitle.setText("Quiz Soumis");
                instructions.setText("Merci d'avoir participé à ce quiz !");

                // Désactiver le défilement et garder l'affichage
                scrollPane.setEnabled(false);

                controller.confirmAndSubmitQuiz();

                // Rafraîchir l'interface
                actionPanel.revalidate();
                actionPanel.repaint();
            }
        });

        actionPanel.add(continueButton);
        actionPanel.add(submitButton);
        questionPanel.add(actionPanel);

        // Cacher les éléments de navigation standard
        previousButton.setVisible(false);
        nextButton.setVisible(false);
        questionCountLabel.setVisible(false);

        // Mettre à jour la progression à 100%
        updateProgressBar(questions.size() - 1);
        progressBar.setString("Résumé du quiz");

        // Rafraîchir l'affichage
        questionPanel.revalidate();
        questionPanel.repaint();
    }

    /**
     * Formatte une réponse pour l'affichage dans le résumé
     */
    private String formatAnswer(Question question, String rawAnswer) {
        if (rawAnswer == null || rawAnswer.isEmpty()) {
            return "Non répondu";
        }

        if (question instanceof QuestionQCM) {
            QuestionQCM qcm = (QuestionQCM) question;
            StringBuilder formattedAnswer = new StringBuilder();

            String[] selectedIndices = rawAnswer.split(",");
            for (String indexStr : selectedIndices) {
                try {
                    int index = Integer.parseInt(indexStr.trim());
                    if (index >= 0 && index < qcm.getOptions().size()) {
                        if (formattedAnswer.length() > 0) {
                            formattedAnswer.append(", ");
                        }
                        formattedAnswer.append(qcm.getOptions().get(index));
                    }
                } catch (NumberFormatException ignored) {
                    // Ignorer les formats non valides
                }
            }

            return formattedAnswer.toString();
        } else if (question instanceof QuestionYesNo) {
            return "true".equals(rawAnswer) ? "Vrai" : "Faux";
        }

        // Pour les autres types de questions, retourner la réponse brute
        return rawAnswer;
    }

    /**
     * Réinitialise l'interface pour revenir au mode d'affichage des questions
     */
    private void resetToQuestionMode() {
        // Restaurer les éléments de navigation
        previousButton.setVisible(true);
        nextButton.setVisible(true);
        questionCountLabel.setVisible(true);

        // Vider le panneau des questions
        questionPanel.removeAll();
    }
}
