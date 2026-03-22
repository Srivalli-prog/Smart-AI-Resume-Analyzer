package com.resumeanalyzer;

import java.util.*;
import java.util.regex.*;

/**
 * SkillExtractor - Extracts skills, education, experience, and candidate name
 * from resume text using keyword dictionaries and pattern matching.
 */
public class SkillExtractor {

    // Comprehensive skill keywords database
    private static final Set<String> KNOWN_SKILLS = new HashSet<>(Arrays.asList(
        // Programming Languages
        "java", "python", "javascript", "typescript", "c", "c++", "c#", "ruby", "go", "golang",
        "swift", "kotlin", "rust", "php", "perl", "scala", "r", "matlab", "dart", "lua",
        "objective-c", "groovy", "haskell", "elixir", "clojure", "fortran", "cobol",

        // Web Technologies
        "html", "css", "react", "reactjs", "angular", "vue", "vuejs", "node", "nodejs",
        "express", "expressjs", "next", "nextjs", "nuxt", "nuxtjs", "svelte",
        "jquery", "bootstrap", "tailwind", "tailwindcss", "sass", "less",
        "webpack", "vite", "babel", "gulp", "grunt",

        // Backend & Frameworks
        "spring", "spring boot", "springboot", "django", "flask", "fastapi",
        "rails", "ruby on rails", "asp.net", ".net", "dotnet", "laravel",
        "hibernate", "struts", "jsf", "jsp", "servlet",

        // Databases
        "sql", "mysql", "postgresql", "postgres", "mongodb", "redis", "cassandra",
        "oracle", "sqlite", "mariadb", "dynamodb", "couchdb", "neo4j", "elasticsearch",
        "firebase", "supabase",

        // Cloud & DevOps
        "aws", "azure", "gcp", "google cloud", "docker", "kubernetes", "k8s",
        "jenkins", "ci/cd", "cicd", "terraform", "ansible", "puppet", "chef",
        "nginx", "apache", "linux", "unix", "bash", "shell", "powershell",

        // Data & ML
        "machine learning", "deep learning", "ai", "artificial intelligence",
        "tensorflow", "pytorch", "keras", "scikit-learn", "pandas", "numpy",
        "data science", "data analysis", "big data", "hadoop", "spark", "kafka",
        "tableau", "power bi", "matplotlib", "seaborn",

        // Mobile
        "android", "ios", "react native", "flutter", "xamarin", "ionic",
        "swiftui", "jetpack compose",

        // Tools & Methodologies
        "git", "github", "gitlab", "bitbucket", "svn", "jira", "confluence",
        "agile", "scrum", "kanban", "tdd", "bdd", "ci", "cd",
        "rest", "restful", "graphql", "api", "microservices", "soap",
        "oop", "design patterns", "solid", "mvc", "mvvm",

        // Testing
        "junit", "testng", "selenium", "cypress", "jest", "mocha", "pytest",
        "mockito", "cucumber", "postman",

        // Other
        "blockchain", "iot", "embedded", "rtos", "opencv", "nlp",
        "xml", "json", "yaml", "csv", "regex",
        "sap", "salesforce", "servicenow", "sharepoint"
    ));

    private static final Set<String> EDUCATION_KEYWORDS = new HashSet<>(Arrays.asList(
        "bachelor", "master", "phd", "doctorate", "mba", "b.tech", "m.tech",
        "bsc", "msc", "b.sc", "m.sc", "b.e", "m.e", "bca", "mca",
        "diploma", "certificate", "degree", "university", "college", "institute",
        "computer science", "information technology", "engineering", "graduation",
        "post graduation", "12th", "10th", "high school", "school",
        "b.com", "m.com", "ba", "ma", "bba"
    ));

    private static final Set<String> EXPERIENCE_KEYWORDS = new HashSet<>(Arrays.asList(
        "experience", "worked", "working", "intern", "internship", "developer",
        "engineer", "analyst", "manager", "lead", "senior", "junior", "fresher",
        "years", "months", "company", "organization", "firm", "corporation",
        "position", "role", "designation", "employment", "project"
    ));

    /**
     * Extract candidate name from resume text (first line heuristic).
     */
    public static String extractName(String text) {
        if (text == null || text.trim().isEmpty()) return "Unknown Candidate";

        String[] lines = text.trim().split("\\n");
        for (String line : lines) {
            line = line.trim();
            // Skip empty lines and lines that look like headers/titles
            if (line.isEmpty()) continue;
            if (line.toLowerCase().startsWith("resume") || line.toLowerCase().startsWith("curriculum")) continue;
            // The first non-empty, non-header line is likely the name
            if (line.length() > 1 && line.length() < 60) {
                // Clean up - remove special characters
                line = line.replaceAll("[^a-zA-Z .'-]", "").trim();
                if (!line.isEmpty() && line.split("\\s+").length <= 5) {
                    return line;
                }
            }
        }
        return "Unknown Candidate";
    }

    /**
     * Extract skills found in resume text.
     */
    public static List<String> extractSkills(String text) {
        if (text == null) return new ArrayList<>();

        String lowerText = text.toLowerCase();
        List<String> foundSkills = new ArrayList<>();

        for (String skill : KNOWN_SKILLS) {
            // Use word boundary matching for single-word skills
            String regex = "\\b" + Pattern.quote(skill) + "\\b";
            if (Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(lowerText).find()) {
                // Capitalize the skill for display
                foundSkills.add(capitalizeSkill(skill));
            }
        }

        Collections.sort(foundSkills);
        return foundSkills;
    }

    /**
     * Extract education information from resume text.
     */
    public static List<String> extractEducation(String text) {
        if (text == null) return new ArrayList<>();

        List<String> education = new ArrayList<>();
        String[] lines = text.split("\\n");

        for (String line : lines) {
            String lowerLine = line.toLowerCase().trim();
            for (String keyword : EDUCATION_KEYWORDS) {
                if (lowerLine.contains(keyword) && !education.contains(line.trim())) {
                    if (line.trim().length() > 3 && line.trim().length() < 200) {
                        education.add(line.trim());
                        break;
                    }
                }
            }
        }

        return education.isEmpty() ? Arrays.asList("No education details found") : education;
    }

    /**
     * Extract experience information from resume text.
     */
    public static List<String> extractExperience(String text) {
        if (text == null) return new ArrayList<>();

        List<String> experience = new ArrayList<>();
        String[] lines = text.split("\\n");
        boolean inExpSection = false;

        for (String line : lines) {
            String lowerLine = line.toLowerCase().trim();

            if (lowerLine.contains("experience") || lowerLine.contains("employment")
                    || lowerLine.contains("work history")) {
                inExpSection = true;
                continue;
            }

            if (inExpSection) {
                if (lowerLine.contains("education") || lowerLine.contains("skill")
                        || lowerLine.contains("project") || lowerLine.contains("certification")) {
                    inExpSection = false;
                    continue;
                }
                if (line.trim().length() > 3) {
                    experience.add(line.trim());
                }
            }
        }

        // Fallback: search for experience keywords
        if (experience.isEmpty()) {
            for (String line : lines) {
                String lowerLine = line.toLowerCase().trim();
                for (String keyword : EXPERIENCE_KEYWORDS) {
                    if (lowerLine.contains(keyword) && line.trim().length() > 10) {
                        experience.add(line.trim());
                        break;
                    }
                }
                if (experience.size() >= 5) break;
            }
        }

        return experience.isEmpty() ? Arrays.asList("No experience details found") : experience;
    }

    /**
     * Match resume skills against required job skills.
     */
    public static List<String> matchSkills(List<String> resumeSkills, List<String> jobSkills) {
        List<String> matched = new ArrayList<>();
        for (String jobSkill : jobSkills) {
            for (String resumeSkill : resumeSkills) {
                if (resumeSkill.equalsIgnoreCase(jobSkill)) {
                    matched.add(jobSkill);
                    break;
                }
            }
        }
        return matched;
    }

    /**
     * Find missing skills that are in job description but not in resume.
     */
    public static List<String> findMissingSkills(List<String> resumeSkills, List<String> jobSkills) {
        List<String> missing = new ArrayList<>();
        for (String jobSkill : jobSkills) {
            boolean found = false;
            for (String resumeSkill : resumeSkills) {
                if (resumeSkill.equalsIgnoreCase(jobSkill)) {
                    found = true;
                    break;
                }
            }
            if (!found) missing.add(jobSkill);
        }
        return missing;
    }

    /**
     * Parse job description to extract required skills.
     */
    public static List<String> parseJobSkills(String jobDescription) {
        if (jobDescription == null) return new ArrayList<>();

        String lowerDesc = jobDescription.toLowerCase();
        List<String> skills = new ArrayList<>();

        for (String skill : KNOWN_SKILLS) {
            String regex = "\\b" + Pattern.quote(skill) + "\\b";
            if (Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(lowerDesc).find()) {
                skills.add(capitalizeSkill(skill));
            }
        }

        Collections.sort(skills);
        return skills;
    }

    private static String capitalizeSkill(String skill) {
        if (skill.length() <= 3) return skill.toUpperCase();
        return skill.substring(0, 1).toUpperCase() + skill.substring(1);
    }
}
