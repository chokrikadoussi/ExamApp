package com.chokri.model.submission;

/**
 * Enumération représentant les différents états possibles d'une soumission.
 */
public enum SubmissionStatus {
    TODO("À faire"),
    IN_PROGRESS("En cours"),
    SUBMITTED("Soumis"),
    GRADING("En cours de correction"),
    DONE("Terminé");

    private final String displayName;

    SubmissionStatus(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
