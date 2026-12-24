
package com.recruitment;

import com.recruitment.service.PostExtractor;
import com.recruitment.service.EmailSender;
import com.recruitment.service.LinkedInBrowser;

import java.util.*;
import java.util.regex.Pattern;
import java.nio.file.Files;
import java.nio.file.Path;

public class RecruitmentAutomation {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.println("======================================");
        System.out.println("   RECRUITMENT AUTOMATION SYSTEM");
        System.out.println("======================================");

        System.out.print("Enter Job Role: ");
        String role = sc.nextLine().trim();

        if (role.isEmpty()) {
            System.out.println("Job role cannot be empty.");
            return;
        }

        System.out.println("\nSelect Employment Type:");
        System.out.println("1. C2C");
        System.out.println("2. W2");
        System.out.println("3. Full-Time");
        System.out.println("4. All");

        System.out.print("Enter choice: ");

        int choice;

        try {
            choice = Integer.parseInt(sc.nextLine().trim());
        } catch (Exception e) {
            System.out.println("Invalid choice.");
            return;
        }

        String type;

        switch (choice) {
            case 1:
                type = "C2C";
                break;
            case 2:
                type = "W2";
                break;
            case 3:
                type = "Full-Time";
                break;
            case 4:
                type = "ALL";
                break;
            default:
                System.out.println("Invalid choice.");
                return;
        }

        // Search and extract LinkedIn posts.
        LinkedInBrowser browser = new LinkedInBrowser();

        List<String> posts = browser.searchPosts(role,type);

        if (posts.isEmpty()) {
            System.out.println(
                "\nNo posts were extracted from LinkedIn."
            );
            return;
        }

        PostExtractor extractor = new PostExtractor();

        Set<String> uniqueEmails = new LinkedHashSet<>();

        int relevantPosts = 0;

        System.out.println("\nFiltering extracted posts...");

        for (String post : posts) {

            boolean roleMatch = matchesRole(post, role);
            boolean typeMatch = matchesType(post, type);
            boolean usMatch = isUSBased(post);

            if (roleMatch && typeMatch && usMatch) {

                relevantPosts++;

                System.out.println("\nRelevant post found.");

                List<String> emails =
                    extractor.extractEmails(post);

                for (String email : emails) {
                    uniqueEmails.add(email.toLowerCase(Locale.ROOT));
                }
            }
        }

        System.out.println("\n========== FILTER RESULTS ==========");
        System.out.println("Posts extracted: " + posts.size());
        System.out.println("Relevant posts: " + relevantPosts);
        System.out.println("Recruiter emails: " + uniqueEmails.size());

        if (relevantPosts == 0) {
            System.out.println("No relevant posts found.");
            return;
        }

        if (uniqueEmails.isEmpty()) {
            System.out.println(
                "Relevant posts found, but no email addresses detected."
            );
            return;
        }

        // Save extracted recruiter email addresses.
        Files.write(
            Path.of("relevant_recruiters.txt"),
            uniqueEmails
        );

        // Send emails using the existing EmailSender.
        System.out.println("\nSending emails...");

        EmailSender sender = new EmailSender();

        for (String email : uniqueEmails) {

            try {
                sender.sendEmail(
                    email,
                    role + " - Job Opportunity",
                    "Hello,\n\n" +
                    "I am reaching out regarding a " + role +
                    " opportunity.\n" +
                    "Please let me know if you have any suitable requirements.\n\n" +
                    "Regards"
                );

                System.out.println("Email sent to: " + email);

            } catch (Exception e) {

                System.out.println(
                    "Failed: " + email + " - " + e.getMessage()
                );
            }
        }

        System.out.println("\nAutomation completed.");
    }

    private static boolean matchesRole(
            String post, String role) {

        String normalizedPost =
            post.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");

        String normalizedRole =
            role.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");

        return normalizedPost.contains(normalizedRole);
    }

    private static boolean matchesType(
            String post, String type) {

        if (type.equals("ALL")) {
            return true;
        }

        String text = post.toLowerCase(Locale.ROOT);

        switch (type) {

            case "C2C":
                return Pattern.compile(
                    "\\bc\\s*2\\s*c\\b|\\bcorp\\s*to\\s*corp\\b"
                ).matcher(text).find();

            case "W2":
                return Pattern.compile(
                    "\\bw\\s*2\\b"
                ).matcher(text).find();

            case "Full-Time":
                return Pattern.compile(
                    "\\bfull[- ]?time\\b"
                ).matcher(text).find();

            default:
                return false;
        }
    }

    private static boolean isUSBased(String content) {

        if (content == null) {
            return false;
        }

        String text = content.toLowerCase(Locale.ROOT);

        String[] usStates = {
            "alabama", "alaska", "arizona", "arkansas",
            "california", "colorado", "connecticut", "delaware",
            "florida", "georgia", "hawaii", "idaho",
            "illinois", "indiana", "iowa", "kansas",
            "kentucky", "louisiana", "maine", "maryland",
            "massachusetts", "michigan", "minnesota",
            "mississippi", "missouri", "montana", "nebraska",
            "nevada", "new hampshire", "new jersey",
            "new mexico", "new york", "north carolina",
            "north dakota", "ohio", "oklahoma", "oregon",
            "pennsylvania", "rhode island", "south carolina",
            "south dakota", "tennessee", "texas", "utah",
            "vermont", "virginia", "washington",
            "west virginia", "wisconsin", "wyoming"
        };

        for (String state : usStates) {

            Pattern pattern = Pattern.compile(
                "\\b" + Pattern.quote(state) + "\\b",
                Pattern.CASE_INSENSITIVE
            );

            if (pattern.matcher(text).find()) {
                return true;
            }
        }

        return false;
    }
}
