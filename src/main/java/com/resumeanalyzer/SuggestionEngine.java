package com.resumeanalyzer;

import java.util.*;

/**
 * SuggestionEngine - Generates improvement suggestions for resume optimization.
 */
public class SuggestionEngine {

    /**
     * Generate comprehensive suggestions based on analysis results.
     */
    public static List<String> generateSuggestions(
            List<String> missingSkills,
            List<String> matchedSkills,
            double atsScore,
            String resumeText) {

        List<String> suggestions = new ArrayList<>();

        // 1. Missing skills suggestions
        if (!missingSkills.isEmpty()) {
            suggestions.add("⚠ Add these missing skills to your resume: " + String.join(", ", missingSkills));

            if (missingSkills.size() >= 3) {
                suggestions.add("📚 Consider taking online courses or certifications for: "
                        + missingSkills.get(0) + " and " + missingSkills.get(1));
            }
        }

        // 2. ATS optimization
        if (atsScore < 60) {
            suggestions.add("📝 Improve ATS score by using more keywords from the job description");
            suggestions.add("📋 Use standard section headings: Summary, Experience, Education, Skills");
        }

        if (atsScore < 40) {
            suggestions.add("🔄 Restructure your resume with clear sections and bullet points");
        }

        // 3. Resume content suggestions
        if (resumeText != null) {
            String lower = resumeText.toLowerCase();
            int wordCount = resumeText.split("\\s+").length;

            if (wordCount < 200) {
                suggestions.add("📄 Your resume is too short. Add more details about your experience and projects");
            } else if (wordCount > 2000) {
                suggestions.add("✂ Your resume is too long. Keep it concise — ideally 1-2 pages");
            }

            if (!lower.contains("project")) {
                suggestions.add("💻 Add a Projects section to showcase your practical work and portfolio");
            }

            if (!lower.contains("@") || !lower.contains(".com")) {
                suggestions.add("📧 Add your email address for contact information");
            }

            if (!lower.contains("linkedin")) {
                suggestions.add("🔗 Add your LinkedIn profile URL to enhance professional visibility");
            }

            if (!lower.contains("github") && !lower.contains("portfolio")) {
                suggestions.add("💼 Add a GitHub or portfolio link to showcase your work");
            }

            // Check for quantifiable achievements
            boolean hasNumbers = lower.matches("(?s).*\\d+%.*") || lower.matches("(?s).*\\d+ (users|clients|projects).*");
            if (!hasNumbers) {
                suggestions.add("📊 Add quantifiable achievements (e.g., 'Increased performance by 25%')");
            }

            // Check for action verbs
            String[] actionVerbs = {"developed", "designed", "implemented", "managed", "created",
                    "led", "built", "achieved", "improved", "optimized"};
            int verbCount = 0;
            for (String verb : actionVerbs) {
                if (lower.contains(verb)) verbCount++;
            }
            if (verbCount < 3) {
                suggestions.add("✍ Use strong action verbs: Developed, Implemented, Designed, Managed, Led");
            }

            if (!lower.contains("certification") && !lower.contains("certified")) {
                suggestions.add("🏆 Consider adding relevant certifications to strengthen your profile");
            }
        }

        // 4. General suggestions
        if (matchedSkills.size() >= 5) {
            suggestions.add("✅ Great skill match! Focus on highlighting these skills with specific examples");
        } else if (matchedSkills.isEmpty()) {
            suggestions.add("🚨 No matching skills found. Please review the job requirements carefully");
        }

        if (suggestions.isEmpty()) {
            suggestions.add("🌟 Your resume is well-optimized! Keep it updated with new achievements");
        }

        return suggestions;
    }
}
