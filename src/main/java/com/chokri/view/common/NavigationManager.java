package com.chokri.view.common;

import com.chokri.view.HomeView;

public class NavigationManager {
    private static HomeView mainView;

    public static void initialize(HomeView homeView) {
        mainView = homeView;
    }

    public static void navigateToStudent() {
        if (mainView != null) {
            mainView.showView("STUDENT");
        }
    }

    public static void navigateToTeacher() {
        if (mainView != null) {
            mainView.showView("TEACHER");
        }
    }

    public static void navigateToHome() {
        if (mainView != null) {
            mainView.returnToHome();
        }
    }

    // Méthode utilitaire pour obtenir la fenêtre principale
    public static HomeView getMainView() {
        return mainView;
    }
}
