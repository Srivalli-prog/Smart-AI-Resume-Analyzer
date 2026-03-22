package com.resumeanalyzer;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.List;

/**
 * DashboardUI - Main application dashboard with sidebar navigation,
 * result cards, ranking table, and resume analysis features.
 */
public class DashboardUI extends JFrame {

    private String currentUser;
    private ResumeAnalyzerUI analyzer;

    // Color constants
    private static final Color HEADER_START = new Color(41, 128, 185);
    private static final Color HEADER_END = new Color(30, 60, 114);
    private static final Color SIDEBAR_BG = new Color(30, 39, 56);
    private static final Color SIDEBAR_HOVER = new Color(44, 62, 80);
    private static final Color SIDEBAR_ACTIVE = new Color(41, 128, 185);
    private static final Color MAIN_BG = new Color(236, 240, 241);
    private static final Color CARD_WHITE = new Color(255, 255, 255);
    private static final Color GREEN = new Color(46, 204, 113);
    private static final Color RED = new Color(231, 76, 60);
    private static final Color BLUE = new Color(52, 152, 219);
    private static final Color ORANGE = new Color(243, 156, 18);
    private static final Color PURPLE = new Color(155, 89, 182);
    private static final Color TEXT_DARK = new Color(44, 62, 80);
    private static final Color TEXT_LIGHT = new Color(255, 255, 255);
    private static final Color TEXT_MUTED = new Color(127, 140, 141);

    // Main content panels (CardLayout)
    private JPanel mainContentPanel;
    private CardLayout cardLayout;

    // Dashboard cards
    private JLabel scoreLabel, atsScoreLabel;
    private JProgressBar atsProgressBar;
    private JTextArea matchedSkillsArea, missingSkillsArea, suggestionsArea;
    private JTable rankingTable;
    private JProgressBar analysisProgressBar;
    private JTextArea jobDescArea;
    private DefaultListModel<String> fileListModel;
    private JLabel fileCountLabel;

    // Sidebar buttons tracking
    private JButton activeSidebarButton;

    public DashboardUI(String username) {
        this.currentUser = username;
        this.analyzer = new ResumeAnalyzerUI();
        initComponents();
    }

    private void initComponents() {
        setTitle("Smart AI Resume Analyzer - Dashboard");
        setSize(1300, 820);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1100, 700));

        // Main layout
        setLayout(new BorderLayout());

        // === TOP HEADER ===
        add(createHeader(), BorderLayout.NORTH);

        // === LEFT SIDEBAR ===
        add(createSidebar(), BorderLayout.WEST);

        // === MAIN CONTENT AREA ===
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(MAIN_BG);

        mainContentPanel.add(createDashboardPanel(), "dashboard");
        mainContentPanel.add(createUploadPanel(), "upload");
        mainContentPanel.add(createJobDescPanel(), "jobdesc");
        mainContentPanel.add(createResultsPanel(), "results");
        mainContentPanel.add(createRankingPanel(), "ranking");
        mainContentPanel.add(createSettingsPanel(), "settings");

        add(mainContentPanel, BorderLayout.CENTER);

        // Show dashboard by default
        cardLayout.show(mainContentPanel, "dashboard");
    }

    // ==================== HEADER ====================
    private JPanel createHeader() {
        JPanel header = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, HEADER_START, getWidth(), 0, HEADER_END);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setPreferredSize(new Dimension(0, 65));
        header.setLayout(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        // Left - Title
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);

        JLabel logoLabel = new JLabel("🤖");
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        leftPanel.add(logoLabel);

        JLabel titleLabel = new JLabel("SMART AI RESUME ANALYZER");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_LIGHT);
        leftPanel.add(titleLabel);

        header.add(leftPanel, BorderLayout.WEST);

        // Right - User info + Logout
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        rightPanel.setOpaque(false);

        JLabel welcomeLabel = new JLabel("Welcome, " + currentUser + "  👋");
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        welcomeLabel.setForeground(new Color(220, 220, 220));
        rightPanel.add(welcomeLabel);

        JButton logoutBtn = createSmallButton("Logout", RED);
        logoutBtn.addActionListener(e -> logout());
        rightPanel.add(logoutBtn);

        header.add(rightPanel, BorderLayout.EAST);

        return header;
    }

    // ==================== SIDEBAR ====================
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        // Sidebar label
        JLabel menuLabel = new JLabel("   MENU");
        menuLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        menuLabel.setForeground(TEXT_MUTED);
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuLabel.setMaximumSize(new Dimension(220, 30));
        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(10));

        // Menu buttons
        String[][] menuItems = {
                {"📊", "Dashboard", "dashboard"},
                {"📄", "Upload Resume", "upload"},
                {"📋", "Job Description", "jobdesc"},
                {"🔍", "Analyze", "analyze"},
                {"📈", "Results", "results"},
                {"🏆", "Ranking", "ranking"},
                {"⚙", "Settings", "settings"},
        };

        for (String[] item : menuItems) {
            JButton btn = createSidebarButton(item[0] + "   " + item[1], item[2]);
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(3));
        }

        sidebar.add(Box.createVerticalGlue());

        // Bottom logout
        JButton logoutSideBtn = createSidebarButton("🚪   Logout", "logout");
        logoutSideBtn.setForeground(RED);
        sidebar.add(logoutSideBtn);

        return sidebar;
    }

    private JButton createSidebarButton(String text, String action) {
        JButton btn = new JButton(text) {
            private boolean hover = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (this == activeSidebarButton) {
                    g2d.setColor(SIDEBAR_ACTIVE);
                    g2d.fillRoundRect(8, 0, getWidth() - 16, getHeight(), 8, 8);
                } else if (hover) {
                    g2d.setColor(SIDEBAR_HOVER);
                    g2d.fillRoundRect(8, 0, getWidth() - 16, getHeight(), 8, 8);
                }

                FontMetrics fm = g2d.getFontMetrics();
                g2d.setColor(getForeground());
                g2d.drawString(getText(), 25, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hover = true;
                        repaint();
                        setCursor(new Cursor(Cursor.HAND_CURSOR));
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        hover = false;
                        repaint();
                        setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                    }
                });
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(new Color(189, 195, 199));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(220, 42));
        btn.setPreferredSize(new Dimension(220, 42));

        btn.addActionListener(e -> handleSidebarClick(action, btn));

        return btn;
    }

    private void handleSidebarClick(String action, JButton btn) {
        switch (action) {
            case "dashboard":
            case "upload":
            case "jobdesc":
            case "results":
            case "ranking":
            case "settings":
                activeSidebarButton = btn;
                cardLayout.show(mainContentPanel, action);
                getContentPane().repaint();
                break;
            case "analyze":
                activeSidebarButton = btn;
                performAnalysis();
                break;
            case "logout":
                logout();
                break;
        }
    }

    // ==================== DASHBOARD PANEL ====================
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(MAIN_BG);
        panel.setLayout(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel pageTitle = new JLabel("  📊  Dashboard Overview");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        pageTitle.setForeground(TEXT_DARK);
        panel.add(pageTitle, BorderLayout.NORTH);

        // Cards grid
        JPanel cardsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        cardsPanel.setOpaque(false);

        // Card 1: Resume Score
        scoreLabel = new JLabel("0%");
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 56));
        scoreLabel.setForeground(HEADER_START);
        scoreLabel.setHorizontalAlignment(SwingConstants.CENTER);
        cardsPanel.add(createCard("Resume Score", scoreLabel, CARD_WHITE, HEADER_START));

        // Card 2: ATS Score
        JPanel atsPanel = new JPanel(new BorderLayout(0, 8));
        atsPanel.setOpaque(false);
        atsScoreLabel = new JLabel("0%");
        atsScoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        atsScoreLabel.setForeground(ORANGE);
        atsScoreLabel.setHorizontalAlignment(SwingConstants.CENTER);
        atsProgressBar = new JProgressBar(0, 100);
        atsProgressBar.setValue(0);
        atsProgressBar.setStringPainted(true);
        atsProgressBar.setString("0%");
        atsProgressBar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        atsProgressBar.setForeground(ORANGE);
        atsProgressBar.setBackground(new Color(236, 240, 241));
        atsProgressBar.setPreferredSize(new Dimension(0, 22));
        atsPanel.add(atsScoreLabel, BorderLayout.CENTER);
        atsPanel.add(atsProgressBar, BorderLayout.SOUTH);
        cardsPanel.add(createCard("ATS Score", atsPanel, CARD_WHITE, ORANGE));

        // Card 3: Matched Skills
        matchedSkillsArea = createStyledTextArea(GREEN);
        matchedSkillsArea.setText("No analysis yet");
        JScrollPane matchedScroll = new JScrollPane(matchedSkillsArea);
        matchedScroll.setBorder(null);
        matchedScroll.setOpaque(false);
        matchedScroll.getViewport().setOpaque(false);
        cardsPanel.add(createCard("✅ Matched Skills", matchedScroll, new Color(232, 245, 233), GREEN));

        // Card 4: Missing Skills
        missingSkillsArea = createStyledTextArea(RED);
        missingSkillsArea.setText("No analysis yet");
        JScrollPane missingScroll = new JScrollPane(missingSkillsArea);
        missingScroll.setBorder(null);
        missingScroll.setOpaque(false);
        missingScroll.getViewport().setOpaque(false);
        cardsPanel.add(createCard("❌ Missing Skills", missingScroll, new Color(253, 237, 236), RED));

        // Card 5: Suggestions
        suggestionsArea = createStyledTextArea(BLUE);
        suggestionsArea.setText("No analysis yet");
        JScrollPane suggestionsScroll = new JScrollPane(suggestionsArea);
        suggestionsScroll.setBorder(null);
        suggestionsScroll.setOpaque(false);
        suggestionsScroll.getViewport().setOpaque(false);
        cardsPanel.add(createCard("💡 Suggestions", suggestionsScroll, new Color(232, 244, 253), BLUE));

        // Card 6: Quick Stats
        JPanel statsPanel = new JPanel(new GridLayout(3, 1, 0, 5));
        statsPanel.setOpaque(false);
        fileCountLabel = new JLabel("  📄 Files uploaded: 0");
        fileCountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        fileCountLabel.setForeground(TEXT_DARK);
        statsPanel.add(fileCountLabel);
        JLabel statusLabel = new JLabel("  🔄 Status: Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusLabel.setForeground(TEXT_DARK);
        statsPanel.add(statusLabel);
        JLabel verLabel = new JLabel("  ⚡ Version: 1.0.0");
        verLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        verLabel.setForeground(TEXT_DARK);
        statsPanel.add(verLabel);
        cardsPanel.add(createCard("📋 Quick Info", statsPanel, new Color(243, 229, 245), PURPLE));

        panel.add(cardsPanel, BorderLayout.CENTER);

        // Bottom progress bar
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        analysisProgressBar = new JProgressBar(0, 100);
        analysisProgressBar.setValue(0);
        analysisProgressBar.setStringPainted(true);
        analysisProgressBar.setString("Ready");
        analysisProgressBar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        analysisProgressBar.setForeground(HEADER_START);
        analysisProgressBar.setBackground(new Color(220, 220, 220));
        analysisProgressBar.setPreferredSize(new Dimension(0, 28));
        bottomPanel.add(analysisProgressBar, BorderLayout.CENTER);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== UPLOAD PANEL ====================
    private JPanel createUploadPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(MAIN_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel pageTitle = new JLabel("  📄  Upload Resume");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        pageTitle.setForeground(TEXT_DARK);
        panel.add(pageTitle, BorderLayout.NORTH);

        // Center area
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);

        // Upload zone
        JPanel uploadZone = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Card background
                g2d.setColor(CARD_WHITE);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));

                // Dashed border
                float[] dash = {8, 5};
                g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, dash, 0));
                g2d.setColor(new Color(189, 195, 199));
                g2d.draw(new RoundRectangle2D.Double(15, 15, getWidth() - 30, getHeight() - 30, 15, 15));
            }
        };
        uploadZone.setLayout(new BoxLayout(uploadZone, BoxLayout.Y_AXIS));
        uploadZone.setOpaque(false);
        uploadZone.setBorder(BorderFactory.createEmptyBorder(40, 30, 40, 30));

        JLabel uploadIcon = new JLabel("📁", SwingConstants.CENTER);
        uploadIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        uploadIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        uploadZone.add(uploadIcon);

        uploadZone.add(Box.createVerticalStrut(10));

        JLabel uploadText = new JLabel("Click to Upload Resume Files");
        uploadText.setFont(new Font("Segoe UI", Font.BOLD, 18));
        uploadText.setForeground(TEXT_DARK);
        uploadText.setAlignmentX(Component.CENTER_ALIGNMENT);
        uploadZone.add(uploadText);

        JLabel uploadSubtext = new JLabel("Supports: TXT, PDF, DOCX, JPG, PNG, JPEG");
        uploadSubtext.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        uploadSubtext.setForeground(TEXT_MUTED);
        uploadSubtext.setAlignmentX(Component.CENTER_ALIGNMENT);
        uploadZone.add(uploadSubtext);

        uploadZone.add(Box.createVerticalStrut(20));

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnPanel.setOpaque(false);

        JButton singleBtn = LoginUI.createStyledButton("📄  Single Upload", HEADER_START, TEXT_LIGHT);
        singleBtn.setPreferredSize(new Dimension(200, 42));
        singleBtn.setMaximumSize(new Dimension(200, 42));
        singleBtn.addActionListener(e -> uploadSingle());
        btnPanel.add(singleBtn);

        JButton multiBtn = LoginUI.createStyledButton("📑  Multiple Upload", GREEN, TEXT_LIGHT);
        multiBtn.setPreferredSize(new Dimension(200, 42));
        multiBtn.setMaximumSize(new Dimension(200, 42));
        multiBtn.addActionListener(e -> uploadMultiple());
        btnPanel.add(multiBtn);

        JButton clearBtn = LoginUI.createStyledButton("🗑  Clear All", RED, TEXT_LIGHT);
        clearBtn.setPreferredSize(new Dimension(200, 42));
        clearBtn.setMaximumSize(new Dimension(200, 42));
        clearBtn.addActionListener(e -> clearUploads());
        btnPanel.add(clearBtn);

        uploadZone.add(btnPanel);

        centerPanel.add(uploadZone, BorderLayout.CENTER);

        // File list
        JPanel fileListPanel = new JPanel(new BorderLayout());
        fileListPanel.setOpaque(false);
        fileListPanel.setPreferredSize(new Dimension(0, 180));

        JLabel filesTitle = new JLabel("  📋  Uploaded Files");
        filesTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        filesTitle.setForeground(TEXT_DARK);
        fileListPanel.add(filesTitle, BorderLayout.NORTH);

        fileListModel = new DefaultListModel<>();
        JList<String> fileList = new JList<>(fileListModel);
        fileList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        fileList.setBackground(CARD_WHITE);
        fileList.setSelectionBackground(HEADER_START);
        fileList.setSelectionForeground(TEXT_LIGHT);
        JScrollPane fileScroll = new JScrollPane(fileList);
        fileScroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        fileListPanel.add(fileScroll, BorderLayout.CENTER);

        centerPanel.add(fileListPanel, BorderLayout.SOUTH);
        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    // ==================== JOB DESCRIPTION PANEL ====================
    private JPanel createJobDescPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(MAIN_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel pageTitle = new JLabel("  📋  Job Description");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        pageTitle.setForeground(TEXT_DARK);
        panel.add(pageTitle, BorderLayout.NORTH);

        // Content card
        JPanel contentCard = createRoundedPanel(CARD_WHITE);
        contentCard.setLayout(new BorderLayout(15, 15));
        contentCard.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Instructions
        JLabel infoLabel = new JLabel("<html><body style='width:500px'>"
                + "<b>Enter the job description below.</b><br>"
                + "Include: Job title, required skills, qualifications, and any specific keywords.<br>"
                + "The analyzer will match resume content against these requirements.</body></html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoLabel.setForeground(TEXT_DARK);
        contentCard.add(infoLabel, BorderLayout.NORTH);

        // Text area
        jobDescArea = new JTextArea();
        jobDescArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        jobDescArea.setLineWrap(true);
        jobDescArea.setWrapStyleWord(true);
        jobDescArea.setMargin(new Insets(15, 15, 15, 15));
        jobDescArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        jobDescArea.setText("Software Engineer\n\n"
                + "Required Skills:\n"
                + "Java, Python, SQL, OOP, Git, Spring Boot, REST API, Microservices\n\n"
                + "Qualifications:\n"
                + "Bachelor's degree in Computer Science or related field\n"
                + "2+ years of experience in software development");

        JScrollPane descScroll = new JScrollPane(jobDescArea);
        descScroll.setBorder(null);
        contentCard.add(descScroll, BorderLayout.CENTER);

        // Button panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnPanel.setOpaque(false);

        JButton analyzeBtn = LoginUI.createStyledButton("🔍  Analyze Now", GREEN, TEXT_LIGHT);
        analyzeBtn.addActionListener(e -> performAnalysis());
        btnPanel.add(analyzeBtn);

        JButton clearDescBtn = LoginUI.createStyledButton("🗑  Clear", RED, TEXT_LIGHT);
        clearDescBtn.addActionListener(e -> jobDescArea.setText(""));
        btnPanel.add(clearDescBtn);

        contentCard.add(btnPanel, BorderLayout.SOUTH);

        panel.add(contentCard, BorderLayout.CENTER);

        return panel;
    }

    // ==================== RESULTS PANEL ====================
    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(MAIN_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel pageTitle = new JLabel("  📈  Analysis Results");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        pageTitle.setForeground(TEXT_DARK);
        panel.add(pageTitle, BorderLayout.NORTH);

        // Results will be populated after analysis
        JPanel resultsContent = new JPanel(new GridLayout(2, 2, 15, 15));
        resultsContent.setOpaque(false);

        // Result card 1 - Candidate Info
        JPanel candidatePanel = new JPanel(new GridLayout(4, 1, 0, 5));
        candidatePanel.setOpaque(false);
        candidatePanel.add(createInfoLabel("Candidate: --"));
        candidatePanel.add(createInfoLabel("File: --"));
        candidatePanel.add(createInfoLabel("Score: --%"));
        candidatePanel.add(createInfoLabel("Status: --"));
        resultsContent.add(createCard("👤 Candidate Info", candidatePanel, CARD_WHITE, HEADER_START));

        // Result card 2 - Education
        JTextArea eduArea = createStyledTextArea(PURPLE);
        eduArea.setText("Run analysis to see results");
        JScrollPane eduScroll = new JScrollPane(eduArea);
        eduScroll.setBorder(null);
        eduScroll.setOpaque(false);
        eduScroll.getViewport().setOpaque(false);
        resultsContent.add(createCard("🎓 Education", eduScroll, new Color(243, 229, 245), PURPLE));

        // Result card 3 - Experience
        JTextArea expArea = createStyledTextArea(ORANGE);
        expArea.setText("Run analysis to see results");
        JScrollPane expScroll = new JScrollPane(expArea);
        expScroll.setBorder(null);
        expScroll.setOpaque(false);
        expScroll.getViewport().setOpaque(false);
        resultsContent.add(createCard("💼 Experience", expScroll, new Color(255, 248, 225), ORANGE));

        // Result card 4 - All Skills Found
        JTextArea allSkillsArea = createStyledTextArea(GREEN);
        allSkillsArea.setText("Run analysis to see results");
        JScrollPane allSkillsScroll = new JScrollPane(allSkillsArea);
        allSkillsScroll.setBorder(null);
        allSkillsScroll.setOpaque(false);
        allSkillsScroll.getViewport().setOpaque(false);
        resultsContent.add(createCard("🛠 All Skills Found", allSkillsScroll, new Color(232, 245, 233), GREEN));

        panel.add(resultsContent, BorderLayout.CENTER);

        return panel;
    }

    // ==================== RANKING PANEL ====================
    private JPanel createRankingPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(MAIN_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel pageTitle = new JLabel("  🏆  Candidate Ranking");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        pageTitle.setForeground(TEXT_DARK);
        panel.add(pageTitle, BorderLayout.NORTH);

        // Table panel
        JPanel tableCard = createRoundedPanel(CARD_WHITE);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Table
        rankingTable = new JTable(new Object[][]{}, new String[]{"Rank", "Candidate", "Score", "ATS Score", "Status"});
        styleTable(rankingTable);
        JScrollPane tableScroll = new JScrollPane(rankingTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        tableCard.add(tableScroll, BorderLayout.CENTER);

        // Bottom info
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        bottomPanel.setOpaque(false);

        JButton selectBestBtn = LoginUI.createStyledButton("⭐  Select Best Candidate", GREEN, TEXT_LIGHT);
        selectBestBtn.addActionListener(e -> selectBestCandidate());
        bottomPanel.add(selectBestBtn);

        JButton exportBtn = LoginUI.createStyledButton("📋  View Details", BLUE, TEXT_LIGHT);
        exportBtn.addActionListener(e -> viewSelectedCandidate());
        bottomPanel.add(exportBtn);

        tableCard.add(bottomPanel, BorderLayout.SOUTH);

        panel.add(tableCard, BorderLayout.CENTER);

        return panel;
    }

    // ==================== SETTINGS PANEL ====================
    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(MAIN_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel pageTitle = new JLabel("  ⚙  Settings");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        pageTitle.setForeground(TEXT_DARK);
        panel.add(pageTitle, BorderLayout.NORTH);

        JPanel settingsCard = createRoundedPanel(CARD_WHITE);
        settingsCard.setLayout(new BoxLayout(settingsCard, BoxLayout.Y_AXIS));
        settingsCard.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // App info
        addSettingsRow(settingsCard, "Application", "Smart AI Resume Analyzer v1.0.0");
        addSettingsRow(settingsCard, "Current User", currentUser);
        addSettingsRow(settingsCard, "Supported Files", "TXT, PDF, DOCX, JPG, PNG, JPEG");
        addSettingsRow(settingsCard, "Scoring Method", "60% Skill Match + 40% ATS Score");
        addSettingsRow(settingsCard, "Technology", "Java Swing, Apache PDFBox, Apache POI, Tess4J");
        addSettingsRow(settingsCard, "Architecture", "MVC (Model-View-Controller)");

        settingsCard.add(Box.createVerticalStrut(20));

        JButton exitBtn = LoginUI.createStyledButton("🚪  Exit Application", RED, TEXT_LIGHT);
        exitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        exitBtn.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to exit?", "Exit Application",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) System.exit(0);
        });
        settingsCard.add(exitBtn);

        panel.add(settingsCard, BorderLayout.CENTER);

        return panel;
    }

    // ==================== ANALYSIS LOGIC ====================
    private void performAnalysis() {
        if (analyzer.getFileCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Please upload at least one resume file first.",
                    "No Files", JOptionPane.WARNING_MESSAGE);
            cardLayout.show(mainContentPanel, "upload");
            return;
        }

        String jobDesc = jobDescArea.getText().trim();
        if (jobDesc.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a job description first.",
                    "No Job Description", JOptionPane.WARNING_MESSAGE);
            cardLayout.show(mainContentPanel, "jobdesc");
            return;
        }

        analyzer.setJobDescription("Position", jobDesc);

        // Show dashboard and run analysis with progress
        cardLayout.show(mainContentPanel, "dashboard");

        // Run in background thread
        SwingWorker<Void, Integer> worker = new SwingWorker<>() {
            List<RankingSystem.CandidateResult> results;

            @Override
            protected Void doInBackground() {
                results = analyzer.analyzeAll(analysisProgressBar);
                return null;
            }

            @Override
            protected void done() {
                if (results != null && !results.isEmpty()) {
                    updateDashboardCards(results.get(0));
                    updateRankingTable();
                    updateResultsPanel(results);

                    // Show best candidate
                    RankingSystem.CandidateResult best = analyzer.getRankingSystem().getBestCandidate();
                    if (best != null && results.size() > 1) {
                        JOptionPane.showMessageDialog(DashboardUI.this,
                                "Analysis Complete!\n\n"
                                        + "Best Candidate: " + best.getName() + "\n"
                                        + "Score: " + String.format("%.1f%%", best.getOverallScore()) + "\n"
                                        + "Status: " + ScoreCalculator.getShortStatus(best.getOverallScore()),
                                "Analysis Results ✓", JOptionPane.INFORMATION_MESSAGE);
                    } else if (best != null) {
                        JOptionPane.showMessageDialog(DashboardUI.this,
                                "Analysis Complete!\n\n"
                                        + "Candidate: " + best.getName() + "\n"
                                        + "Resume Score: " + String.format("%.1f%%", best.getResumeScore()) + "\n"
                                        + "ATS Score: " + String.format("%.1f%%", best.getAtsScore()) + "\n"
                                        + "Overall Score: " + String.format("%.1f%%", best.getOverallScore()) + "\n"
                                        + "Status: " + ScoreCalculator.getStatus(best.getOverallScore()),
                                "Analysis Results ✓", JOptionPane.INFORMATION_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(DashboardUI.this,
                            "Could not extract text from the uploaded file(s).\n"
                                    + "Please try TXT format or ensure the file is not empty.",
                            "Analysis Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void updateDashboardCards(RankingSystem.CandidateResult result) {
        // Score
        scoreLabel.setText(String.format("%.0f%%", result.getOverallScore()));
        if (result.getOverallScore() >= 70) scoreLabel.setForeground(GREEN);
        else if (result.getOverallScore() >= 50) scoreLabel.setForeground(ORANGE);
        else scoreLabel.setForeground(RED);

        // ATS Score
        int ats = (int) result.getAtsScore();
        atsScoreLabel.setText(ats + "%");
        atsProgressBar.setValue(ats);
        atsProgressBar.setString(ats + "%");
        if (ats >= 70) {
            atsProgressBar.setForeground(GREEN);
            atsScoreLabel.setForeground(GREEN);
        } else if (ats >= 50) {
            atsProgressBar.setForeground(ORANGE);
            atsScoreLabel.setForeground(ORANGE);
        } else {
            atsProgressBar.setForeground(RED);
            atsScoreLabel.setForeground(RED);
        }

        // Matched Skills
        if (result.getMatchedSkills().isEmpty()) {
            matchedSkillsArea.setText("No matching skills found");
        } else {
            matchedSkillsArea.setText(String.join("\n• ", "• " + String.join("\n• ", result.getMatchedSkills())));
        }

        // Missing Skills
        if (result.getMissingSkills().isEmpty()) {
            missingSkillsArea.setText("All required skills matched! ✓");
        } else {
            missingSkillsArea.setText(String.join("\n• ", "• " + String.join("\n• ", result.getMissingSkills())));
        }

        // Suggestions
        suggestionsArea.setText(String.join("\n\n", result.getSuggestions()));

        // File count
        fileCountLabel.setText("  📄 Files uploaded: " + analyzer.getFileCount());
    }

    private void updateRankingTable() {
        RankingSystem rs = analyzer.getRankingSystem();
        Object[][] data = rs.getTableData();
        String[] columns = rs.getColumnNames();

        rankingTable.setModel(new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        styleTable(rankingTable);
    }

    private void updateResultsPanel(List<RankingSystem.CandidateResult> results) {
        // Get results panel and update its children
        JPanel resultsPanel = (JPanel) mainContentPanel.getComponent(3); // "results" panel
        JPanel resultsContent = (JPanel) resultsPanel.getComponent(1); // grid

        if (results.isEmpty()) return;

        RankingSystem.CandidateResult r = results.get(0);

        // Update candidate info card
        JPanel candidateCard = (JPanel) resultsContent.getComponent(0);
        JPanel candidateContent = findContentPanel(candidateCard);
        if (candidateContent != null) {
            candidateContent.removeAll();
            candidateContent.setLayout(new GridLayout(4, 1, 0, 5));
            candidateContent.add(createInfoLabel("Candidate: " + r.getName()));
            candidateContent.add(createInfoLabel("File: " + r.getFileName()));
            candidateContent.add(createInfoLabel("Score: " + String.format("%.1f%%", r.getOverallScore())));
            candidateContent.add(createInfoLabel("Status: " + ScoreCalculator.getStatus(r.getOverallScore())));
            candidateContent.revalidate();
            candidateContent.repaint();
        }

        // Update education card
        JPanel eduCard = (JPanel) resultsContent.getComponent(1);
        JTextArea eduArea = findTextArea(eduCard);
        if (eduArea != null) {
            eduArea.setText(String.join("\n• ", "• " + String.join("\n• ", r.getEducation())));
        }

        // Update experience card
        JPanel expCard = (JPanel) resultsContent.getComponent(2);
        JTextArea expArea = findTextArea(expCard);
        if (expArea != null) {
            List<String> exp = r.getExperience();
            if (exp.size() > 8) exp = exp.subList(0, 8); // Limit display
            expArea.setText(String.join("\n• ", "• " + String.join("\n• ", exp)));
        }

        // Update all skills card
        JPanel skillsCard = (JPanel) resultsContent.getComponent(3);
        JTextArea skillsArea = findTextArea(skillsCard);
        if (skillsArea != null) {
            List<String> allSkills = SkillExtractor.extractSkills(
                    TextExtractor.extract(analyzer.getUploadedFiles().get(0)));
            if (allSkills.isEmpty()) {
                skillsArea.setText("No skills detected");
            } else {
                skillsArea.setText(String.join("\n• ", "• " + String.join("\n• ", allSkills)));
            }
        }
    }

    // ==================== FILE OPERATIONS ====================
    private void uploadSingle() {
        File file = FileUploader.selectSingleFile(this);
        if (file != null) {
            analyzer.addFile(file);
            fileListModel.addElement("📄 " + FileUploader.getFileDescription(file));
            fileCountLabel.setText("  📄 Files uploaded: " + analyzer.getFileCount());
            JOptionPane.showMessageDialog(this,
                    "File uploaded: " + file.getName(),
                    "Success ✓", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void uploadMultiple() {
        List<File> files = FileUploader.selectMultipleFiles(this);
        if (!files.isEmpty()) {
            analyzer.addFiles(files);
            for (File f : files) {
                fileListModel.addElement("📄 " + FileUploader.getFileDescription(f));
            }
            fileCountLabel.setText("  📄 Files uploaded: " + analyzer.getFileCount());
            JOptionPane.showMessageDialog(this,
                    files.size() + " file(s) uploaded successfully!",
                    "Success ✓", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearUploads() {
        analyzer.clearFiles();
        fileListModel.clear();
        fileCountLabel.setText("  📄 Files uploaded: 0");
    }

    private void selectBestCandidate() {
        RankingSystem.CandidateResult best = analyzer.getRankingSystem().getBestCandidate();
        if (best == null) {
            JOptionPane.showMessageDialog(this,
                    "No candidates to select. Please run analysis first.",
                    "No Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                "🏆 BEST CANDIDATE SELECTED 🏆\n\n"
                        + "Name: " + best.getName() + "\n"
                        + "Overall Score: " + String.format("%.1f%%", best.getOverallScore()) + "\n"
                        + "Resume Score: " + String.format("%.1f%%", best.getResumeScore()) + "\n"
                        + "ATS Score: " + String.format("%.1f%%", best.getAtsScore()) + "\n\n"
                        + "Matched Skills: " + String.join(", ", best.getMatchedSkills()) + "\n"
                        + "Missing Skills: " + String.join(", ", best.getMissingSkills()) + "\n\n"
                        + "Status: " + ScoreCalculator.getStatus(best.getOverallScore()),
                "Best Candidate ⭐", JOptionPane.INFORMATION_MESSAGE);
    }

    private void viewSelectedCandidate() {
        int row = rankingTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a candidate from the ranking table.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<RankingSystem.CandidateResult> ranked = analyzer.getRankingSystem().getRankedCandidates();
        if (row < ranked.size()) {
            RankingSystem.CandidateResult c = ranked.get(row);
            JOptionPane.showMessageDialog(this,
                    "📋 CANDIDATE DETAILS\n\n"
                            + "Name: " + c.getName() + "\n"
                            + "Overall Score: " + String.format("%.1f%%", c.getOverallScore()) + "\n"
                            + "Resume Score: " + String.format("%.1f%%", c.getResumeScore()) + "\n"
                            + "ATS Score: " + String.format("%.1f%%", c.getAtsScore()) + "\n\n"
                            + "Matched Skills: " + String.join(", ", c.getMatchedSkills()) + "\n"
                            + "Missing Skills: " + String.join(", ", c.getMissingSkills()) + "\n\n"
                            + "Status: " + ScoreCalculator.getStatus(c.getOverallScore()),
                    "Candidate: " + c.getName(), JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginUI login = new LoginUI();
                login.setVisible(true);
            });
        }
    }

    // ==================== HELPER METHODS ====================
    private JPanel createCard(String title, JComponent content, Color bgColor, Color accentColor) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 20));
                g2d.fill(new RoundRectangle2D.Double(3, 3, getWidth() - 4, getHeight() - 4, 16, 16));

                // Background
                g2d.setColor(bgColor);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 2, getHeight() - 2, 16, 16));

                // Accent bar
                g2d.setColor(accentColor);
                g2d.fillRoundRect(0, 0, getWidth() - 2, 4, 4, 4);
            }
        };
        card.setLayout(new BorderLayout(8, 8));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 12, 15));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(accentColor.darker());
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);

        return card;
    }

    private JPanel createRoundedPanel(Color bg) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(0, 0, 0, 15));
                g2d.fill(new RoundRectangle2D.Double(3, 3, getWidth() - 4, getHeight() - 4, 20, 20));
                g2d.setColor(bg);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 2, getHeight() - 2, 20, 20));
            }
        };
    }

    private JTextArea createStyledTextArea(Color textColor) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        area.setForeground(textColor.darker());
        area.setOpaque(false);
        area.setMargin(new Insets(5, 5, 5, 5));
        return area;
    }

    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel("  " + text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(TEXT_DARK);
        return label;
    }

    private JButton createSmallButton(String text, Color bgColor) {
        JButton btn = new JButton(text) {
            private boolean hover = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(hover ? bgColor.brighter() : bgColor);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                FontMetrics fm = g2d.getFontMetrics();
                g2d.setColor(TEXT_LIGHT);
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
            }

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) { hover = true; repaint(); setCursor(new Cursor(Cursor.HAND_CURSOR)); }
                    @Override
                    public void mouseExited(MouseEvent e) { hover = false; repaint(); setCursor(new Cursor(Cursor.DEFAULT_CURSOR)); }
                });
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(85, 32));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(41, 128, 185, 40));
        table.setSelectionForeground(TEXT_DARK);
        table.setBackground(CARD_WHITE);
        table.setFillsViewportHeight(true);

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(HEADER_START);
        header.setForeground(TEXT_LIGHT);
        header.setPreferredSize(new Dimension(0, 42));
        header.setReorderingAllowed(false);

        // Custom renderer for alternating rows
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? CARD_WHITE : new Color(245, 248, 250));
                }
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

                // Color status column
                if (column == 4 && value != null) {
                    String status = value.toString();
                    if (status.contains("Selected") || status.contains("★")) {
                        c.setForeground(GREEN);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if (status.contains("Shortlisted")) {
                        c.setForeground(BLUE);
                    } else if (status.contains("Review")) {
                        c.setForeground(ORANGE);
                    } else if (status.contains("Rejected")) {
                        c.setForeground(RED);
                    } else {
                        c.setForeground(TEXT_DARK);
                    }
                } else {
                    c.setForeground(TEXT_DARK);
                }

                return c;
            }
        });
    }

    private void addSettingsRow(JPanel panel, String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)));

        JLabel lbl = new JLabel("  " + label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(TEXT_DARK);
        row.add(lbl, BorderLayout.WEST);

        JLabel val = new JLabel(value + "  ");
        val.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        val.setForeground(TEXT_MUTED);
        row.add(val, BorderLayout.EAST);

        panel.add(row);
        panel.add(Box.createVerticalStrut(5));
    }

    // Helper to find content panel inside a card
    private JPanel findContentPanel(JPanel card) {
        for (Component c : card.getComponents()) {
            if (c instanceof JPanel) return (JPanel) c;
        }
        return null;
    }

    // Helper to find JTextArea inside a card (through scroll pane)
    private JTextArea findTextArea(JPanel card) {
        for (Component c : card.getComponents()) {
            if (c instanceof JScrollPane) {
                JScrollPane sp = (JScrollPane) c;
                Component view = sp.getViewport().getView();
                if (view instanceof JTextArea) return (JTextArea) view;
            }
            if (c instanceof JTextArea) return (JTextArea) c;
        }
        return null;
    }
}
