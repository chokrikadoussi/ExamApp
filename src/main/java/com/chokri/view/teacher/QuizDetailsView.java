package com.chokri.view.teacher;

import com.chokri.controller.QuestionController;
import com.chokri.controller.QuizController;
import com.chokri.model.question.*;
import com.chokri.model.quiz.Quiz;
import com.chokri.view.common.BaseViewPanel;
import com.chokri.view.common.UITheme;
import com.chokri.view.components.ButtonPanelBuilder;
import com.chokri.view.components.MessageHelper;
import com.chokri.view.components.TableHelper;
import com.chokri.view.components.ModalDialogBuilder;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class QuizDetailsView extends BaseViewPanel {
    private final TeacherView teacherView;
    private final QuizController quizController;
    private final QuestionController questionController;
    private JTable questionsTable;
    private DefaultTableModel tableModel;
    private Quiz currentQuiz;
    private JLabel quizTitleLabel;
    private JLabel questionCountLabel;
    private JLabel timeLimitLabel;

    public QuizDetailsView(TeacherView teacherView, QuizController quizController, QuestionController questionController) {
        super();
        this.teacherView = teacherView;
        this.quizController = quizController;
        this.questionController = questionController;
        initUI();
    }

    @Override
    protected void initUI() {
        // 1. Header
        buildHeader("Détails du Quiz", () -> teacherView.showManageQuizView());

        // 2. Layout avec info à gauche + table à droite
        content.setLayout(new BorderLayout(15, 0));

        // 3. Panel info quiz
        JPanel infoPanel = createInfoPanel();
        content.add(infoPanel, BorderLayout.WEST);

        // 4. Table questions
        setupQuestionsTable();

        // 5. Actions footer
        buildFooterActions(new ButtonPanelBuilder()
            .alignment(ButtonPanelBuilder.Alignment.CENTER)
            .addViewButton(e -> viewSelectedQuestion())
            .addDeleteButton(e -> deleteSelectedQuestion())
            .addButton("Monter", e -> moveQuestionUp(), ButtonPanelBuilder.ButtonStyle.SECONDARY)
            .addButton("Descendre", e -> moveQuestionDown(), ButtonPanelBuilder.ButtonStyle.SECONDARY)
            .addButton("Statistiques", e -> showStatistics(), ButtonPanelBuilder.ButtonStyle.PRIMARY)
        );
    }

    private JPanel createInfoPanel() {
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        infoPanel.setPreferredSize(new Dimension(280, 0));

        // Titre avec bouton édition
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        quizTitleLabel = new JLabel("Titre: ");
        JButton editButton = primaryButton("Modifier", e -> showEditQuizDialog());
        editButton.setPreferredSize(new Dimension(80, 25));
        titlePanel.add(quizTitleLabel);
        titlePanel.add(Box.createHorizontalStrut(10));
        titlePanel.add(editButton);
        titlePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Labels info
        questionCountLabel = new JLabel("Questions: 0");
        timeLimitLabel = new JLabel("Temps limite: 0 minutes");

        // Ajout des composants
        infoPanel.add(titlePanel);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(questionCountLabel);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(timeLimitLabel);
        infoPanel.add(Box.createVerticalStrut(20));

        // Bouton ajout question
        JButton createQuestionButton = primaryButton("Ajouter une question", e -> createNewQuestion());
        createQuestionButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(createQuestionButton);

        return infoPanel;
    }

    private void setupQuestionsTable() {
        // Utilisation TableHelper.QuizTables pour cohérence
        questionsTable = TableHelper.QuizTables.createQuestionTable();
        tableModel = (DefaultTableModel) questionsTable.getModel();

        // Ajout au centre du content
        content.add(scroll(questionsTable), BorderLayout.CENTER);
    }


    /**
     * Met à jour l'affichage avec les données du quiz sélectionné
     * @param quizId L'ID du quiz à afficher
     */
    public void loadQuiz(String quizId) {
        Optional<Quiz> optionalQuiz = quizController.getQuizById(quizId);

        if (optionalQuiz.isPresent()) {
            currentQuiz = optionalQuiz.get();
            quizController.setCurrentQuiz(currentQuiz);
            updateQuizInfo();
            loadQuestions();
        } else {
            // Gérer le cas où le quiz n'est pas trouvé
            quizTitleLabel.setText("Quiz non trouvé");
            tableModel.setRowCount(0);
        }
    }

    private void showEditQuizDialog() {
        if (currentQuiz == null) return;

        // Création des références pour capturer les valeurs des champs
        final JTextField[] titleFieldRef = new JTextField[1];
        final JSpinner[] timeSpinnerRef = new JSpinner[1];

        JCheckBox manualGradingCheckBox = new JCheckBox();
        manualGradingCheckBox.setSelected(currentQuiz.isManualGrading());

        new ModalDialogBuilder(this)
            .title("Modifier le quiz")
            .size(400, 250)
            .addTextField("Titre", currentQuiz.getTitle())
            .addSpinner("Durée (minutes)", new SpinnerNumberModel(currentQuiz.getTimeLimit(), 0, 360, 5))
            .addFormField("Correction manuelle", manualGradingCheckBox)
            .addCancelButton(e -> {
                JDialog dialog = (JDialog) SwingUtilities.getWindowAncestor((Component) e.getSource());
                dialog.dispose();
            })
            .addSaveButton(e -> {
                JDialog dialog = (JDialog) SwingUtilities.getWindowAncestor((Component) e.getSource());

                // Récupération des valeurs depuis les composants du dialogue
                Container contentPane = dialog.getContentPane();
                JTextField titleField = findComponentOfType(contentPane, JTextField.class);
                JSpinner timeSpinner = findComponentOfType(contentPane, JSpinner.class);
                JCheckBox foundManualGradingCheckBox = findComponentOfType(contentPane, JCheckBox.class);

                if (titleField != null && timeSpinner != null && foundManualGradingCheckBox != null) {
                    String newTitle = titleField.getText().trim();
                    int newTimeLimit = (Integer) timeSpinner.getValue();
                    boolean newManualGrading = foundManualGradingCheckBox.isSelected();

                    if (newTitle.isEmpty()) {
                        MessageHelper.QuizMessages.showValidationError(dialog, "Titre");
                        return;
                    }

                    if (newTimeLimit <= 0) {
                        JOptionPane.showMessageDialog(dialog,
                            "La durée du quiz doit être supérieure à 0 minute.",
                            "Erreur de validation",
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    currentQuiz.setTitle(newTitle);
                    currentQuiz.setTimeLimit(newTimeLimit);
                    currentQuiz.setManualGrading(newManualGrading);

                    if (quizController.updateQuiz(currentQuiz)) {
                        updateQuizInfo();
                        dialog.dispose();
                        MessageHelper.CrudMessages.showUpdateSuccess(this, "Quiz");
                    } else {
                        MessageHelper.CrudMessages.showUpdateError(this, "Quiz", "Erreur lors de la sauvegarde");
                    }
                }
            })
            .showModal();
    }

    /**
     * Méthode utilitaire pour trouver un composant d'un type spécifique dans un conteneur
     */
    private <T extends Component> T findComponentOfType(Container container, Class<T> type) {
        for (Component comp : container.getComponents()) {
            if (type.isInstance(comp)) {
                return type.cast(comp);
            }
            if (comp instanceof Container subContainer) {
                T result = findComponentOfType(subContainer, type);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private void updateQuizInfo() {
        if (currentQuiz != null) {
            quizTitleLabel.setText("Titre: " + currentQuiz.getTitle());
            questionCountLabel.setText("Questions: " + currentQuiz.getQuestionIds().size());
            timeLimitLabel.setText("Temps limite: " + currentQuiz.getTimeLimit() + " minutes");
        }
    }

    private void loadQuestions() {
        tableModel.setRowCount(0);
        if (currentQuiz == null) return;

        List<Question> questions = questionController.getQuestionsByIds(currentQuiz.getQuestionIds());

        for (Question question : questions) {
            Object[] rowData = {
                question.getId(),
                question.getTitle(),
                getQuestionType(question),
                question.getPoints()
            };
            tableModel.addRow(rowData);
        }
    }

    private String getQuestionType(Question question) {
        if (question == null) {
            return "Inconnu";
        }

        return switch (question) {
            case QuestionText ignored -> "Texte";
            case QuestionQCM ignored -> "QCM";
            case QuestionNum ignored -> "Numérique";
            case QuestionYesNo ignored -> "Vrai/Faux";
            default -> "Ouverte";
        };
    }

    private void createNewQuestion() {
        if (currentQuiz == null) {
            MessageHelper.showError(this, "Aucun quiz n'est chargé.");
            return;
        }
        teacherView.showCreateQuestionView();
    }

    private String getSelectedQuestionId() {
        return selectedIdOrWarn(questionsTable, "question");
    }

    private void viewSelectedQuestion() {
        String questionId = getSelectedQuestionId();
        if (questionId != null) {
            showQuestionDetailsDialog(questionId);
        }
    }

    private void showQuestionDetailsDialog(String questionId) {
        DefaultListModel<String> optionsModel;
        List<JCheckBox> correctChecks = new ArrayList<>();
        JPanel correctPanel = new JPanel();

        Question question = questionController.getQuestionById(questionId).orElse(null);
        if (question == null) {
            JOptionPane.showMessageDialog(this, "Question introuvable.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Détails de la question", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setBackground(UITheme.SECONDARY_COLOR);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UITheme.SECONDARY_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Titre
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel titleLabel = new JLabel("Titre:");
        UITheme.setupLabel(titleLabel);
        formPanel.add(titleLabel, gbc);
        gbc.gridx = 1;
        JTextField titleField = new JTextField(question.getTitle(), 20);
        UITheme.setupTextField(titleField);
        formPanel.add(titleField, gbc);

        // Points
        gbc.gridx = 0;
        gbc.gridy++;
        JLabel pointsLabel = new JLabel("Points:");
        UITheme.setupLabel(pointsLabel);
        formPanel.add(pointsLabel, gbc);
        gbc.gridx = 1;
        JSpinner pointsSpinner = new JSpinner(new SpinnerNumberModel(question.getPoints(), 1, 100, 1));
        formPanel.add(pointsSpinner, gbc);

        // Type (affichage seulement)
        gbc.gridx = 0;
        gbc.gridy++;
        JLabel typeLabel = new JLabel("Type:");
        UITheme.setupLabel(typeLabel);
        formPanel.add(typeLabel, gbc);
        gbc.gridx = 1;
        JLabel typeValueLabel = new JLabel(getQuestionType(question));
        UITheme.setupLabel(typeValueLabel);
        formPanel.add(typeValueLabel, gbc);

        // Champs spécifiques selon le type
        int baseRow = gbc.gridy;
        if (question instanceof QuestionQCM qcm) {
            // Options QCM
            gbc.gridx = 0;
            gbc.gridy = baseRow + 1;
            JLabel optionsLabel = new JLabel("Options:");
            UITheme.setupLabel(optionsLabel);
            formPanel.add(optionsLabel, gbc);
            gbc.gridx = 1;
            optionsModel = new DefaultListModel<>();
            for (String opt : qcm.getOptions()) optionsModel.addElement(opt);
            JList<String> optionsList = new JList<>(optionsModel);
            optionsList.setVisibleRowCount(4);
            JScrollPane optionsScroll = new JScrollPane(optionsList);
            optionsScroll.setPreferredSize(new Dimension(200, 80));
            formPanel.add(optionsScroll, gbc);
            // Ajout/suppression option
            JPanel optionButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton addOptionBtn = new JButton("+");
            JButton removeOptionBtn = new JButton("-");
            List<JCheckBox> finalCorrectChecks = correctChecks;
            JPanel finalCorrectPanel = correctPanel;
            addOptionBtn.addActionListener(e -> {
                String newOpt = JOptionPane.showInputDialog(dialog, "Nouvelle option:");
                if (newOpt != null && !newOpt.trim().isEmpty()) {
                    optionsModel.addElement(newOpt.trim());
                    JCheckBox newCheck = new JCheckBox(newOpt.trim());
                    finalCorrectChecks.add(newCheck);
                    finalCorrectPanel.add(newCheck);
                    finalCorrectPanel.revalidate();
                    finalCorrectPanel.repaint();
                }
            });
            removeOptionBtn.addActionListener(e -> {
                int idx = optionsList.getSelectedIndex();
                if (idx >= 0 && optionsModel.size() > 2) {
                    optionsModel.remove(idx);
                    JCheckBox removedCheck = finalCorrectChecks.remove(idx);
                    finalCorrectPanel.remove(removedCheck);
                    finalCorrectPanel.revalidate();
                    finalCorrectPanel.repaint();
                }
            });
            optionButtons.add(addOptionBtn);
            optionButtons.add(removeOptionBtn);
            gbc.gridy++;
            formPanel.add(optionButtons, gbc);
            // Index bonne(s) réponse(s) QCM
            gbc.gridx = 0;
            gbc.gridy++;
            JLabel correctLabel = new JLabel("Bonne(s) réponse(s) :");
            UITheme.setupLabel(correctLabel);
            formPanel.add(correctLabel, gbc);
            gbc.gridx = 1;
            correctPanel = new JPanel();
            correctPanel.setLayout(new BoxLayout(correctPanel, BoxLayout.Y_AXIS));
            correctChecks = new ArrayList<>();
            for (int i = 0; i < optionsModel.size(); i++) {
                JCheckBox check = new JCheckBox("Option " + i);
                check.setText(optionsModel.get(i));
                if (qcm.getCorrectOptionIndices().contains(i)) check.setSelected(true);
                correctChecks.add(check);
                correctPanel.add(check);
            }
            formPanel.add(correctPanel, gbc);
        } else {
            correctPanel = null;
            correctChecks = null;
            optionsModel = null;
            switch (question) {
                case QuestionNum num -> {
                    // Réponse attendue
                    gbc.gridx = 0;
                    gbc.gridy = baseRow + 1;
                    JLabel answerLabel = new JLabel("Réponse attendue:");
                    UITheme.setupLabel(answerLabel);
                    formPanel.add(answerLabel, gbc);
                    gbc.gridx = 1;
                    JSpinner answerSpinner = new JSpinner(new SpinnerNumberModel(num.getAnswer(), -10000, 10000, 0.01));
                    formPanel.add(answerSpinner, gbc);
                    // Marge d'erreur
                    gbc.gridx = 0;
                    gbc.gridy++;
                    JLabel marginLabel = new JLabel("Marge d'erreur:");
                    UITheme.setupLabel(marginLabel);
                    formPanel.add(marginLabel, gbc);
                    gbc.gridx = 1;
                    JSpinner marginSpinner = new JSpinner(new SpinnerNumberModel(num.getMarginOfError(), 0.01, 10000, 0.01));
                    formPanel.add(marginSpinner, gbc);
                }
                case QuestionText text -> {
                    // Réponse(s) attendue(s)
                    gbc.gridx = 0;
                    gbc.gridy = baseRow + 1;
                    JLabel answersLabel = new JLabel("Réponse(s) attendue(s):");
                    UITheme.setupLabel(answersLabel);
                    formPanel.add(answersLabel, gbc);
                    gbc.gridx = 1;
                    JTextField answersField = new JTextField(text.getAnswersAsCSV(), 20);
                    UITheme.setupTextField(answersField);
                    formPanel.add(answersField, gbc);
                }
                case QuestionYesNo yesno -> {
                    // Bonne réponse Oui/Non
                    gbc.gridx = 0;
                    gbc.gridy = baseRow + 1;
                    JLabel correctLabel = new JLabel("Bonne réponse:");
                    UITheme.setupLabel(correctLabel);
                    formPanel.add(correctLabel, gbc);
                    gbc.gridx = 1;
                    JComboBox<String> correctCombo = new JComboBox<>(new String[]{"Vrai", "Faux"});
                    correctCombo.setSelectedIndex(yesno.isCorrectAnswer() ? 0 : 1);
                    formPanel.add(correctCombo, gbc);
                }
                default -> {
                }
            }
        }

        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(UITheme.SECONDARY_COLOR);
        JButton cancelButton = new JButton("Annuler");
        JButton saveButton = new JButton("Enregistrer modifications");
        UITheme.setupButton(cancelButton);
        UITheme.setupButton(saveButton);
        cancelButton.addActionListener(e -> dialog.dispose());
        List<JCheckBox> finalCorrectChecks1 = correctChecks;
        saveButton.addActionListener(e -> {
            try {
                String newTitle = titleField.getText().trim();
                int newPoints = (Integer) pointsSpinner.getValue();
                com.chokri.utils.Validators.requireNonBlank(newTitle, "Titre");
                com.chokri.utils.Validators.requirePositive(newPoints, "Points");

                // Update question fields
                question.setTitle(newTitle);
                question.setPoints(newPoints);

                // Mise à jour spécifique selon le type de question
                switch (question) {
                    case QuestionQCM qcm -> {
                        // Mettre à jour les options
                        List<String> newOptions = new ArrayList<>();
                        for (int i = 0; i < optionsModel.size(); i++) {
                            newOptions.add(optionsModel.get(i));
                        }
                        qcm.setOptions(newOptions);
                        // Mettre à jour les indices des bonnes réponses
                        List<Integer> newCorrectIndices = new ArrayList<>();
                        for (int i = 0; i < finalCorrectChecks1.size(); i++) {
                            if (finalCorrectChecks1.get(i).isSelected()) newCorrectIndices.add(i);
                        }
                        if (newCorrectIndices.isEmpty()) {
                            throw new IllegalArgumentException("Veuillez sélectionner au moins une bonne réponse pour le QCM.");
                        }
                        qcm.setCorrectOptionIndices(newCorrectIndices);
                    }
                    case QuestionNum num -> {
                        // Récupérer les composants de l'interface pour QuestionNum
                        Component[] components = formPanel.getComponents();
                        JSpinner answerSpinner = null;
                        JSpinner marginSpinner = null;
                        for (Component comp : components) {
                            if (comp instanceof JSpinner spinner) {
                                if (answerSpinner == null) {
                                    answerSpinner = spinner;
                                } else {
                                    marginSpinner = spinner;
                                    break;
                                }
                            }
                        }
                        if (answerSpinner != null && marginSpinner != null) {
                            double newAnswer = ((Number) answerSpinner.getValue()).doubleValue();
                            double newMargin = ((Number) marginSpinner.getValue()).doubleValue();
                            num.setAnswer(newAnswer);
                            num.setMarginOfError(newMargin);
                        }
                    }
                    case QuestionText text -> {
                        // Récupérer le champ de réponse pour QuestionText
                        Component[] components = formPanel.getComponents();
                        for (Component comp : components) {
                            if (comp instanceof JTextField textField && !textField.equals(titleField)) {
                                String newAnswersCSV = textField.getText().trim();
                                if (!newAnswersCSV.isEmpty()) {
                                    text.setAnswersFromCSV(newAnswersCSV);
                                }
                                break;
                            }
                        }
                    }
                    case QuestionYesNo yesno -> {
                        // Récupérer le combo box pour QuestionYesNo
                        Component[] components = formPanel.getComponents();
                        for (Component comp : components) {
                            if (comp instanceof JComboBox<?> combo) {
                                boolean newCorrectAnswer = combo.getSelectedIndex() == 0; // 0 = Vrai, 1 = Faux
                                yesno.setCorrectAnswer(newCorrectAnswer);
                                break;
                            }
                        }
                    }
                    default -> {
                        // Pour les questions ouvertes, seuls titre et points sont modifiables
                    }
                }

                // Update the question in the repository
                if (questionController.updateQuestion(question)) {
                    loadQuestions();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "Question modifiée avec succès", "Succès", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog, "Erreur lors de la sauvegarde de la question", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void deleteSelectedQuestion() {
        String questionId = getSelectedQuestionId();
        if (questionId == null) return;

        int confirm = JOptionPane.showConfirmDialog(this, "Êtes-vous sûr de vouloir supprimer cette question du quiz ?", "Confirmation", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (quizController.removeQuestionFromCurrentQuiz(questionId)) {
                // loadQuiz(currentQuiz.getId()); // Recharger complètement les données
                loadQuestions();
                JOptionPane.showMessageDialog(this, "Question supprimée du quiz.", "Succès", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "La suppression a échoué.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void moveQuestion(boolean moveUp) {
        String questionId = getSelectedQuestionId();
        if (questionId == null) return;

        int selectedRow = questionsTable.getSelectedRow();

        if (quizController.moveQuestion(questionId, moveUp)) {
            loadQuestions();
            int newSelection = moveUp ? selectedRow - 1 : selectedRow + 1;
            if (newSelection >= 0 && newSelection < tableModel.getRowCount()) {
                questionsTable.setRowSelectionInterval(newSelection, newSelection);
            }
        }
    }

    private void moveQuestionUp() {
        moveQuestion(true);
    }

    private void moveQuestionDown() {
        moveQuestion(false);
    }

    private void showStatistics() {
        if (currentQuiz != null) {
            JOptionPane.showMessageDialog(this,
                "Les statistiques pour ce quiz seront bientôt disponibles.\n" +
                "Cette fonctionnalité est en cours de développement.",
                "Statistiques - Bientôt disponible",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
