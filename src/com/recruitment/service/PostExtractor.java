
package com.recruitment.service;

import com.recruitment.model.LinkedInPost;
import java.time.OffsetDateTime;
import java.time.Duration;
import java.util.*;
import java.util.regex.*;

public class PostExtractor {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile(
            "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"
        );

    public boolean isRelevant(
            LinkedInPost post, String role, String type) {

        String content = (
            post.job + " " +
            post.content + " " +
            post.location
        ).toLowerCase(Locale.ROOT);

        String normalized = content.replaceAll("[^a-z0-9]", "");
        String selectedRole =
            role.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");

        boolean roleMatch = normalized.contains(selectedRole);

        boolean typeMatch =
            type.equalsIgnoreCase("ALL") ||
            content.contains(type.toLowerCase(Locale.ROOT));

        boolean usMatch = isUSBased(content);

        boolean recent = isRecent(post.postedAt);

        return roleMatch && typeMatch && usMatch && recent;
    }

    public boolean isUSBased(String content) {

        if (content == null) return false;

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

    private boolean isRecent(OffsetDateTime postedAt) {

        // Missing date is not proof that a post is recent.
        if (postedAt == null) return false;

        Duration age =
            Duration.between(postedAt, OffsetDateTime.now());

        return !age.isNegative() && age.toHours() < 24;
    }

    public List<String> extractEmails(String text) {

        List<String> emails = new ArrayList<>();

        if (text == null) return emails;

        Matcher matcher = EMAIL_PATTERN.matcher(text);

        while (matcher.find()) {
            emails.add(matcher.group());
        }

        return emails;
    }
}
