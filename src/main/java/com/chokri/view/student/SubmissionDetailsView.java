package com.chokri.view.student;

import com.chokri.controller.SubmissionController;
import com.chokri.model.question.Question;
import com.chokri.model.quiz.Quiz;
import com.chokri.model.submission.Submission;
import com.chokri.model.question.QuestionQCM;
import com.chokri.model.question.QuestionYesNo;
import com.chokri.view.HomeView;
import com.chokri.view.common.BaseViewPanel;
import com.chokri.view.components.ButtonPanelBuilder;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SubmissionDetailsView extends BaseViewPanel {
    private final HomeView homeView;
    private final Submission submission;
    private final Quiz quiz;
    private final SubmissionController submissionController;
    private final Runnable onBack;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final String userId;

    public SubmissionDetailsView(HomeView homeView, SubmissionController submissionController, Quiz quiz, Submission submission) {
        this(homeView, submissionController, quiz, submission, null);
    }

    public SubmissionDetailsView(HomeView homeView, SubmissionController submissionController, Quiz quiz, Submission submission, Runnable onBack) {
        super();
        this.homeView = homeView;
        this.submissionController = submissionController;
        this.quiz = quiz;
        this.submission = submission;
        this.onBack = onBack;
        this.userId = submission.getStudentId();
        initUI();
    }

    @Override
    protected void initUI() {
        // 1. Header avec retour intelligent
        String headerTitle = "Détails - " + quiz.getTitle();
        buildHeader(headerTitle, this::handleBack);

        // 2. Layout principal: info à gauche, détails à droite
        content.setLayout(new BorderLayout(20, 0));

        // 3. Panel info soumission (gauche)
        JPanel infoPanel = createSubmissionInfoPanel();
        content.add(infoPanel, BorderLayout.WEST);

        // 4. Panel réponses détaillées (centre)
        JScrollPane answersScroll = createAnswersPanel();
        content.add(answersScroll, BorderLayout.CENTER);

        // 5. Actions footer
        buildFooterActions(new ButtonPanelBuilder()
            .alignment(ButtonPanelBuilder.Alignment.RIGHT)
            .addButton("Fermer", e -> handleBack(), ButtonPanelBuilder.ButtonStyle.SECONDARY)
        );
    }

    private void handleBack() {
        if (onBack != null) {
            onBack.run();
        } else {
            homeView.showView("STUDENT");
        }
    }

    private JPanel createSubmissionInfoPanel() {
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setPreferredSize(new Dimension(300, 0));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 20));

        // Stats principales
        addSectionTitle(infoPanel, 0, "Résumé");

        JPanel statsGrid = new JPanel(new GridLayout(4, 1, 0, 8));

        addStatLine(statsGrid, "Score", String.format("%.1f%%", submission.getScore()));
        addStatLine(statsGrid, "Temps", submission.getTimeSpentMinutes() + " min");
        addStatLine(statsGrid, "Statut", submission.getStatus().toString());
        addStatLine(statsGrid, "Date", submission.getSubmissionTime().format(DATE_FORMATTER));

        infoPanel.add(statsGrid);
        infoPanel.add(Box.createVerticalStrut(20));

        // Infos quiz
        addSectionTitle(infoPanel, 0, "Quiz");

        JPanel quizGrid = new JPanel(new GridLayout(2, 1, 0, 8));
        addStatLine(quizGrid, "Titre", quiz.getTitle());
        addStatLine(quizGrid, "Questions", quiz.getQuestionIds().size() + " question(s)");

        infoPanel.add(quizGrid);
        infoPanel.add(Box.createVerticalGlue());

        return infoPanel;
    }

    private void addStatLine(JPanel parent, String label, String value) {
        JPanel line = new JPanel(new BorderLayout(10, 0));

        JLabel labelComp = new JLabel(label + ":");
        labelComp.setFont(labelComp.getFont().deriveFont(Font.BOLD, 12f));

        JLabel valueComp = new JLabel(value);
        valueComp.setFont(valueComp.getFont().deriveFont(14f));

        line.add(labelComp, BorderLayout.WEST);
        line.add(valueComp, BorderLayout.EAST);

        parent.add(line);
    }

    private JScrollPane createAnswersPanel() {
        JPanel answersPanel = new JPanel();
        answersPanel.setLayout(new BoxLayout(answersPanel, BoxLayout.Y_AXIS));
        answersPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 0));

        // Titre section réponses
        JLabel answersTitle = new JLabel("Réponses détaillées");
        answersTitle.setFont(answersTitle.getFont().deriveFont(Font.BOLD, 16f));
        answersTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        answersPanel.add(answersTitle);
        answersPanel.add(Box.createVerticalStrut(15));

        // Questions et réponses
        List<Question> questions = submissionController.getQuestionsForQuiz(quiz);

        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            String userAnswer = submission.getAnswers(submissionController.getDataStore()).get(question.getId());

            JPanel questionCard = createQuestionCard(question, userAnswer, i + 1);
            answersPanel.add(questionCard);
            answersPanel.add(Box.createVerticalStrut(15));
        }

        return scroll(answersPanel);
    }

    private JPanel createQuestionCard(Question question, String userAnswer, int questionNum) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(),
            "Question " + questionNum + " (" + question.getPoints() + " pts)",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font(Font.SANS_SERIF, Font.BOLD, 12)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Titre question
        JLabel questionText = new JLabel("<html><div style='width:500px'>" + question.getTitle() + "</div></html>");
        questionText.setFont(questionText.getFont().deriveFont(Font.PLAIN, 13f));
        questionText.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(questionText);
        card.add(Box.createVerticalStrut(8));

        // Options pour QCM
        if (question instanceof QuestionQCM qcm) {
            for (int j = 0; j < qcm.getOptions().size(); j++) {
                boolean isUserChoice = userAnswer != null && userAnswer.contains(String.valueOf(j));
                boolean isCorrect = qcm.getCorrectOptionIndices().contains(j);

                JLabel optionLabel = new JLabel("   " + getOptionIcon(isUserChoice, isCorrect) + " " + qcm.getOptions().get(j));
                optionLabel.setFont(optionLabel.getFont().deriveFont(12f));

                if (isCorrect) optionLabel.setForeground(new Color(0, 120, 0));
                else if (isUserChoice) optionLabel.setForeground(new Color(200, 0, 0));

                card.add(optionLabel);
            }
        } else {
            // Réponse utilisateur
            JLabel answerLabel = new JLabel("Votre réponse: " + (userAnswer != null ? userAnswer : "(Pas de réponse)"));
            answerLabel.setFont(answerLabel.getFont().deriveFont(Font.ITALIC, 12f));
            card.add(answerLabel);
        }

        return card;
    }

    private String getOptionIcon(boolean isUserChoice, boolean isCorrect) {
        if (isCorrect && isUserChoice) return "[✓]"; // Correct et choisi
        if (isCorrect) return "✓"; // Correct mais pas choisi
        if (isUserChoice) return "[X]"; // Choisi mais incorrect
        return "○"; // Ni choisi ni correct
    }
}