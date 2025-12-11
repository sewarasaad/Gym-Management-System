package com.example.fitness;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The {@code ContentManagement} class provides functionalities
 * to manage articles, including:
 * <ul>
 *   <li>Displaying all articles</li>
 *   <li>Adding new articles</li>
 *   <li>Editing articles by their IDs</li>
 *   <li>Deleting articles by their IDs</li>
 * </ul>
 * <p>
 * This class reads and writes data from/to a file defined in {@link Main#ARTICLES_FILE}.
 * </p>
 */
public class ContentManagement {

    /**
     * Logger instance for the {@code ContentManagement} class.
     */
    private static final Logger logger = Logger.getLogger(ContentManagement.class.getName());

    /**
     * Displays the content management menu and handles user interactions
     * to manage articles (print, add, edit, and delete).
     * This method runs in a loop until the user selects the option to
     * return to the dashboard.
     *
     * @param username the username of the current user (used when adding new articles)
     */
    public static void manageContent(String username) {
        Scanner scanner = new Scanner(System.in);
        int choice;

        while (true) {
            // Display content management options
            logger.log(Level.INFO, "\u001B[36m------ Content Management ------\u001B[0m\n" +
                    "\u001B[32m1. Print All Articles\n" +
                    "2. Add New Article\n" +
                    "3. Edit Article by ID\n" +
                    "4. Delete Article by ID\n" +
                    "5. Back to Dashboard\u001B[0m");

            logger.log(Level.INFO, "\u001B[32mPlease select an option: \u001B[0m");
            try {
                choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1:
                        printAllArticles();
                        break;
                    case 2:
                        addNewArticle(username);
                        break;
                    case 3:
                        editArticleById();
                        break;
                    case 4:
                        deleteArticleById();
                        break;
                    case 5:
                        logger.log(Level.INFO, "\u001B[33mReturning to Dashboard...\u001B[0m");
                        return;  // Exit the loop
                    default:
                        logger.log(Level.WARNING, "\u001B[31mInvalid option. Please select a valid option.\u001B[0m");
                        break;
                }
            } catch (NumberFormatException e) {
                logger.log(Level.WARNING, "\u001B[31mInvalid input! Please enter a number.\u001B[0m");
            }
        }
    }

    /**
     * Reads and prints all articles from the file specified by {@link Main#ARTICLES_FILE}.
     * Each article is displayed with its ID and title.
     * If no articles are found, a warning is logged.
     */
    private static void printAllArticles() {
        try (BufferedReader reader = new BufferedReader(new FileReader(Main.ARTICLES_FILE))) {
            String line;
            boolean found = false;

            // Read each line and parse article details
            while ((line = reader.readLine()) != null) {
                String[] articleDetails = line.split(",");
                // Check if line has enough comma-separated values
                if (articleDetails.length >= 5) {
                    found = true;
                    logger.log(Level.INFO, "\u001B[32mID: {0} - Title: {1}\u001B[0m",
                            new Object[]{articleDetails[0], articleDetails[1]});
                }
            }

            if (!found) {
                logger.log(Level.WARNING, "\u001B[31mNo articles available.\u001B[0m");
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "\u001B[31mError reading articles file: {0}\u001B[0m", e.getMessage());
        }
    }

    /**
     * Prompts the user to create a new article by providing a title and content.
     * The method:
     * <ul>
     *   <li>Generates a unique article ID via {@link #generateArticleId()}</li>
     *   <li>Records the current date as the publish date</li>
     *   <li>Saves the article to {@link Main#ARTICLES_FILE}</li>
     * </ul>
     *
     * @param username the username of the author creating the article
     */
    private static void addNewArticle(String username) {
        Scanner scanner = new Scanner(System.in);

        logger.log(Level.INFO, "\u001B[32mEnter the article title: \u001B[0m");
        String title = scanner.nextLine();

        logger.log(Level.INFO, "\u001B[32mEnter the article content: \u001B[0m");
        String content = scanner.nextLine();

        // Get the current date
        String publishDate = java.time.LocalDate.now().toString();

        // Generate unique ID for article
        String articleId = generateArticleId();

        // Write article to file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(Main.ARTICLES_FILE, true))) {
            writer.write(articleId + "," + title + "," + username + "," + publishDate + "," + content);
            writer.newLine();
            logger.log(Level.INFO, "\u001B[32mArticle created successfully with ID: {0}\u001B[0m", articleId);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "\u001B[31mError saving article: {0}\u001B[0m", e.getMessage());
        }
    }

    /**
     * Prompts the user for the ID of the article to edit, and the new content for that article.
     * Searches the {@link Main#ARTICLES_FILE} for a matching article ID. If found:
     * <ul>
     *   <li>Updates the article's content</li>
     *   <li>Overwrites the file with updated data</li>
     * </ul>
     * If not found, a warning is logged.
     */
    private static void editArticleById() {
        logger.log(Level.INFO, "\u001B[32mEnter the ID of the article to edit: \u001B[0m");
        Scanner scanner = new Scanner(System.in);
        String id = scanner.nextLine();

        logger.log(Level.INFO, "\u001B[32mEnter the new content for article ID {0}: \u001B[0m", id);
        String newContent = scanner.nextLine();

        try {
            File file = new File(Main.ARTICLES_FILE);
            List<String> updatedLines = new ArrayList<>();
            boolean found = false;

            // Read existing file
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",", 5);
                    // If we match the article ID, replace the content
                    if (parts[0].equals(id)) {
                        updatedLines.add(parts[0] + "," + parts[1] + ","
                                + parts[2] + "," + parts[3] + "," + newContent);
                        found = true;
                    } else {
                        updatedLines.add(line);
                    }
                }
            }

            if (!found) {
                logger.log(Level.WARNING, "\u001B[31mArticle ID {0} not found.\u001B[0m", id);
                return;
            }

            // Write updated articles back to file
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (String updatedLine : updatedLines) {
                    writer.write(updatedLine);
                    writer.newLine();
                }
            }

            logger.log(Level.INFO, "\u001B[34mArticle ID {0} updated!\nNew Content: {1}\u001B[0m",
                    new Object[]{id, newContent});
        } catch (IOException e) {
            logger.log(Level.SEVERE, "\u001B[31mError editing article: {0}\u001B[0m", e.getMessage());
        }
    }

    /**
     * Generates a unique article ID. This implementation uses
     * the current system time in milliseconds, but could be replaced
     * with a UUID or any other strategy if needed.
     *
     * @return a {@code String} representing a unique article ID
     */
    private static String generateArticleId() {
        return String.valueOf(System.currentTimeMillis());
    }

    /**
     * Prompts the user for the ID of the article to delete.
     * Searches {@link Main#ARTICLES_FILE} for a matching article ID.
     * If found:
     * <ul>
     *   <li>Removes the article from the file</li>
     *   <li>Overwrites the file with updated data</li>
     * </ul>
     * Logs a warning if the article is not found.
     */
    private static void deleteArticleById() {
        logger.log(Level.INFO, "\u001B[31mEnter the ID of the article to delete: \u001B[0m");
        Scanner scanner = new Scanner(System.in);
        String id = scanner.nextLine();

        try {
            File file = new File(Main.ARTICLES_FILE);
            List<String> updatedLines = new ArrayList<>();
            boolean found = false;

            // Read existing file
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    // Skip the line if it starts with the matching ID
                    if (!line.startsWith(id + ",")) {
                        updatedLines.add(line);
                    } else {
                        found = true;
                    }
                }
            }

            if (!found) {
                logger.log(Level.WARNING, "\u001B[31mArticle ID {0} not found.\u001B[0m", id);
                return;
            }

            // Write updated articles back to file
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (String updatedLine : updatedLines) {
                    writer.write(updatedLine);
                    writer.newLine();
                }
            }

            logger.log(Level.INFO, "\u001B[34mArticle ID {0} deleted successfully!\u001B[0m", id);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "\u001B[31mError deleting article: {0}\u001B[0m", e.getMessage());
        }
    }

}