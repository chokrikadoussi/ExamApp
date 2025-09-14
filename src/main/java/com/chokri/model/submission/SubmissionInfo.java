package com.chokri.model.submission;

import java.time.LocalDateTime;

/**
 * DTO (Data Transfer Object) pour transporter les informations
 * d'une soumission formatées pour la vue.
 */
public record SubmissionInfo(
    String submissionId,
    String quizTitle,
    LocalDateTime submissionTime,
    double score,
    int timeSpentMinutes,
    String state
) {}

