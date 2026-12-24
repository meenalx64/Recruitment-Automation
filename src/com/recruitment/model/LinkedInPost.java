
package com.recruitment.model;

import java.time.OffsetDateTime;

public class LinkedInPost {

    public String author;
    public String company;
    public String job;
    public String location;
    public String content;
    public String url;
    public OffsetDateTime postedAt;

    public LinkedInPost(String author, String company,
                        String job, String location,
                        String content, String url,
                        OffsetDateTime postedAt) {

        this.author = author;
        this.company = company;
        this.job = job;
        this.location = location;
        this.content = content;
        this.url = url;
        this.postedAt = postedAt;
    }
}
