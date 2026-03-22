package com.resumeanalyzer;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * UserDatabase - Manages user credentials using HashMap.
 * Persists user data to a file for session persistence.
 */
public class UserDatabase {

    private Map<String, String> users; // username -> password
    private static final String DATA_FILE = "users.dat";
    private static UserDatabase instance;

    private UserDatabase() {
        users = new HashMap<>();
        loadUsers();
    }

    /**
     * Singleton instance getter.
     */
    public static synchronized UserDatabase getInstance() {
        if (instance == null) {
            instance = new UserDatabase();
        }
        return instance;
    }

    /**
     * Register a new user.
     * @return true if signup successful, false if username already exists.
     */
    public boolean signup(String username, String password) {
        if (username == null || username.trim().isEmpty()) return false;
        if (password == null || password.trim().isEmpty()) return false;
        if (users.containsKey(username.trim())) return false;

        users.put(username.trim(), password);
        saveUsers();
        return true;
    }

    /**
     * Authenticate a user.
     * @return true if credentials are valid.
     */
    public boolean login(String username, String password) {
        if (username == null || password == null) return false;
        String stored = users.get(username.trim());
        return stored != null && stored.equals(password);
    }

    /**
     * Check if a username already exists.
     */
    public boolean exists(String username) {
        return username != null && users.containsKey(username.trim());
    }

    /**
     * Get total registered user count.
     */
    public int getUserCount() {
        return users.size();
    }

    @SuppressWarnings("unchecked")
    private void loadUsers() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                users = (HashMap<String, String>) ois.readObject();
            } catch (Exception e) {
                users = new HashMap<>();
            }
        }
    }

    private void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            System.err.println("Error saving user data: " + e.getMessage());
        }
    }
}
