package com.chokri.view.common;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class UITheme {
    // Palette harmonisée - Bleu moderne professionnel
    public static final Color PRIMARY_COLOR = new Color(37, 99, 235);        // Bleu principal moderne
    public static final Color SECONDARY_COLOR = new Color(248, 250, 252);    // Gris très clair
    public static final Color TEXT_COLOR = new Color(30, 41, 59);            // Gris anthracite
    public static final Color ACCENT_COLOR = new Color(239, 68, 68);         // Rouge moderne
    public static final Color BACKGROUND_COLOR = new Color(255, 255, 255);   // Blanc pur
    public static final Color CARD_COLOR = new Color(251, 252, 254);         // Blanc nuancé

    // Couleurs étendues - Palette cohérente
    public static final Color SUCCESS_COLOR = new Color(34, 197, 94);        // Vert moderne
    public static final Color WARNING_COLOR = new Color(245, 158, 11);       // Ambre
    public static final Color DANGER_COLOR = new Color(239, 68, 68);         // Rouge cohérent
    public static final Color INFO_COLOR = new Color(59, 130, 246);          // Bleu info

    // Couleurs de survol harmonisées
    public static final Color PRIMARY_HOVER = new Color(29, 78, 216);        // Bleu hover
    public static final Color SUCCESS_HOVER = new Color(22, 163, 74);        // Vert hover
    public static final Color DANGER_HOVER = new Color(220, 38, 38);         // Rouge hover

    // Couleurs spécialisées pour navigation
    public static final Color NAV_ACTIVE = new Color(99, 102, 241);          // Indigo pour navigation active
    public static final Color NAV_HOVER = new Color(224, 242, 254);          // Bleu clair hover navigation

    // Typographie harmonisée
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 16);

    // Système d'espacement cohérent (échelle 4px)
    public static final int SP_XS = 4;   // Extra small
    public static final int SP_SM = 8;   // Small
    public static final int SP_MD = 12;  // Medium
    public static final int SP_LG = 16;  // Large
    public static final int SP_XL = 24;  // Extra large
    public static final int SP_2XL = 32; // 2X large

    // Dimensions
    public static final int WINDOW_WIDTH = 800;
    public static final int WINDOW_HEIGHT = 600;
    public static final Insets PADDING = new Insets(5, 5, 5, 5);
    public static final int TEXT_FIELD_SIZE = 20;

    // Méthodes utilitaires pour appliquer les styles
    public static void setupTitle(JLabel label) {
        label.setFont(TITLE_FONT);
        label.setForeground(PRIMARY_COLOR);
    }

    public static void setupHeader(JLabel label) {
        label.setFont(HEADER_FONT);
        label.setForeground(TEXT_COLOR);
    }

    public static void setupLabel(JLabel label) {
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_COLOR);
    }

    public static void setupButton(JButton button) {
        button.setFont(BUTTON_FONT);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setMargin(new Insets(8, 16, 8, 16));
    }

    public static void setupTextField(JTextField textField) {
        textField.setFont(LABEL_FONT);
        textField.setColumns(TEXT_FIELD_SIZE);
    }

    public static void setupPanel(JPanel panel) {
        panel.setBackground(SECONDARY_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(SP_MD, SP_MD, SP_MD, SP_MD));
    }

    public static void setupCardPanel(JPanel panel) {
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            BorderFactory.createEmptyBorder(SP_LG, SP_LG, SP_LG, SP_LG)
        ));
    }

    public static GridBagConstraints createGridBagConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = PADDING;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    /**
     * Configure le style d'un tableau JTable
     * @param table Le tableau à configurer
     */
    public static void setupTable(JTable table) {
        // Configuration de l'en-tête
        JTableHeader header = table.getTableHeader();
        header.setBackground(PRIMARY_COLOR);
        header.setForeground(Color.WHITE);
        header.setFont(HEADER_FONT);

        // Configuration des cellules
        table.setFont(LABEL_FONT);
        table.setRowHeight(30);
        table.setGridColor(new Color(226, 232, 240)); // Grille harmonisée
        table.setSelectionBackground(new Color(219, 234, 254)); // Sélection cohérente
        table.setSelectionForeground(TEXT_COLOR);
        table.setCellSelectionEnabled(false);

        // Centrer le contenu des cellules
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Ajout d'une bordure
        table.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
    }

    // Boutons spécialisés avec couleurs contextuelles
    public static void setupSuccessButton(JButton button) {
        button.setFont(BUTTON_FONT);
        button.setBackground(SUCCESS_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setMargin(new Insets(8, 16, 8, 16));
    }

    public static void setupDangerButton(JButton button) {
        button.setFont(BUTTON_FONT);
        button.setBackground(DANGER_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setMargin(new Insets(8, 16, 8, 16));
    }

    public static void setupWarningButton(JButton button) {
        button.setFont(BUTTON_FONT);
        button.setBackground(WARNING_COLOR);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setMargin(new Insets(8, 16, 8, 16));
    }

    public static void setupSecondaryButton(JButton button) {
        button.setFont(BUTTON_FONT);
        button.setBackground(Color.WHITE);
        button.setForeground(TEXT_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        button.setOpaque(true);
    }

    // Espacement standard pour les composants
    public static final int STANDARD_SPACING = 10;
    public static final int LARGE_SPACING = 20;
    public static final int SMALL_SPACING = 5;

    // Méthodes utilitaires pour espacement
    public static JPanel createVerticalSpacer(int height) {
        JPanel spacer = new JPanel();
        spacer.setPreferredSize(new Dimension(0, height));
        spacer.setOpaque(false);
        return spacer;
    }

    public static JPanel createHorizontalSpacer(int width) {
        JPanel spacer = new JPanel();
        spacer.setPreferredSize(new Dimension(width, 0));
        spacer.setOpaque(false);
        return spacer;
    }

    // Configuration générale de la fenêtre
    public static void setupFrame(JFrame frame, String title) {
        frame.setTitle(title);
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH); // Plein écran
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(SECONDARY_COLOR);
    }

    /**
     * Crée un panel avec bordure et espacement standard
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        return panel;
    }

    /**
     *
     * @param c
     */
    public static void setupTextFieldIfApplicable(JComponent c) {
        if (c instanceof JTextField tf) {
            setupTextField(tf);
        } else if (c instanceof JTextArea ta) {
            // si tu as un setupTextArea, l’appeler ici
            // setupTextArea(ta);
        }
    }

}
