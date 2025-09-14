package com.chokri.view.common;

import com.chokri.view.components.ButtonPanelBuilder;
import com.chokri.view.components.HeaderPanel;
import com.chokri.view.components.MessageHelper;
import com.chokri.view.components.TableHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Socle commun pour toutes les vues Swing.
 * - Force l'application du thème via UITheme
 * - Fournit des helpers standard (header, boutons, formulaires, tables, scroll)
 * - Réduit le code répétitif et uniformise l'UI
 *
 * @since 2025-09-14
 * @author Chokri Kadoussi
 */
public abstract class BaseViewPanel extends JPanel {

    protected final JPanel content;     // zone centrale modulaire
    protected final JPanel headerZone;  // header (titre + back)
    protected final JPanel footerZone;  // zone d’actions (toolbar/boutons)

    protected BaseViewPanel() {
        super(new BorderLayout());
        UITheme.setupPanel(this);

        headerZone = new JPanel(new BorderLayout());
        UITheme.setupPanel(headerZone);

        content = new JPanel();
        content.setLayout(new GridBagLayout()); // défaut utile pour formulaires
        UITheme.setupPanel(content);

        footerZone = new JPanel(new BorderLayout());
        UITheme.setupPanel(footerZone);

        add(headerZone, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        add(footerZone, BorderLayout.SOUTH);
    }

    /** À implémenter par les sous-classes pour construire l'UI spécifique. */
    protected abstract void initUI();

    /* ------------------ Header ------------------ */

    protected HeaderPanel buildHeader(String title, Runnable onBack) {
        HeaderPanel hp;
        if (onBack != null) {
            hp = new HeaderPanel(title, "Retour", e -> onBack.run());
        } else {
            hp = new HeaderPanel(title, null, null); // Pas de bouton
        }
        headerZone.removeAll();
        headerZone.add(hp, BorderLayout.CENTER);
        headerZone.revalidate();
        headerZone.repaint();
        return hp;
    }

    /** Variante sans bouton retour pour les vues principales */
    protected HeaderPanel buildHeader(String title) {
        return buildHeader(title, null);
    }

    /* ------------------ Boutons stylés ------------------ */

    protected JButton primaryButton(String text, ActionListener al) {
        JButton b = new JButton(text);
        UITheme.setupButton(b);
        if (al != null) b.addActionListener(al);
        return b;
    }

    protected JButton secondaryButton(String text, ActionListener al) {
        JButton b = new JButton(text);
        UITheme.setupButton(b); // style unique géré par UITheme, pas de duplication ici
        if (al != null) b.addActionListener(al);
        return b;
    }

    protected JButton iconButton(String textOrSymbol, ActionListener al) {
        JButton b = new JButton(textOrSymbol);
        UITheme.setupButton(b);
        if (al != null) b.addActionListener(al);
        return b;
    }

    /* ------------------ Toolbars / Footer ------------------ */

    /** Construit une toolbar d’actions avec ButtonPanelBuilder et l’installe en bas. */
    protected JComponent buildFooterActions(ButtonPanelBuilder builder) {
        JComponent panel = builder.build();
        footerZone.removeAll();
        footerZone.add(panel, BorderLayout.CENTER);
        footerZone.revalidate();
        footerZone.repaint();
        return panel;
    }

    /* ------------------ Form helpers (GridBag) ------------------ */

    protected GridBagConstraints gb(int x, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = x; gbc.gridy = y;
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    /** Ajoute un label + composant alignés en 2 colonnes. */
    protected void addLabeledField(JPanel panel, int row, String label, JComponent field) {
        JLabel jl = new JLabel(label);
        UITheme.setupLabel(jl);
        UITheme.setupTextFieldIfApplicable(field);

        GridBagConstraints l = gb(0, row);
        l.weightx = 0;
        panel.add(jl, l);

        GridBagConstraints f = gb(1, row);
        f.weightx = 1;
        panel.add(field, f);
    }

    /** Ajout d’un titre de section (label stylé occupant 2 colonnes). */
    protected void addSectionTitle(JPanel panel, int row, String title) {
        JLabel jl = new JLabel(title);
        UITheme.setupLabel(jl);
        jl.setFont(jl.getFont().deriveFont(Font.BOLD, jl.getFont().getSize() + 1f));
        GridBagConstraints c = gb(0, row);
        c.gridwidth = 2;
        panel.add(jl, c);
    }

    /* ------------------ Tables & Scroll ------------------ */

    protected JTable buildTable(TableModel model) {
        JTable t = new JTable(model);
        UITheme.setupTable(t);
        return t;
    }

    protected JScrollPane scroll(JComponent inner) {
        JScrollPane sp = new JScrollPane(inner);
        sp.getViewport().setBackground(UITheme.BACKGROUND_COLOR);
        return sp;
    }

    /* ------------------ Dialogues standard ------------------ */

    protected void showInfo(String message) {
        MessageHelper.showInfo(this, message);
    }

    protected void showError(String message) {
        MessageHelper.showError(this, message);
    }

    protected boolean confirm(String title, String body) {
        return MessageHelper.showConfirm(this, title, body);
    }

    /* ------------------ Navigation Verticale (Dashboard Style) ------------------ */

    protected JPanel navigationZone;
    protected List<NavigationItem> navigationItems = new ArrayList<>();

    /**
     * Configuration d'élément de navigation
     */
    public static class NavigationItem {
        public final String text;
        public final Runnable action;
        public JButton button;
        public boolean isActive = false;

        public NavigationItem(String text, Runnable action) {
            this.text = text;
            this.action = action;
        }
    }

    /**
     * Active le mode navigation verticale (comme StudentView)
     * Remplace le layout BorderLayout standard par un layout avec menu à gauche
     */
    protected void enableVerticalNavigation(String navigationTitle) {
        // Supprimer l'ancien layout
        removeAll();

        // Nouveau layout avec navigation à gauche
        setLayout(new BorderLayout(10, 10));

        // Zone de navigation verticale
        navigationZone = new JPanel();
        navigationZone.setLayout(new BoxLayout(navigationZone, BoxLayout.Y_AXIS));
        navigationZone.setBackground(UITheme.SECONDARY_COLOR);
        navigationZone.setBorder(new EmptyBorder(15, 15, 15, 15));
        navigationZone.setPreferredSize(new Dimension(200, 0));

        // Titre de navigation
        if (navigationTitle != null) {
            JLabel navTitle = new JLabel(navigationTitle);
            UITheme.setupHeader(navTitle);
            navTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
            navigationZone.add(navTitle);
            navigationZone.add(Box.createVerticalStrut(20));
        }

        // Remontage avec navigation
        add(headerZone, BorderLayout.NORTH);
        add(navigationZone, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        add(footerZone, BorderLayout.SOUTH);

        revalidate();
        repaint();
    }

    /**
     * Ajoute un élément de navigation au menu vertical
     */
    protected NavigationItem addNavigationItem(String text, Runnable action) {
        NavigationItem item = new NavigationItem(text, action);
        item.button = createNavigationButton(text, e -> {
            // Exécuter l'action
            if (action != null) action.run();
            // Mettre à jour l'état actif
            updateNavigationButtons(item);
        });

        navigationItems.add(item);

        if (navigationZone != null) {
            navigationZone.add(item.button);
            navigationZone.add(Box.createVerticalStrut(10));
            navigationZone.revalidate();
        }

        return item;
    }

    /**
     * Crée un bouton de navigation standardisé
     */
    private JButton createNavigationButton(String text, ActionListener action) {
        JButton button = new JButton(text);
        UITheme.setupButton(button);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height));
        button.addActionListener(action);
        return button;
    }

    /**
     * Met à jour l'état visuel des boutons de navigation
     */
    protected void updateNavigationButtons(NavigationItem activeItem) {
        for (NavigationItem item : navigationItems) {
            item.isActive = (item == activeItem);
            if (item.button != null) {
                if (item.isActive) {
                    item.button.setBackground(UITheme.NAV_ACTIVE);
                    item.button.setForeground(Color.WHITE);
                } else {
                    // Style différent pour déconnexion
                    if ("Déconnexion".equals(item.text)) {
                        item.button.setBackground(UITheme.DANGER_COLOR);
                        item.button.setForeground(Color.WHITE);
                        item.button.setBorder(null);
                    } else {
                        item.button.setBackground(UITheme.CARD_COLOR);
                        item.button.setForeground(UITheme.TEXT_COLOR);
                        item.button.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
                    }
                }
            }
        }
    }

    /**
     * Marque un élément de navigation comme actif (par le texte)
     */
    protected void setActiveNavigationItem(String text) {
        navigationItems.stream()
                .filter(nav -> nav.text.equals(text))
                .findFirst().ifPresent(this::updateNavigationButtons);
    }

    /**
     * Configuration du contenu principal avec CardLayout pour navigation multi-vues
     */
    protected CardLayout contentCardLayout;
    protected JPanel contentCardPanel;

    /**
     * Active le mode CardLayout pour la navigation entre plusieurs vues
     */
    protected void enableCardLayout() {
        contentCardLayout = new CardLayout();
        contentCardPanel = new JPanel(contentCardLayout);
        UITheme.setupPanel(contentCardPanel);

        content.removeAll();
        content.setLayout(new BorderLayout());
        content.add(contentCardPanel, BorderLayout.CENTER);
        content.revalidate();
    }

    /**
     * Ajoute une vue au CardLayout
     */
    protected void addCardView(String name, JComponent view) {
        if (contentCardPanel != null) {
            contentCardPanel.add(view, name);
        }
    }

    /**
     * Affiche une vue spécifique du CardLayout
     */
    protected void showCardView(String name) {
        if (contentCardLayout != null) {
            contentCardLayout.show(contentCardPanel, name);
        }
    }

    /* ------------------ Utilitaires ------------------ */

    /** Sélecteur d'ID standard via TableHelper, centralise le message "rien sélectionné". */
    protected String selectedIdOrWarn(JTable table, String nounForMessage) {
        String id = TableHelper.getSelectedId(table);
        if (id == null) {
            MessageHelper.QuizMessages.showNoSelectionError(this, Objects.toString(nounForMessage, "élément"));
        }
        return id;
    }

    /* ------------------ Helpers spécialisés Teacher ------------------ */

    /**
     * Ajoute une section d'informations quiz (titre + durée) avec validation intégrée
     */
    protected QuizInfoHelper addQuizInfoSection(JPanel parent, int startRow, String currentTitle, int currentTimeLimit) {
        addSectionTitle(parent, startRow++, "Informations du Quiz");

        JTextField titleField = new JTextField(currentTitle != null ? currentTitle : "", 20);
        JSpinner timeSpinner = new JSpinner(new SpinnerNumberModel(currentTimeLimit > 0 ? currentTimeLimit : 30, 1, 300, 5));

        addLabeledField(parent, startRow++, "Titre :", titleField);
        addLabeledField(parent, startRow++, "Durée (minutes) :", timeSpinner);

        return new QuizInfoHelper(titleField, timeSpinner);
    }

    /**
     * Helper pour récupérer les valeurs d'un formulaire quiz avec validation
     */
    public static class QuizInfoHelper {
        private final JTextField titleField;
        private final JSpinner timeSpinner;

        public QuizInfoHelper(JTextField titleField, JSpinner timeSpinner) {
            this.titleField = titleField;
            this.timeSpinner = timeSpinner;
        }

        public String getTitle() {
            return titleField.getText().trim();
        }

        public int getTimeLimit() {
            return (Integer) timeSpinner.getValue();
        }

        public boolean validate(BaseViewPanel parent) {
            if (getTitle().isEmpty()) {
                parent.showError("Veuillez saisir un titre pour le quiz.");
                titleField.requestFocus();
                return false;
            }
            if (getTimeLimit() <= 0) {
                parent.showError("La durée doit être supérieure à 0.");
                timeSpinner.requestFocus();
                return false;
            }
            return true;
        }
    }

    /**
     * Ajoute une section de base pour question (titre + points + type)
     */
    protected QuestionBaseHelper addQuestionBaseSection(JPanel parent, int startRow, String currentTitle, int currentPoints) {
        addSectionTitle(parent, startRow++, "Question");

        JTextField titleField = new JTextField(currentTitle != null ? currentTitle : "", 30);
        JSpinner pointsSpinner = new JSpinner(new SpinnerNumberModel(currentPoints > 0 ? currentPoints : 1, 1, 100, 1));

        addLabeledField(parent, startRow++, "Titre de la question :", titleField);
        addLabeledField(parent, startRow++, "Points :", pointsSpinner);

        return new QuestionBaseHelper(titleField, pointsSpinner);
    }

    /**
     * Helper pour les champs de base d'une question
     */
    public static class QuestionBaseHelper {
        private final JTextField titleField;
        private final JSpinner pointsSpinner;

        public QuestionBaseHelper(JTextField titleField, JSpinner pointsSpinner) {
            this.titleField = titleField;
            this.pointsSpinner = pointsSpinner;
        }

        public String getTitle() {
            return titleField.getText().trim();
        }

        public int getPoints() {
            return (Integer) pointsSpinner.getValue();
        }

        public boolean validate(BaseViewPanel parent) {
            if (getTitle().isEmpty()) {
                parent.showError("Veuillez saisir un titre pour la question.");
                titleField.requestFocus();
                return false;
            }
            return true;
        }
    }

    /**
     * Ajoute une section de correction/notation (score + commentaire)
     */
    protected GradingHelper addGradingSection(JPanel parent, int startRow, double currentScore, String currentComment) {
        addSectionTitle(parent, startRow++, "Correction");

        JSpinner scoreSpinner = new JSpinner(new SpinnerNumberModel(currentScore, 0.0, 100.0, 0.5));
        JTextArea commentArea = new JTextArea(currentComment != null ? currentComment : "", 3, 30);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);

        addLabeledField(parent, startRow++, "Score (%) :", scoreSpinner);
        addLabeledField(parent, startRow++, "Commentaire :", new JScrollPane(commentArea));

        return new GradingHelper(scoreSpinner, commentArea);
    }

    /**
     * Helper pour la section de correction
     */
    public static class GradingHelper {
        private final JSpinner scoreSpinner;
        private final JTextArea commentArea;

        public GradingHelper(JSpinner scoreSpinner, JTextArea commentArea) {
            this.scoreSpinner = scoreSpinner;
            this.commentArea = commentArea;
        }

        public double getScore() {
            return ((Number) scoreSpinner.getValue()).doubleValue();
        }

        public String getComment() {
            return commentArea.getText().trim();
        }

        public boolean validate(BaseViewPanel parent) {
            double score = getScore();
            if (score < 0 || score > 100) {
                parent.showError("Le score doit être entre 0 et 100.");
                scoreSpinner.requestFocus();
                return false;
            }
            return true;
        }
    }
}
