package com.chokri.view.components;

import com.chokri.view.common.UITheme;

import javax.swing.*;
import java.awt.*;

/**
 * Classe utilitaire pour afficher des messages utilisateur cohérents.
 * Centralise tous les types de messages (succès, erreur, information, confirmation).
 * Utilisé dans 50% des vues (8/16) pour éviter la duplication de JOptionPane.
 */
public class MessageHelper {

    // Types de messages avec icônes et couleurs cohérentes
    public enum MessageType {
        SUCCESS("Succès", JOptionPane.INFORMATION_MESSAGE, UITheme.SUCCESS_COLOR),
        ERROR("Erreur", JOptionPane.ERROR_MESSAGE, UITheme.DANGER_COLOR),
        WARNING("Attention", JOptionPane.WARNING_MESSAGE, UITheme.WARNING_COLOR),
        INFO("Information", JOptionPane.INFORMATION_MESSAGE, UITheme.INFO_COLOR),
        QUESTION("Question", JOptionPane.QUESTION_MESSAGE, UITheme.PRIMARY_COLOR);

        public final String defaultTitle;
        public final int jOptionPaneType;
        public final Color color;

        MessageType(String defaultTitle, int jOptionPaneType, Color color) {
            this.defaultTitle = defaultTitle;
            this.jOptionPaneType = jOptionPaneType;
            this.color = color;
        }
    }

    /**
     * Affiche un message de succès
     */
    public static void showSuccess(Component parent, String message) {
        showSuccess(parent, MessageType.SUCCESS.defaultTitle, message);
    }

    public static void showSuccess(Component parent, String title, String message) {
        showMessage(parent, title, message, MessageType.SUCCESS);
    }

    /**
     * Affiche un message d'erreur
     */
    public static void showError(Component parent, String message) {
        showError(parent, MessageType.ERROR.defaultTitle, message);
    }

    public static void showError(Component parent, String title, String message) {
        showMessage(parent, title, message, MessageType.ERROR);
    }

    public static void showError(Component parent, Exception e) {
        showError(parent, "Une erreur est survenue", e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
    }

    /**
     * Affiche un message d'avertissement
     */
    public static void showWarning(Component parent, String message) {
        showWarning(parent, MessageType.WARNING.defaultTitle, message);
    }

    public static void showWarning(Component parent, String title, String message) {
        showMessage(parent, title, message, MessageType.WARNING);
    }

    /**
     * Affiche un message d'information
     */
    public static void showInfo(Component parent, String message) {
        showInfo(parent, MessageType.INFO.defaultTitle, message);
    }

    public static void showInfo(Component parent, String title, String message) {
        showMessage(parent, title, message, MessageType.INFO);
    }

    /**
     * Méthode générique pour afficher un message
     */
    private static void showMessage(Component parent, String title, String message, MessageType type) {
        // Formatage HTML pour un meilleur rendu
        String formattedMessage = formatMessageHtml(message, type);

        JOptionPane.showMessageDialog(
            parent,
            formattedMessage,
            title,
            type.jOptionPaneType
        );
    }

    /**
     * Affiche une confirmation Oui/Non
     */
    public static boolean showConfirm(Component parent, String message) {
        return showConfirm(parent, "Confirmation", message);
    }

    public static boolean showConfirm(Component parent, String title, String message) {
        String formattedMessage = formatMessageHtml(message, MessageType.QUESTION);

        int result = JOptionPane.showConfirmDialog(
            parent,
            formattedMessage,
            title,
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        return result == JOptionPane.YES_OPTION;
    }

    /**
     * Affiche une confirmation avec options personnalisées
     */
    public static int showCustomConfirm(Component parent, String title, String message, String... options) {
        String formattedMessage = formatMessageHtml(message, MessageType.QUESTION);

        return JOptionPane.showOptionDialog(
            parent,
            formattedMessage,
            title,
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );
    }

    /**
     * Affiche une confirmation de suppression spécialisée
     */
    public static boolean showDeleteConfirm(Component parent, String itemName) {
        return showDeleteConfirm(parent, "Confirmer la suppression", itemName);
    }

    public static boolean showDeleteConfirm(Component parent, String title, String itemName) {
        String message = "Êtes-vous sûr de vouloir supprimer '" + itemName + "' ?\n\nCette action est irréversible.";

        String formattedMessage = "<html><div style='text-align: center; color: #d32f2f; font-weight: bold;'>" +
            message.replace("\n", "<br>") + "</div></html>";

        int result = JOptionPane.showConfirmDialog(
            parent,
            formattedMessage,
            title,
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        return result == JOptionPane.YES_OPTION;
    }

    /**
     * Affiche un dialogue de saisie
     */
    public static String showInput(Component parent, String message) {
        return showInput(parent, "Saisie", message, "");
    }

    public static String showInput(Component parent, String title, String message, String initialValue) {
        return JOptionPane.showInputDialog(
            parent,
            formatMessageHtml(message, MessageType.QUESTION),
            title,
            JOptionPane.QUESTION_MESSAGE
        );
    }

    /**
     * Messages contextuels pour les opérations CRUD
     */
    public static class CrudMessages {

        public static void showCreateSuccess(Component parent, String itemType) {
            showSuccess(parent, itemType + " créé avec succès !");
        }

        public static void showUpdateSuccess(Component parent, String itemType) {
            showSuccess(parent, itemType + " modifié avec succès !");
        }

        public static void showDeleteSuccess(Component parent, String itemType) {
            showSuccess(parent, itemType + " supprimé avec succès !");
        }

        public static void showCreateError(Component parent, String itemType, String error) {
            showError(parent, "Erreur lors de la création", "Impossible de créer " + itemType + " :\n" + error);
        }

        public static void showUpdateError(Component parent, String itemType, String error) {
            showError(parent, "Erreur lors de la modification", "Impossible de modifier " + itemType + " :\n" + error);
        }

        public static void showDeleteError(Component parent, String itemType, String error) {
            showError(parent, "Erreur lors de la suppression", "Impossible de supprimer " + itemType + " :\n" + error);
        }

        public static boolean confirmDelete(Component parent, String itemType, String itemName) {
            return showDeleteConfirm(parent, itemName);
        }
    }

    /**
     * Messages spécialisés pour l'application Quiz
     */
    public static class QuizMessages {

        public static void showQuizSaved(Component parent) {
            CrudMessages.showCreateSuccess(parent, "Quiz");
        }

        public static void showQuestionSaved(Component parent) {
            CrudMessages.showCreateSuccess(parent, "Question");
        }

        public static void showQuizPublished(Component parent, String quizTitle) {
            showSuccess(parent, "Le quiz '" + quizTitle + "' a été publié avec succès !");
        }

        public static void showQuizUnpublished(Component parent, String quizTitle) {
            showSuccess(parent, "Le quiz '" + quizTitle + "' a été dépublié.");
        }

        public static void showSubmissionSaved(Component parent) {
            showSuccess(parent, "Vos réponses ont été enregistrées avec succès !");
        }

        public static boolean confirmQuizDeletion(Component parent, String quizTitle) {
            return CrudMessages.confirmDelete(parent, "quiz", quizTitle);
        }

        public static boolean confirmQuestionDeletion(Component parent, String questionTitle) {
            return CrudMessages.confirmDelete(parent, "question", questionTitle);
        }

        public static void showValidationError(Component parent, String field) {
            showError(parent, "Validation", "Le champ '" + field + "' est requis.");
        }

        public static void showNoSelectionError(Component parent, String itemType) {
            showWarning(parent, "Veuillez sélectionner " + itemType + " dans la liste.");
        }
    }

    /**
     * Formate un message en HTML pour un meilleur rendu
     */
    private static String formatMessageHtml(String message, MessageType type) {
        if (message == null || message.trim().isEmpty()) {
            return "<html><div>Message vide</div></html>";
        }

        // Conversion des retours à la ligne en <br>
        String htmlMessage = message.replace("\n", "<br>");

        // Application d'un style selon le type
        String colorHex = String.format("#%02x%02x%02x",
            type.color.getRed(),
            type.color.getGreen(),
            type.color.getBlue()
        );

        return "<html><div style='font-family: " + UITheme.LABEL_FONT.getFamily() +
               "; font-size: " + UITheme.LABEL_FONT.getSize() + "px;" +
               " text-align: center; padding: 10px;'>" +
               htmlMessage +
               "</div></html>";
    }
}