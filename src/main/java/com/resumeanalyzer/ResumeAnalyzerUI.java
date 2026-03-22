package com.resumeanalyzer;

import javax.swing.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * ResumeAnalyzerUI - Manages resume analysis logic and connects UI components.
 * Acts as a controller between backend analysis classes and the dashboard.
 */
public class ResumeAnalyzerUI {

    private List<File> uploadedFiles;
    private String jobTitle;
    private String jobDescription;
    private RankingSystem rankingSystem;

    // Analysis results for current/last analysis
    private RankingSystem.CandidateResult lastResult;

    public ResumeAnalyzerUI() {
        uploadedFiles = new ArrayList<>();
        rankingSystem = new RankingSystem();
    }

    /**
     * Upload a single resume file.
     */
    public void addFile(File file) {
        if (file != null && file.exists()) {
            uploadedFiles.add(file);
        }
    }

    /**
     * Upload multiple resume files.
     */
    public void addFiles(List<File> files) {
        if (files != null) {
            for (File f : files) {
                if (f != null && f.exists()) {
                    uploadedFiles.add(f);
                }
            }
        }
    }

    /**
     * Clear all uploaded files.
     */
    public void clearFiles() {
        uploadedFiles.clear();
    }

    /**
     * Set job description for analysis.
     */
    public void setJobDescription(String title, String description) {
        this.jobTitle = title;
        this.jobDescription = description;
    }

    /**
     * Get uploaded file count.
     */
    public int getFileCount() {
        return uploadedFiles.size();
    }

    /**
     * Get uploaded files.
     */
    public List<File> getUploadedFiles() {
        return uploadedFiles;
    }

    /**
     * Analyze all uploaded resumes against the job description.
     * Returns a list of candidate results.
     */
    public List<RankingSystem.CandidateResult> analyzeAll(JProgressBar progressBar) {
        rankingSystem.clear();
        List<RankingSystem.CandidateResult> results = new ArrayList<>();

        if (uploadedFiles.isEmpty() || jobDescription == null || jobDescription.trim().isEmpty()) {
            return results;
        }

        // Parse job skills
        List<String> jobSkills = SkillExtractor.parseJobSkills(jobDescription);

        int total = uploadedFiles.size();
        for (int i = 0; i < total; i++) {
            File file = uploadedFiles.get(i);

            // Update progress
            if (progressBar != null) {
                int percent = (int) ((i + 0.5) / total * 100);
                progressBar.setValue(percent);
                progressBar.setString("Analyzing: " + file.getName() + " (" + (i + 1) + "/" + total + ")");
            }

            // Extract text
            String resumeText = TextExtractor.extract(file);
            if (resumeText.isEmpty()) continue;

            // Extract candidate info
            String candidateName = SkillExtractor.extractName(resumeText);
            List<String> resumeSkills = SkillExtractor.extractSkills(resumeText);
            List<String> education = SkillExtractor.extractEducation(resumeText);
            List<String> experience = SkillExtractor.extractExperience(resumeText);

            // Match skills
            List<String> matchedSkills = SkillExtractor.matchSkills(resumeSkills, jobSkills);
            List<String> missingSkills = SkillExtractor.findMissingSkills(resumeSkills, jobSkills);

            // Calculate scores
            double matchScore = ScoreCalculator.calculateMatchScore(matchedSkills.size(), jobSkills.size());
            double atsScore = ScoreCalculator.calculateATSScore(resumeText, jobDescription);
            double overallScore = ScoreCalculator.calculateOverallScore(matchScore, atsScore);

            // Generate suggestions
            List<String> suggestions = SuggestionEngine.generateSuggestions(
                    missingSkills, matchedSkills, atsScore, resumeText);

            // Build result
            RankingSystem.CandidateResult result = new RankingSystem.CandidateResult(candidateName, file.getName());
            result.setResumeScore(matchScore);
            result.setAtsScore(atsScore);
            result.setOverallScore(overallScore);
            result.setMatchedSkills(matchedSkills);
            result.setMissingSkills(missingSkills);
            result.setEducation(education);
            result.setExperience(experience);
            result.setSuggestions(suggestions);

            results.add(result);
            rankingSystem.addCandidate(result);

            // Update progress
            if (progressBar != null) {
                progressBar.setValue((int) ((double) (i + 1) / total * 100));
            }
        }

        if (!results.isEmpty()) {
            lastResult = results.get(0);
        }

        if (progressBar != null) {
            progressBar.setValue(100);
            progressBar.setString("Analysis Complete ✓");
        }

        return results;
    }

    /**
     * Get the ranking system for table display.
     */
    public RankingSystem getRankingSystem() {
        return rankingSystem;
    }

    /**
     * Get the last/first analysis result.
     */
    public RankingSystem.CandidateResult getLastResult() {
        return lastResult;
    }

    /**
     * Get the job title.
     */
    public String getJobTitle() {
        return jobTitle;
    }

    /**
     * Get the job description.
     */
    public String getJobDescription() {
        return jobDescription;
    }
}
