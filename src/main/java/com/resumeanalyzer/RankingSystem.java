package com.resumeanalyzer;

import java.util.*;

/**
 * RankingSystem - Manages and ranks multiple candidates by their scores.
 */
public class RankingSystem {

    /**
     * Represents a single candidate's analysis result.
     */
    public static class CandidateResult {
        private String name;
        private double resumeScore;
        private double atsScore;
        private double overallScore;
        private List<String> matchedSkills;
        private List<String> missingSkills;
        private List<String> education;
        private List<String> experience;
        private List<String> suggestions;
        private String fileName;

        public CandidateResult(String name, String fileName) {
            this.name = name;
            this.fileName = fileName;
            this.matchedSkills = new ArrayList<>();
            this.missingSkills = new ArrayList<>();
            this.education = new ArrayList<>();
            this.experience = new ArrayList<>();
            this.suggestions = new ArrayList<>();
        }

        // Getters and Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public double getResumeScore() { return resumeScore; }
        public void setResumeScore(double resumeScore) { this.resumeScore = resumeScore; }
        public double getAtsScore() { return atsScore; }
        public void setAtsScore(double atsScore) { this.atsScore = atsScore; }
        public double getOverallScore() { return overallScore; }
        public void setOverallScore(double overallScore) { this.overallScore = overallScore; }
        public List<String> getMatchedSkills() { return matchedSkills; }
        public void setMatchedSkills(List<String> matchedSkills) { this.matchedSkills = matchedSkills; }
        public List<String> getMissingSkills() { return missingSkills; }
        public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }
        public List<String> getEducation() { return education; }
        public void setEducation(List<String> education) { this.education = education; }
        public List<String> getExperience() { return experience; }
        public void setExperience(List<String> experience) { this.experience = experience; }
        public List<String> getSuggestions() { return suggestions; }
        public void setSuggestions(List<String> suggestions) { this.suggestions = suggestions; }
        public String getFileName() { return fileName; }
    }

    private List<CandidateResult> candidates;

    public RankingSystem() {
        candidates = new ArrayList<>();
    }

    /**
     * Add a candidate result to the ranking system.
     */
    public void addCandidate(CandidateResult candidate) {
        candidates.add(candidate);
    }

    /**
     * Clear all candidates.
     */
    public void clear() {
        candidates.clear();
    }

    /**
     * Get candidates sorted by overall score descending.
     */
    public List<CandidateResult> getRankedCandidates() {
        List<CandidateResult> sorted = new ArrayList<>(candidates);
        sorted.sort((a, b) -> Double.compare(b.getOverallScore(), a.getOverallScore()));
        return sorted;
    }

    /**
     * Get the best candidate (highest score).
     */
    public CandidateResult getBestCandidate() {
        if (candidates.isEmpty()) return null;
        return getRankedCandidates().get(0);
    }

    /**
     * Get table data for JTable display.
     * Columns: Rank, Candidate, Score, ATS Score, Status
     */
    public Object[][] getTableData() {
        List<CandidateResult> ranked = getRankedCandidates();
        Object[][] data = new Object[ranked.size()][5];

        for (int i = 0; i < ranked.size(); i++) {
            CandidateResult c = ranked.get(i);
            data[i][0] = (i + 1);
            data[i][1] = c.getName();
            data[i][2] = String.format("%.1f%%", c.getOverallScore());
            data[i][3] = String.format("%.1f%%", c.getAtsScore());
            data[i][4] = ScoreCalculator.getShortStatus(c.getOverallScore());
        }

        return data;
    }

    /**
     * Get column names for JTable.
     */
    public String[] getColumnNames() {
        return new String[]{"Rank", "Candidate", "Score", "ATS Score", "Status"};
    }

    /**
     * Get total candidate count.
     */
    public int getCandidateCount() {
        return candidates.size();
    }
}
