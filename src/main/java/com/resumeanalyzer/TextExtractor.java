package com.resumeanalyzer;

import java.io.*;
import java.nio.file.Files;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * TextExtractor - Extracts plain text from various file formats.
 * Uses pure Java (no external libraries) for maximum compatibility.
 * 
 * Supports:
 * - TXT: Direct text read
 * - PDF: Basic text extraction from PDF streams
 * - DOCX: XML parsing from ZIP archive
 * - Images: Placeholder (requires Tesseract OCR installed separately)
 */
public class TextExtractor {

    /**
     * Extract text from a file based on its extension.
     */
    public static String extract(File file) {
        if (file == null || !file.exists()) {
            return "";
        }

        String name = file.getName().toLowerCase();

        try {
            if (name.endsWith(".txt")) {
                return extractFromTXT(file);
            } else if (name.endsWith(".pdf")) {
                return extractFromPDF(file);
            } else if (name.endsWith(".docx")) {
                return extractFromDOCX(file);
            } else if (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")) {
                return extractFromImage(file);
            }
        } catch (Exception e) {
            return "[Error extracting text: " + e.getMessage() + "]";
        }

        return "[Unsupported file format]";
    }

    /**
     * Read plain text file directly.
     */
    public static String extractFromTXT(File file) throws IOException {
        return new String(Files.readAllBytes(file.toPath()));
    }

    /**
     * Extract text from PDF using pure Java stream parsing.
     * Handles basic text-based PDFs by reading text streams.
     */
    public static String extractFromPDF(File file) throws IOException {
        byte[] data = Files.readAllBytes(file.toPath());
        String raw = new String(data, "ISO-8859-1");
        StringBuilder text = new StringBuilder();

        // Parse text between BT (Begin Text) and ET (End Text) operators
        int pos = 0;
        while (pos < raw.length()) {
            int btStart = raw.indexOf("BT", pos);
            if (btStart < 0) break;
            int etEnd = raw.indexOf("ET", btStart);
            if (etEnd < 0) break;

            String block = raw.substring(btStart, etEnd);
            // Extract text from Tj and TJ operators
            extractTjText(block, text);

            pos = etEnd + 2;
        }

        String result = text.toString().trim();

        // Fallback: try to extract readable strings from the binary data
        if (result.isEmpty()) {
            result = extractReadableStrings(raw);
        }

        if (result.trim().isEmpty()) {
            return "[PDF text extraction limited without Apache PDFBox.\n"
                    + "For best results, please convert your PDF to TXT format.\n"
                    + "File: " + file.getName() + "]";
        }

        return result;
    }

    /**
     * Extract text from DOCX by reading the document.xml inside the ZIP archive.
     * DOCX files are ZIP archives containing XML files.
     */
    public static String extractFromDOCX(File file) throws IOException {
        StringBuilder text = new StringBuilder();

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(file))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.getName().equals("word/document.xml")) {
                    // Read the XML content
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    byte[] buffer = new byte[4096];
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        baos.write(buffer, 0, len);
                    }
                    String xml = baos.toString("UTF-8");

                    // Strip XML tags and extract text content
                    // Text in DOCX is within <w:t> tags
                    int idx = 0;
                    while (idx < xml.length()) {
                        int tagStart = xml.indexOf("<w:t", idx);
                        if (tagStart < 0) break;

                        int contentStart = xml.indexOf(">", tagStart);
                        if (contentStart < 0) break;
                        contentStart++;

                        int contentEnd = xml.indexOf("</w:t>", contentStart);
                        if (contentEnd < 0) break;

                        text.append(xml, contentStart, contentEnd);

                        // Check if next tag is a paragraph end
                        int nextTag = xml.indexOf("<", contentEnd);
                        if (nextTag >= 0) {
                            String nextTagStr = xml.substring(nextTag, Math.min(nextTag + 10, xml.length()));
                            if (nextTagStr.startsWith("</w:p")) {
                                text.append("\n");
                            } else {
                                text.append(" ");
                            }
                        }

                        idx = contentEnd + 6;
                    }
                    break;
                }
                zis.closeEntry();
            }
        }

        String result = text.toString().trim();
        if (result.isEmpty()) {
            return "[Could not extract text from DOCX.\n"
                    + "Please try converting to TXT format.\n"
                    + "File: " + file.getName() + "]";
        }

        return result;
    }

    /**
     * Image text extraction placeholder.
     * Full OCR requires Tesseract to be installed on the system.
     */
    public static String extractFromImage(File file) {
        return "[Image OCR requires Tesseract to be installed.\n"
                + "Please convert your image resume to TXT format for best results.\n"
                + "File: " + file.getName() + "]";
    }

    // ============ Helper Methods ============

    /**
     * Extract text from PDF Tj and TJ operators within a text block.
     */
    private static void extractTjText(String block, StringBuilder result) {
        // Handle Tj operator: (text) Tj
        int pos = 0;
        while (pos < block.length()) {
            int parenStart = block.indexOf("(", pos);
            if (parenStart < 0) break;

            int parenEnd = findClosingParen(block, parenStart);
            if (parenEnd < 0) break;

            String text = block.substring(parenStart + 1, parenEnd);
            // Decode escaped characters
            text = text.replace("\\(", "(")
                       .replace("\\)", ")")
                       .replace("\\\\", "\\")
                       .replace("\\n", "\n")
                       .replace("\\r", "\r");

            // Filter out non-printable characters
            StringBuilder clean = new StringBuilder();
            for (char c : text.toCharArray()) {
                if (c >= 32 && c < 127 || c == '\n' || c == '\r' || c == '\t') {
                    clean.append(c);
                }
            }

            if (clean.length() > 0) {
                result.append(clean);
                // Add space between text segments
                int afterParen = parenEnd + 1;
                if (afterParen < block.length()) {
                    String after = block.substring(afterParen).trim();
                    if (after.startsWith("Tj") || after.startsWith("TJ")) {
                        result.append(" ");
                    }
                }
            }

            pos = parenEnd + 1;
        }
    }

    /**
     * Find matching closing parenthesis, handling escapes.
     */
    private static int findClosingParen(String s, int openPos) {
        int depth = 0;
        for (int i = openPos; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\') {
                i++; // skip escaped char
                continue;
            }
            if (c == '(') depth++;
            if (c == ')') {
                depth--;
                if (depth == 0) return i;
            }
        }
        return -1;
    }

    /**
     * Extract readable ASCII strings from binary data as a fallback.
     */
    private static String extractReadableStrings(String raw) {
        StringBuilder result = new StringBuilder();
        StringBuilder current = new StringBuilder();

        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c >= 32 && c < 127) {
                current.append(c);
            } else {
                if (current.length() > 4) {
                    String word = current.toString().trim();
                    // Filter out PDF operators and hex strings
                    if (!word.matches(".*[<>{}\\[\\]/].*") && word.length() > 4
                            && !word.matches(".*\\d{5,}.*")) {
                        result.append(word).append(" ");
                    }
                }
                current.setLength(0);
            }
        }

        return result.toString().trim();
    }
}
