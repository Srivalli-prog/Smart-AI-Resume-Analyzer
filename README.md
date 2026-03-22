# 🤖 Smart AI Resume Analyzer

A professional Java Swing desktop application that analyzes resumes against job descriptions, providing skill matching, ATS scoring, candidate ranking, and actionable improvement suggestions.

![Java](https://img.shields.io/badge/Java-11%2B-orange?logo=java)
![Maven](https://img.shields.io/badge/Build-Maven-blue?logo=apachemaven)
![Platform](https://img.shields.io/badge/Platform-Windows%20%7C%20macOS%20%7C%20Linux-lightgrey)
![Version](https://img.shields.io/badge/Version-1.0.0-green)

---

## ✨ Features

| Feature | Description |
|---|---|
| **User Authentication** | Login & Signup system with local user database |
| **Multi-Format Resume Upload** | Supports **TXT**, **PDF**, **DOCX**, **JPG**, **PNG**, **JPEG** |
| **Skill Extraction** | Automatically identifies technical and soft skills from resumes |
| **Job Description Matching** | Compares resume skills against job requirements |
| **ATS Score Calculation** | Keyword-based Applicant Tracking System scoring |
| **Overall Scoring** | 60% Skill Match + 40% ATS Score weighting |
| **Candidate Ranking** | Ranks multiple candidates with a sortable table |
| **Improvement Suggestions** | AI-driven tips to improve resume content and score |
| **Modern UI** | Gradient headers, sidebar navigation, card-based dashboard |

---

## 🏗️ Architecture

The application follows the **MVC (Model-View-Controller)** pattern:

```
src/main/java/com/resumeanalyzer/
├── Main.java                 # Application entry point
├── LoginUI.java              # Login screen
├── SignupUI.java             # Signup screen
├── DashboardUI.java          # Main dashboard (View)
├── ResumeAnalyzerUI.java     # Analysis controller
├── TextExtractor.java        # Text extraction (TXT, PDF, DOCX, Image)
├── SkillExtractor.java       # Skill & keyword parsing
├── ScoreCalculator.java      # Score computation logic
├── RankingSystem.java        # Candidate ranking engine
├── SuggestionEngine.java     # Improvement suggestion generator
├── FileUploader.java         # File upload handler
└── UserDatabase.java         # Local user storage
```

---

## 🛠️ Tech Stack

- **Language:** Java 11+
- **UI Framework:** Java Swing
- **Build Tool:** Apache Maven
- **PDF Parsing:** Apache PDFBox 2.0.31
- **DOCX Parsing:** Apache POI 5.2.5
- **OCR (Images):** Tess4J 5.8.0 *(requires Tesseract installed)*

---

## 🚀 Getting Started

### Prerequisites

- **Java JDK 11** or higher — [Download](https://adoptium.net/)
- **Apache Maven 3.6+** — [Download](https://maven.apache.org/download.cgi)
- *(Optional)* **Tesseract OCR** — required only for image-based resumes

### Option 1: Run the JAR (Easiest)

A pre-built JAR is available in the `target/` folder:

```bash
cd "java project/anudip"
java -jar target/smart-ai-resume-analyzer-1.0.0.jar
```

### Option 2: Build with Maven (if installed)

```bash
cd "java project/anudip"

# Compile and package
mvn clean package

# Run via Maven
mvn exec:java -Dexec.mainClass="com.resumeanalyzer.Main"

# Or run the JAR
java -jar target/smart-ai-resume-analyzer-1.0.0.jar
```

### Option 3: Run directly from compiled classes

```bash
cd "java project/anudip"
java -cp target/classes com.resumeanalyzer.Main
```

---

## 📖 Usage

1. **Login / Sign Up** — Create an account or log in with existing credentials.
2. **Upload Resumes** — Navigate to *Upload Resume* and add one or multiple resume files.
3. **Enter Job Description** — Go to *Job Description* and paste the target job requirements.
4. **Analyze** — Click *Analyze* to run the matching engine.
5. **View Results** — Check the *Dashboard* for scores, matched/missing skills, and suggestions.
6. **Compare Candidates** — Use the *Ranking* tab to compare multiple resumes side by side.

---

## 📊 Scoring Methodology

| Component | Weight | Description |
|---|---|---|
| **Skill Match Score** | 60% | Percentage of required job skills found in the resume |
| **ATS Score** | 40% | Keyword density and formatting compatibility score |

**Overall Score** = *(0.6 × Skill Match) + (0.4 × ATS Score)*

---

## 📂 Sample Files

The project includes sample resumes for testing:

- `sample_resume.txt` — Full sample resume
- `sample_resume2.txt` — Second sample resume

---

## 📄 License

This project is developed for educational purposes as part of the Anudip Foundation program.

---

## 👤 Author

**Premsai**

---
