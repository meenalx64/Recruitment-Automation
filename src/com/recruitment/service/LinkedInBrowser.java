
package com.recruitment.service;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class LinkedInBrowser {

    private static final String PROFILE_PATH =
        "D:\\Meenal\\AutomaticLinkedinLogin\\linkedin-selenium-profile";

    private WebDriver driver;

    public List<String> searchPosts(
            String role, String employmentType) throws Exception {

        Set<String> posts = new LinkedHashSet<>();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--user-data-dir=" + PROFILE_PATH);
        options.addArguments("--no-first-run");
        options.addArguments("--no-default-browser-check");

        driver = new ChromeDriver(options);

        try {
            driver.get("https://www.linkedin.com/feed/");
            Thread.sleep(5000);

            System.out.println("Checking LinkedIn login...");

            long start = System.currentTimeMillis();

            while (driver.getCurrentUrl().contains("/login") ||
                   driver.getCurrentUrl().contains("/checkpoint")) {

                if (System.currentTimeMillis() - start > 180000) {
                    throw new Exception("LinkedIn login timed out.");
                }

                System.out.println("Please log in to LinkedIn.");
                Thread.sleep(3000);
            }

            // Build search query dynamically
            String query = role.trim() + " USA";

            if (!employmentType.equalsIgnoreCase("ALL")) {
                query += " " + employmentType;
            }

            String encoded = URLEncoder.encode(
                query, StandardCharsets.UTF_8
            );

            String searchUrl =
                "https://www.linkedin.com/search/results/content/?keywords="
                + encoded;

            System.out.println("Searching for: " + query);

            driver.get(searchUrl);
            Thread.sleep(8000);

            JavascriptExecutor js =
                (JavascriptExecutor) driver;

            // Extract visible feed posts
            for (int i = 0; i < 8; i++) {

                Object result = js.executeScript(
                    "let text = document.body.innerText;" +
                    "let markers = [...text.matchAll(/(?:^|\\\\n)Feed post(?:\\\\n|$)/g)];" +
                    "let output = [];" +
                    "for(let j=0; j<markers.length; j++) {" +
                    " let begin = markers[j].index + markers[j][0].length;" +
                    " let end = j+1 < markers.length ? markers[j+1].index : text.length;" +
                    " let post = text.substring(begin,end).trim();" +
                    " if(post.length > 40) output.push(post);" +
                    "}" +
                    "return output;"
                );

                if (result instanceof List<?>) {
                    for (Object item : (List<?>) result) {
                        String post = String.valueOf(item).trim();

                        if (post.length() > 40) {
                            posts.add(post);
                        }
                    }
                }

                js.executeScript(
                    "window.scrollTo(0, document.body.scrollHeight);"
                );

                Thread.sleep(2500);
            }

            System.out.println("Posts extracted: " + posts.size());

            return new ArrayList<>(posts);

        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }
}
