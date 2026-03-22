package com.resumeanalyzer;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * FileUploader - Handles file selection using JFileChooser.
 * Supports TXT, PDF, DOCX, JPG, PNG, JPEG files.
 */
public class FileUploader {

    private static final FileNameExtensionFilter ALL_FILTER =
            new FileNameExtensionFilter("All Supported Files (*.txt, *.pdf, *.docx, *.jpg, *.png)",
                    "txt", "pdf", "docx", "jpg", "jpeg", "png");

    private static final FileNameExtensionFilter TXT_FILTER =
            new FileNameExtensionFilter("Text Files (*.txt)", "txt");

    private static final FileNameExtensionFilter PDF_FILTER =
            new FileNameExtensionFilter("PDF Files (*.pdf)", "pdf");

    private static final FileNameExtensionFilter DOCX_FILTER =
            new FileNameExtensionFilter("Word Documents (*.docx)", "docx");

    private static final FileNameExtensionFilter IMAGE_FILTER =
            new FileNameExtensionFilter("Image Files (*.jpg, *.png, *.jpeg)", "jpg", "jpeg", "png");

    /**
     * Open file chooser for single file selection.
     * @return selected File or null if cancelled.
     */
    public static File selectSingleFile(java.awt.Component parent) {
        JFileChooser chooser = createChooser(false);
        int result = chooser.showOpenDialog(parent);
        if (result == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile();
        }
        return null;
    }

    /**
     * Open file chooser for multiple file selection.
     * @return list of selected Files (may be empty).
     */
    public static List<File> selectMultipleFiles(java.awt.Component parent) {
        JFileChooser chooser = createChooser(true);
        int result = chooser.showOpenDialog(parent);
        if (result == JFileChooser.APPROVE_OPTION) {
            File[] files = chooser.getSelectedFiles();
            return files != null ? Arrays.asList(files) : new ArrayList<>();
        }
        return new ArrayList<>();
    }

    /**
     * Create configured JFileChooser.
     */
    private static JFileChooser createChooser(boolean multiSelect) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Resume File(s)");
        chooser.setMultiSelectionEnabled(multiSelect);
        chooser.setAcceptAllFileFilterUsed(false);

        chooser.addChoosableFileFilter(ALL_FILTER);
        chooser.addChoosableFileFilter(TXT_FILTER);
        chooser.addChoosableFileFilter(PDF_FILTER);
        chooser.addChoosableFileFilter(DOCX_FILTER);
        chooser.addChoosableFileFilter(IMAGE_FILTER);

        chooser.setFileFilter(ALL_FILTER);
        return chooser;
    }

    /**
     * Get a user-friendly description of a file.
     */
    public static String getFileDescription(File file) {
        if (file == null) return "No file";
        String name = file.getName();
        long sizeKB = file.length() / 1024;
        return name + " (" + sizeKB + " KB)";
    }
}
