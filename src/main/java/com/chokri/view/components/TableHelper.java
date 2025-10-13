package com.chokri.view.components;

import com.chokri.view.common.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.util.List;

/**
 * Classe utilitaire pour créer et configurer des tables JTable cohérentes.
 * Utilisé dans 38% des vues (6/16) pour éviter la duplication de code.
 */
public class TableHelper {

    public enum ColumnAlignment {
        LEFT, CENTER, RIGHT
    }

    /**
     * Configuration d'une colonne de table
     */
    public static class ColumnConfig {
        public final String headerText;
        public final int preferredWidth;
        public final ColumnAlignment alignment;
        public final boolean hidden;
        public final boolean sortable;

        public ColumnConfig(String headerText) {
            this(headerText, 100, ColumnAlignment.CENTER, false, true);
        }

        public ColumnConfig(String headerText, int preferredWidth) {
            this(headerText, preferredWidth, ColumnAlignment.CENTER, false, true);
        }

        public ColumnConfig(String headerText, int preferredWidth, ColumnAlignment alignment) {
            this(headerText, preferredWidth, alignment, false, true);
        }

        public ColumnConfig(String headerText, int preferredWidth, ColumnAlignment alignment, boolean hidden, boolean sortable) {
            this.headerText = headerText;
            this.preferredWidth = preferredWidth;
            this.alignment = alignment;
            this.hidden = hidden;
            this.sortable = sortable;
        }

        // Méthodes de convenance pour création rapide
        public static ColumnConfig id() {
            return new ColumnConfig("ID", 0, ColumnAlignment.CENTER, true, false);
        }

        public static ColumnConfig title(String header) {
            return new ColumnConfig(header, 200, ColumnAlignment.LEFT, false, true);
        }

        public static ColumnConfig number(String header) {
            return new ColumnConfig(header, 80, ColumnAlignment.RIGHT, false, true);
        }

        public static ColumnConfig status(String header) {
            return new ColumnConfig(header, 100, ColumnAlignment.CENTER, false, true);
        }
    }

    /**
     * Configuration de la table
     */
    public static class TableConfig {
        public boolean readOnly = true;
        public boolean hideFirstColumn = false;
        public boolean alternateRowColors = true;
        public boolean showGrid = true;
        public int rowHeight = 30;
        public Color selectionBackground = new Color(200, 220, 255);
        public Color alternateRowColor = new Color(248, 248, 248);

        public TableConfig readOnly(boolean readOnly) {
            this.readOnly = readOnly;
            return this;
        }

        public TableConfig hideFirstColumn(boolean hide) {
            this.hideFirstColumn = hide;
            return this;
        }

        public TableConfig alternateRows(boolean alternate) {
            this.alternateRowColors = alternate;
            return this;
        }

        public TableConfig rowHeight(int height) {
            this.rowHeight = height;
            return this;
        }
    }

    /**
     * Crée une table prête à l'emploi avec configuration standard
     */
    public static JTable createTable(String[] columnNames) {
        return createTable(columnNames, new TableConfig());
    }

    /**
     * Crée une table avec configuration personnalisée
     */
    public static JTable createTable(String[] columnNames, TableConfig config) {
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return !config.readOnly;
            }
        };

        JTable table = new JTable(model);
        applyStandardStyling(table, config);

        return table;
    }

    /**
     * Crée une table avec configuration de colonnes avancée
     */
    public static JTable createTableWithColumns(ColumnConfig... columns) {
        return createTableWithColumns(new TableConfig(), columns);
    }

    public static JTable createTableWithColumns(TableConfig config, ColumnConfig... columns) {
        String[] columnNames = new String[columns.length];
        for (int i = 0; i < columns.length; i++) {
            columnNames[i] = columns[i].headerText;
        }

        JTable table = createTable(columnNames, config);

        // Configuration spécifique des colonnes
        TableColumnModel columnModel = table.getColumnModel();
        for (int i = 0; i < columns.length; i++) {
            ColumnConfig col = columns[i];
            TableColumn column = columnModel.getColumn(i);

            // Largeur
            if (col.preferredWidth > 0) {
                column.setPreferredWidth(col.preferredWidth);
            }

            // Alignement
            DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
            renderer.setHorizontalAlignment(switch (col.alignment) {
                case LEFT -> SwingConstants.LEFT;
                case CENTER -> SwingConstants.CENTER;
                case RIGHT -> SwingConstants.RIGHT;
            });
            column.setCellRenderer(renderer);

            // Colonne masquée
            if (col.hidden) {
                column.setMinWidth(0);
                column.setMaxWidth(0);
                column.setWidth(0);
            }
        }

        return table;
    }

    /**
     * Applique le style standard UITheme à une table existante
     */
    public static void applyStandardStyling(JTable table, TableConfig config) {
        UITheme.setupTable(table);

        // Configuration spécifique
        table.setRowHeight(config.rowHeight);
        table.setSelectionBackground(config.selectionBackground);
        table.setShowGrid(config.showGrid);

        // Couleurs alternées des lignes
        if (config.alternateRowColors) {
            table.setDefaultRenderer(Object.class, new AlternateRowRenderer(config.alternateRowColor));
        }

        // Masquer la première colonne si demandé
        if (config.hideFirstColumn && table.getColumnCount() > 0) {
            hideColumn(table, 0);
        }
    }

    /**
     * Masque une colonne spécifique
     */
    public static void hideColumn(JTable table, int columnIndex) {
        if (columnIndex >= 0 && columnIndex < table.getColumnCount()) {
            TableColumn column = table.getColumnModel().getColumn(columnIndex);
            column.setMinWidth(0);
            column.setMaxWidth(0);
            column.setWidth(0);
        }
    }

    /**
     * Crée un JScrollPane pour la table avec style cohérent
     */
    public static JScrollPane createScrollPane(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }

    /**
     * Récupère la valeur sélectionnée dans une colonne spécifique
     */
    public static Object getSelectedValue(JTable table, int columnIndex) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return null;
        return table.getValueAt(selectedRow, columnIndex);
    }

    /**
     * Récupère l'ID de l'élément sélectionné (première colonne visible ou masquée)
     */
    public static String getSelectedId(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return null;

        // Recherche de la colonne "ID" dans le modèle de données
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        int idColumnIndex = -1;
        for (int i = 0; i < model.getColumnCount(); i++) {
            if ("ID".equals(model.getColumnName(i))) {
                idColumnIndex = i;
                break;
            }
        }

        if (idColumnIndex == -1) {
            throw new IllegalStateException("La colonne 'ID' est introuvable dans le modèle de la table.");
        }

        Object value = model.getValueAt(table.convertRowIndexToModel(selectedRow), idColumnIndex);
        return value != null ? value.toString() : null;
    }

    /**
     * Ajoute une ligne à la table
     */
    public static void addRow(JTable table, Object... values) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.addRow(values);
    }

    /**
     * Efface toutes les lignes de la table
     */
    public static void clearRows(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
    }

    /**
     * Met à jour les données d'une table avec une liste d'objets
     */
    public static <T> void updateTableData(JTable table, List<T> data, RowMapper<T> mapper) {
        clearRows(table);
        for (T item : data) {
            addRow(table, mapper.mapToRow(item));
        }
    }

    /**
     * Interface pour mapper des objets vers des lignes de tableau
     */
    @FunctionalInterface
    public interface RowMapper<T> {
        Object[] mapToRow(T item);
    }

    /**
     * Renderer pour les couleurs alternées des lignes
     */
    private static class AlternateRowRenderer extends DefaultTableCellRenderer {
        private final Color alternateColor;

        public AlternateRowRenderer(Color alternateColor) {
            this.alternateColor = alternateColor;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (!isSelected) {
                if (row % 2 == 0) {
                    comp.setBackground(Color.WHITE);
                } else {
                    comp.setBackground(alternateColor);
                }
            }

            return comp;
        }
    }

    /**
     * Méthodes de convenance pour créer des tables typiques de l'application
     */
    public static class QuizTables {

        /**
         * Crée une table pour afficher les quiz
         */
        public static JTable createQuizTable() {
            return createTableWithColumns(
                new TableConfig().readOnly(true).hideFirstColumn(true),
                ColumnConfig.id(),
                ColumnConfig.title("Titre"),
                new ColumnConfig("Questions", 100, ColumnAlignment.CENTER),
                new ColumnConfig("Durée", 100, ColumnAlignment.CENTER),
                new ColumnConfig("Statut", 80, ColumnAlignment.CENTER)
            );
        }

        /**
         * Crée une table pour afficher les questions
         */
        public static JTable createQuestionTable() {
            return createTableWithColumns(
                new TableConfig().readOnly(true).hideFirstColumn(true),
                ColumnConfig.id(),
                ColumnConfig.title("Titre"),
                new ColumnConfig("Type", 100, ColumnAlignment.CENTER),
                ColumnConfig.number("Points")
            );
        }

        /**
         * Crée une table pour afficher les soumissions d'étudiants
         */
        public static JTable createSubmissionTable() {
            return createTableWithColumns(
                new TableConfig().readOnly(true).hideFirstColumn(true),
                ColumnConfig.id(),
                ColumnConfig.title("Étudiant"),
                ColumnConfig.title("Quiz"),
                ColumnConfig.number("Score"),
                new ColumnConfig("Date", 120, ColumnAlignment.CENTER),
                ColumnConfig.status("Statut")
            );
        }
    }
}