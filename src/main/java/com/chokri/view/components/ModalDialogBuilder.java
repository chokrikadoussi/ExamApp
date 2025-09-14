package com.chokri.view.components;

import com.chokri.view.common.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder pour créer facilement des dialogues modaux cohérents.
 * Simplifie la création de dialogues avec formulaire + boutons actions.
 */
public class ModalDialogBuilder {

    private final Component parent;
    private String title = "Dialogue";
    private boolean modal = true;
    private int width = 400;
    private int height = 300;
    private boolean resizable = true;

    private final List<DialogButton> buttons = new ArrayList<>();
    private JComponent contentComponent;
    private JPanel formPanel;
    private GridBagConstraints currentGbc;
    private int currentRow = 0;

    /**
     * Configuration d'un bouton du dialogue
     */
    public static class DialogButton {
        public final String text;
        public final ActionListener action;
        public final ButtonStyle style;

        public enum ButtonStyle {
            PRIMARY, SECONDARY, SUCCESS, DANGER, WARNING
        }

        public DialogButton(String text, ActionListener action) {
            this(text, action, ButtonStyle.PRIMARY);
        }

        public DialogButton(String text, ActionListener action, ButtonStyle style) {
            this.text = text;
            this.action = action;
            this.style = style;
        }
    }

    public ModalDialogBuilder(Component parent) {
        this.parent = parent;
        initializeFormPanel();
    }

    private void initializeFormPanel() {
        formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UITheme.SECONDARY_COLOR);

        currentGbc = new GridBagConstraints();
        currentGbc.insets = new Insets(5, 5, 5, 5);
        currentGbc.fill = GridBagConstraints.HORIZONTAL;
        currentGbc.anchor = GridBagConstraints.WEST;
    }

    // Configuration du dialogue
    public ModalDialogBuilder title(String title) {
        this.title = title;
        return this;
    }

    public ModalDialogBuilder size(int width, int height) {
        this.width = width;
        this.height = height;
        return this;
    }

    public ModalDialogBuilder modal(boolean modal) {
        this.modal = modal;
        return this;
    }

    public ModalDialogBuilder resizable(boolean resizable) {
        this.resizable = resizable;
        return this;
    }

    // Méthodes pour ajouter du contenu au formulaire
    public ModalDialogBuilder addFormField(String labelText, JComponent field) {
        currentGbc.gridx = 0;
        currentGbc.gridy = currentRow;
        currentGbc.gridwidth = 1;
        currentGbc.weightx = 0;

        JLabel label = new JLabel(labelText + ":");
        UITheme.setupLabel(label);
        formPanel.add(label, currentGbc);

        currentGbc.gridx = 1;
        currentGbc.weightx = 1;
        formPanel.add(field, currentGbc);

        currentRow++;
        return this;
    }

    public ModalDialogBuilder addTextField(String labelText, String initialValue) {
        JTextField textField = new JTextField(initialValue != null ? initialValue : "", 20);
        UITheme.setupTextField(textField);
        return addFormField(labelText, textField);
    }

    public ModalDialogBuilder addSpinner(String labelText, SpinnerModel model) {
        JSpinner spinner = new JSpinner(model);
        spinner.setFont(UITheme.LABEL_FONT);
        return addFormField(labelText, spinner);
    }

    public ModalDialogBuilder addComboBox(String labelText, String[] options) {
        JComboBox<String> comboBox = new JComboBox<>(options);
        comboBox.setFont(UITheme.LABEL_FONT);
        return addFormField(labelText, comboBox);
    }

    public ModalDialogBuilder addFullWidthComponent(JComponent component) {
        currentGbc.gridx = 0;
        currentGbc.gridy = currentRow;
        currentGbc.gridwidth = 2;
        currentGbc.weightx = 1;
        formPanel.add(component, currentGbc);
        currentRow++;
        return this;
    }

    public ModalDialogBuilder addCustomContent(JComponent content) {
        this.contentComponent = content;
        return this;
    }

    // Méthodes pour ajouter des boutons
    public ModalDialogBuilder addButton(String text, ActionListener action) {
        buttons.add(new DialogButton(text, action));
        return this;
    }

    public ModalDialogBuilder addButton(String text, ActionListener action, DialogButton.ButtonStyle style) {
        buttons.add(new DialogButton(text, action, style));
        return this;
    }

    public ModalDialogBuilder addCancelButton(ActionListener action) {
        return addButton("Annuler", action, DialogButton.ButtonStyle.SECONDARY);
    }

    public ModalDialogBuilder addSaveButton(ActionListener action) {
        return addButton("Enregistrer", action, DialogButton.ButtonStyle.SUCCESS);
    }

    public ModalDialogBuilder addDeleteButton(ActionListener action) {
        return addButton("Supprimer", action, DialogButton.ButtonStyle.DANGER);
    }

    public ModalDialogBuilder addOkButton(ActionListener action) {
        return addButton("OK", action, DialogButton.ButtonStyle.PRIMARY);
    }

    // Méthodes de convenance pour dialogues standard
    public ModalDialogBuilder standardCancelSave(ActionListener cancelAction, ActionListener saveAction) {
        return addCancelButton(cancelAction).addSaveButton(saveAction);
    }

    public ModalDialogBuilder standardOkCancel(ActionListener okAction, ActionListener cancelAction) {
        return addOkButton(okAction).addCancelButton(cancelAction);
    }

    /**
     * Construit et affiche le dialogue
     */
    public JDialog build() {
        Frame parentFrame = findParentFrame(parent);
        JDialog dialog = new JDialog(parentFrame, title, modal);

        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setBackground(UITheme.SECONDARY_COLOR);
        dialog.setSize(width, height);
        dialog.setResizable(resizable);

        // Contenu principal
        JComponent mainContent = contentComponent != null ? contentComponent : formPanel;
        dialog.add(mainContent, BorderLayout.CENTER);

        // Panel de boutons
        if (!buttons.isEmpty()) {
            JPanel buttonPanel = createButtonPanel(dialog);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
        }

        // Positionnement et affichage
        dialog.setLocationRelativeTo(parent);
        dialog.pack();

        return dialog;
    }

    /**
     * Construit et affiche le dialogue de manière modale
     */
    public JDialog showModal() {
        JDialog dialog = build();
        dialog.setVisible(true);
        return dialog;
    }

    private JPanel createButtonPanel(JDialog dialog) {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(UITheme.SECONDARY_COLOR);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        for (DialogButton buttonConfig : buttons) {
            JButton button = new JButton(buttonConfig.text);

            // Application du style
            switch (buttonConfig.style) {
                case PRIMARY -> UITheme.setupButton(button);
                case SECONDARY -> UITheme.setupSecondaryButton(button);
                case SUCCESS -> UITheme.setupSuccessButton(button);
                case DANGER -> UITheme.setupDangerButton(button);
                case WARNING -> UITheme.setupWarningButton(button);
            }

            // Action qui ferme le dialogue après l'exécution
            button.addActionListener(e -> {
                if (buttonConfig.action != null) {
                    buttonConfig.action.actionPerformed(e);
                }
                // Note: Le dialogue peut être fermé manuellement dans l'action si nécessaire
            });

            buttonPanel.add(button);
        }

        return buttonPanel;
    }

    private Frame findParentFrame(Component parent) {
        if (parent instanceof Frame) {
            return (Frame) parent;
        }
        if (parent != null) {
            return (Frame) SwingUtilities.getWindowAncestor(parent);
        }
        return null;
    }

    /**
     * Méthodes utilitaires statiques pour dialogues courants
     */

    public static void showInfo(Component parent, String title, String message) {
        new ModalDialogBuilder(parent)
            .title(title)
            .size(300, 150)
            .addFullWidthComponent(new JLabel("<html><div style='text-align: center;'>" + message + "</div></html>"))
            .addOkButton(e -> SwingUtilities.getWindowAncestor((Component) e.getSource()).dispose())
            .showModal();
    }

    public static void showError(Component parent, String title, String message) {
        JLabel errorLabel = new JLabel("<html><div style='text-align: center; color: red;'>" + message + "</div></html>");
        new ModalDialogBuilder(parent)
            .title(title)
            .size(350, 150)
            .addFullWidthComponent(errorLabel)
            .addOkButton(e -> SwingUtilities.getWindowAncestor((Component) e.getSource()).dispose())
            .showModal();
    }

    public static boolean showConfirm(Component parent, String title, String message) {
        final boolean[] result = {false};

        new ModalDialogBuilder(parent)
            .title(title)
            .size(350, 150)
            .addFullWidthComponent(new JLabel("<html><div style='text-align: center;'>" + message + "</div></html>"))
            .addButton("Oui", e -> {
                result[0] = true;
                SwingUtilities.getWindowAncestor((Component) e.getSource()).dispose();
            }, DialogButton.ButtonStyle.SUCCESS)
            .addButton("Non", e -> SwingUtilities.getWindowAncestor((Component) e.getSource()).dispose(), DialogButton.ButtonStyle.SECONDARY)
            .showModal();

        return result[0];
    }
}