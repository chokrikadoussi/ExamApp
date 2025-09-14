package com.chokri.view.components;

import com.chokri.view.common.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder pour créer facilement des panels de boutons cohérents.
 * Utilisé dans 63% des vues pour éviter la duplication de code.
 */
public class ButtonPanelBuilder {

    public enum Alignment {
        LEFT, CENTER, RIGHT
    }

    public enum ButtonStyle {
        PRIMARY, SECONDARY, SUCCESS, DANGER, WARNING
    }

    public static class ButtonConfig {
        public final String text;
        public final ActionListener action;
        public final ButtonStyle style;
        public final boolean enabled;

        public ButtonConfig(String text, ActionListener action) {
            this(text, action, ButtonStyle.PRIMARY, true);
        }

        public ButtonConfig(String text, ActionListener action, ButtonStyle style) {
            this(text, action, style, true);
        }

        public ButtonConfig(String text, ActionListener action, ButtonStyle style, boolean enabled) {
            this.text = text;
            this.action = action;
            this.style = style;
            this.enabled = enabled;
        }
    }

    private final List<ButtonConfig> buttons = new ArrayList<>();
    private Alignment alignment = Alignment.CENTER;
    private int horizontalSpacing = 20;
    private int verticalSpacing = 10;
    private Color backgroundColor = UITheme.SECONDARY_COLOR;
    private boolean addBorder = true;
    private int borderTop = 10, borderBottom = 10, borderLeft = 0, borderRight = 0;

    public ButtonPanelBuilder() {}

    // Configuration du panel
    public ButtonPanelBuilder alignment(Alignment alignment) {
        this.alignment = alignment;
        return this;
    }

    public ButtonPanelBuilder spacing(int horizontal, int vertical) {
        this.horizontalSpacing = horizontal;
        this.verticalSpacing = vertical;
        return this;
    }

    public ButtonPanelBuilder backgroundColor(Color color) {
        this.backgroundColor = color;
        return this;
    }

    public ButtonPanelBuilder noBorder() {
        this.addBorder = false;
        return this;
    }

    public ButtonPanelBuilder border(int top, int bottom, int left, int right) {
        this.borderTop = top;
        this.borderBottom = bottom;
        this.borderLeft = left;
        this.borderRight = right;
        this.addBorder = true;
        return this;
    }

    // Méthodes pour ajouter des boutons
    public ButtonPanelBuilder addButton(String text, ActionListener action) {
        buttons.add(new ButtonConfig(text, action));
        return this;
    }

    public ButtonPanelBuilder addButton(String text, ActionListener action, ButtonStyle style) {
        buttons.add(new ButtonConfig(text, action, style));
        return this;
    }

    public ButtonPanelBuilder addButton(String text, ActionListener action, ButtonStyle style, boolean enabled) {
        buttons.add(new ButtonConfig(text, action, style, enabled));
        return this;
    }

    // Boutons prédéfinis courants
    public ButtonPanelBuilder addCreateButton(ActionListener action) {
        return addButton("Créer", action, ButtonStyle.SUCCESS);
    }

    public ButtonPanelBuilder addEditButton(ActionListener action) {
        return addButton("Modifier", action, ButtonStyle.PRIMARY);
    }

    public ButtonPanelBuilder addDeleteButton(ActionListener action) {
        return addButton("Supprimer", action, ButtonStyle.DANGER);
    }

    public ButtonPanelBuilder addViewButton(ActionListener action) {
        return addButton("Voir", action, ButtonStyle.SECONDARY);
    }

    public ButtonPanelBuilder addSaveButton(ActionListener action) {
        return addButton("Enregistrer", action, ButtonStyle.SUCCESS);
    }

    public ButtonPanelBuilder addCancelButton(ActionListener action) {
        return addButton("Annuler", action, ButtonStyle.SECONDARY);
    }

    public ButtonPanelBuilder addBackButton(ActionListener action) {
        return addButton("Retour", action, ButtonStyle.SECONDARY);
    }

    public ButtonPanelBuilder addRefreshButton(ActionListener action) {
        return addButton("Actualiser", action, ButtonStyle.PRIMARY);
    }

    // Combinaisons courantes
    public ButtonPanelBuilder addCrudButtons(ActionListener createAction, ActionListener editAction,
                                           ActionListener deleteAction, ActionListener viewAction) {
        if (createAction != null) addCreateButton(createAction);
        if (viewAction != null) addViewButton(viewAction);
        if (editAction != null) addEditButton(editAction);
        if (deleteAction != null) addDeleteButton(deleteAction);
        return this;
    }

    public ButtonPanelBuilder addSaveCancelButtons(ActionListener saveAction, ActionListener cancelAction) {
        if (cancelAction != null) addCancelButton(cancelAction);
        if (saveAction != null) addSaveButton(saveAction);
        return this;
    }

    /**
     * Construit le panel de boutons
     */
    public JPanel build() {
        int flowLayoutAlignment = switch (alignment) {
            case LEFT -> FlowLayout.LEFT;
            case RIGHT -> FlowLayout.RIGHT;
            case CENTER -> FlowLayout.CENTER;
        };

        JPanel panel = new JPanel(new FlowLayout(flowLayoutAlignment, horizontalSpacing, verticalSpacing));
        panel.setBackground(backgroundColor);

        if (addBorder) {
            panel.setBorder(BorderFactory.createEmptyBorder(borderTop, borderLeft, borderBottom, borderRight));
        }

        // Création des boutons
        for (ButtonConfig config : buttons) {
            JButton button = new JButton(config.text);
            button.setEnabled(config.enabled);

            // Application du style
            switch (config.style) {
                case PRIMARY -> UITheme.setupButton(button);
                case SECONDARY -> UITheme.setupSecondaryButton(button);
                case SUCCESS -> UITheme.setupSuccessButton(button);
                case DANGER -> UITheme.setupDangerButton(button);
                case WARNING -> UITheme.setupWarningButton(button);
            }

            if (config.action != null) {
                button.addActionListener(config.action);
            }

            panel.add(button);
        }

        return panel;
    }

    /**
     * Méthodes utilitaires statiques pour cas courants
     */

    public static JPanel createCrudPanel(ActionListener createAction, ActionListener editAction,
                                       ActionListener deleteAction, ActionListener viewAction) {
        return new ButtonPanelBuilder()
            .alignment(Alignment.CENTER)
            .addCrudButtons(createAction, editAction, deleteAction, viewAction)
            .build();
    }

    public static JPanel createSaveCancelPanel(ActionListener saveAction, ActionListener cancelAction) {
        return new ButtonPanelBuilder()
            .alignment(Alignment.RIGHT)
            .addSaveCancelButtons(saveAction, cancelAction)
            .build();
    }

    public static JPanel createNavigationPanel(ActionListener backAction, ActionListener... additionalActions) {
        ButtonPanelBuilder builder = new ButtonPanelBuilder()
            .alignment(Alignment.LEFT)
            .addBackButton(backAction);

        for (ActionListener action : additionalActions) {
            builder.addButton("Action", action); // Peut être personnalisé
        }

        return builder.build();
    }

    /**
     * Crée un panel de boutons simple avec boutons standards
     */
    public static JPanel createSimplePanel(Alignment alignment, String... buttonTexts) {
        ButtonPanelBuilder builder = new ButtonPanelBuilder().alignment(alignment);

        for (String text : buttonTexts) {
            builder.addButton(text, e -> {
                // Action par défaut vide - doit être personnalisée
                System.out.println("Bouton cliqué: " + text);
            });
        }

        return builder.build();
    }
}