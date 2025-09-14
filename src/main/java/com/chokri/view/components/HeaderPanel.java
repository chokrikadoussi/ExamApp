package com.chokri.view.components;

import com.chokri.view.common.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Composant réutilisable pour créer des headers avec titre et bouton de retour.
 * Utilisé dans la majorité des vues (13/16) pour éviter la duplication de code.
 */
public class HeaderPanel extends JPanel {

    private final JLabel titleLabel;
    private final JButton backButton;

    /**
     * Crée un header avec titre et bouton deconnexion
     * @param title Le titre à afficher
     * @param backAction L'action à exécuter lors du clic sur "Déconnexion"
     */
    public HeaderPanel(String title, ActionListener backAction) {
        this(title, "Déconnexion", backAction);
    }

    /**
     * Crée un header avec titre et bouton personnalisé (optionnel)
     * @param title Le titre à afficher
     * @param backButtonText Le texte du bouton de retour (null = pas de bouton)
     * @param backAction L'action à exécuter lors du clic sur le bouton
     */
    public HeaderPanel(String title, String backButtonText, ActionListener backAction) {
        setLayout(new BorderLayout());
        setBackground(UITheme.SECONDARY_COLOR);

        // Bouton retour à gauche (seulement si spécifié)
        if (backButtonText != null) {
            backButton = new JButton(backButtonText);
            UITheme.setupButton(backButton);
            if (backAction != null) {
                backButton.addActionListener(backAction);
            }
            add(backButton, BorderLayout.WEST);

            // Pour compenser le bouton à gauche, on ajoute un panel invisible à droite
            JPanel spacerPanel = new JPanel();
            spacerPanel.setOpaque(false);
            spacerPanel.setPreferredSize(backButton.getPreferredSize());
            add(spacerPanel, BorderLayout.EAST);
        } else {
            backButton = null;
        }

        // Titre centré
        titleLabel = new JLabel(title, SwingConstants.CENTER);
        UITheme.setupTitle(titleLabel);
        add(titleLabel, BorderLayout.CENTER);
    }

    /**
     * Crée un header avec seulement un titre (sans bouton retour)
     * @param title Le titre à afficher
     */
    public HeaderPanel(String title) {
        this(title, null, null);
    }

    /**
     * Met à jour le titre du header
     * @param newTitle Le nouveau titre
     */
    public void setTitle(String newTitle) {
        titleLabel.setText(newTitle);
    }

    /**
     * Met à jour le texte du bouton de retour
     * @param newText Le nouveau texte du bouton
     */
    public void setBackButtonText(String newText) {
        if (backButton != null) {
            backButton.setText(newText);
        }
    }

    /**
     * Active ou désactive le bouton de retour
     * @param enabled true pour activer, false pour désactiver
     */
    public void setBackButtonEnabled(boolean enabled) {
        if (backButton != null) {
            backButton.setEnabled(enabled);
        }
    }

    /**
     * Masque ou affiche le bouton de retour
     * @param visible true pour afficher, false pour masquer
     */
    public void setBackButtonVisible(boolean visible) {
        if (backButton != null) {
            backButton.setVisible(visible);
        }
    }

    /**
     * Ajoute un composant supplémentaire à droite du header
     * @param component Le composant à ajouter (ex: bouton d'aide, icône, etc.)
     */
    public void addRightComponent(JComponent component) {
        // Retirer le spacer s'il existe avant d'ajouter le composant réel
        Component eastComponent = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.EAST);
        if (eastComponent != null) {
            remove(eastComponent);
        }
        add(component, BorderLayout.EAST);
        revalidate();
        repaint();
    }

    /**
     * Récupère le bouton de retour pour personnalisation avancée
     * @return Le bouton de retour ou null si pas de bouton
     */
    public JButton getBackButton() {
        return backButton;
    }

    /**
     * Récupère le label du titre pour personnalisation avancée
     * @return Le label du titre
     */
    public JLabel getTitleLabel() {
        return titleLabel;
    }
}