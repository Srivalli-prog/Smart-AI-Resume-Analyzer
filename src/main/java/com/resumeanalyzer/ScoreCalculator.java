package com.resumeanalyzer;

import java.util.*;

/**
 * ScoreCalculator - Calculates match percentage, ATS score, and skill score.
 */
public class ScoreCalculator {

    /**
     * Calculate the skill match percentage.
     * Formula: (matchedSkills / totalJobSkills) * 100
     */
    public static double calculateMatchScore(int matchedCount, int totalJobSkills) {
        if (totalJobSkills == 0) return 0.0;
        return Math.min(100.0, (double) matchedCount / totalJobSkills * 100.0);
    }

    /**
     * Calculate ATS (Applicant Tracking System) score.
     * Takes into account keyword density, formatting, and section presence.
     */
    public static double calculateATSScore(String resumeText, String jobDescription) {
        if (resumeText == null || jobDescription == null) return 0.0;

        String lowerResume = resumeText.toLowerCase();
        String lowerJob = jobDescription.toLowerCase();

        double score = 0;
        double maxScore = 100;

        // 1. Keyword matching (40 points)
        String[] jobWords = lowerJob.split("[\\s,;.]+");
        Set<String> jobKeywords = new HashSet<>();
        for (String w : jobWords) {
            if (w.length() > 2) jobKeywords.add(w.trim());
        }
        int matchedKeywords = 0;
        for (String keyword : jobKeywords) {
            if (lowerResume.contains(keyword)) matchedKeywords++;
        }
        if (!jobKeywords.isEmpty()) {
            score += 40.0 * matchedKeywords / jobKeywords.size();
        }

        // 2. Section headers presence (20 points)
        String[] importantSections = {"experience", "education", "skill", "project", "summary", "objective"};
        int sectionsFound = 0;
        for (String section : importantSections) {
            if (lowerResume.contains(section)) sectionsFound++;
        }
        score += 20.0 * sectionsFound / importantSections.length;

        // 3. Resume length score (15 points) - optimal 300-1500 words
        int wordCount = resumeText.split("\\s+").length;
        if (wordCount >= 300 && wordCount <= 1500) {
            score += 15;
        } else if (wordCount >= 100 && wordCount < 300) {
            score += 10;
        } else if (wordCount > 1500 && wordCount <= 2500) {
            score += 12;
        } else {
            score += 5;
        }

        // 4. Contact info presence (10 points)
        if (lowerResume.contains("@") && lowerResume.contains(".com")) score += 4; // email
        if (lowerResume.matches("(?s).*\\d{10}.*")) score += 3; // phone
        if (lowerResume.contains("linkedin")) score += 3;

        // 5. Action verbs usage (15 points)
        String[] actionVerbs = {"developed", "designed", "implemented", "managed", "created",
                "led", "built", "achieved", "improved", "analyzed", "collaborated",
                "delivered", "engineered", "optimized", "resolved"};
        int verbCount = 0;
        for (String verb : actionVerbs) {
            if (lowerResume.contains(verb)) verbCount++;
        }
        score += Math.min(15, verbCount * 2.5);

        return Math.min(maxScore, Math.round(score * 10.0) / 10.0);
    }

    /**
     * Calculate overall resume score combining skill match and ATS.
     */
    public static double calculateOverallScore(double skillMatchScore, double atsScore) {
        // Weighted: 60% skill match + 40% ATS
        return Math.round((0.6 * skillMatchScore + 0.4 * atsScore) * 10.0) / 10.0;
    }

    /**
     * Get grade/status based on score.
     */
    public static String getStatus(double score) {
        if (score >= 85) return "Excellent - Highly Recommended";
        if (score >= 70) return "Good - Recommended";
        if (score >= 55) return "Average - Consider";
        if (score >= 40) return "Below Average - Weak Match";
        return "Poor - Not Recommended";
    }

    /**
     * Get short status label for ranking table.
     */
    public static String getShortStatus(double score) {
        if (score >= 85) return "Selected ★";
        if (score >= 70) return "Shortlisted";
        if (score >= 55) return "Under Review";
        if (score >= 40) return "Waitlisted";
        return "Rejected";
    }
}
