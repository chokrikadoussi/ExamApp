package com.chokri;

import com.chokri.view.HomeView;
import com.chokri.view.common.NavigationManager;
import javax.swing.SwingUtilities;

/**
 * Point d'entrée principal de l'application.
 * Initialise et affiche la vue principale (HomeView).
 *
 * @version 1.0
 * @since 2025-09-14
 * @author Chokri Kadoussi
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            HomeView homeView = new HomeView();
            // NavigationManager.initialize(homeView);
            homeView.setVisible(true);
        });
    }
}