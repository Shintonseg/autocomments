package com.insta.autocomments.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.insta.autocomments.model.Comment;
import com.insta.autocomments.model.MediaComments;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@Slf4j
@Service
public class InstagramService {

    @Value("${instagram.graph.base-url}")
    private String graphBaseUrl;

    @Value("${instagram.access-token}")
    private String accessToken;

    @Value("${instagram.reply-message}")
    private String replyMessage;

    private final Path jsonPath = Paths.get("src/main/resources/comments.json");

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();


    public List<Comment> getMediaComments(String mediaId) {
        String url = String.format("%s/%s/comments?fields=id,text,username&access_token=%s", graphBaseUrl, mediaId, accessToken);
        MediaComments response = restTemplate.getForObject(url, MediaComments.class);
        fetchAndSaveComments(response);
        return response.getData();
    }

    public void fetchAndSaveComments(MediaComments response) {
        if (response == null || response.getData() == null) {
            log.warn("No comments received.");
            return;
        }

        List<Comment> comments = response.getData();
        log.info("Fetched {} comments.", comments.size());

        try {
            Files.createDirectories(jsonPath.getParent());
            List<Comment> existing = new ArrayList<>();

            if (!Files.exists(jsonPath) || Files.size(jsonPath) == 0) {
                Files.writeString(jsonPath, "[]", StandardOpenOption.CREATE);
            }
            if (Files.exists(jsonPath)) {
                existing = objectMapper.readValue(jsonPath.toFile(), new TypeReference<>() {});
            }

            existing.addAll(comments);
            objectMapper.writeValue(jsonPath.toFile(), existing);
            log.info("Comments saved to JSON.");
        } catch (IOException e) {
            log.error("Error saving comments to JSON", e);
        }

//        replyToEligibleComments();
    }

    public void replyToComment(String commentId, String message) {
        try {
            String url = String.format("%s/%s/replies?access_token=%s", graphBaseUrl, commentId, accessToken);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> body = new HashMap<>();
            body.put("message", message);

            HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

            restTemplate.postForEntity(url, request, String.class);
            log.info("Replied to commentId: {}", commentId);
        } catch (Exception e) {
            log.error("Error replying to commentId: {}", commentId, e);
        }
    }

    public void replyToEligibleComments() {
        if (!Files.exists(jsonPath)) {
            log.warn("JSON file not found. Skipping replies.");
            return;
        }

        List<Comment> remaining = new ArrayList<>();
        int repliesSent = 0;

        try {
            List<Comment> comments = objectMapper.readValue(jsonPath.toFile(), new TypeReference<>() {});
            for (Comment comment : comments) {
                if ("Location".equalsIgnoreCase(comment.getText().trim()) && repliesSent < 50) {
                    replyToComment(comment.getId(), replyMessage);
                    repliesSent++;
                    Thread.sleep(15000);
                } else {
                    remaining.add(comment);
                }
            }

            objectMapper.writeValue(jsonPath.toFile(), remaining);
            log.info("JSON updated after removing replied comments.");
        } catch (Exception e) {
            log.error("Error processing replies from JSON", e);
        }

        replyToCustomComments();
    }

    public void replyToCustomComments() {
        if (!Files.exists(jsonPath)) {
            log.warn("JSON file not found. No comments to reply.");
            return;
        }

        List<Comment> remaining = new ArrayList<>();
        Scanner scanner = new Scanner(System.in);

        try {
            List<Comment> comments = objectMapper.readValue(jsonPath.toFile(), new TypeReference<>() {});
            int count = 0;

            for (Comment comment : comments) {
                System.out.printf("Comment by @%s: \"%s\"%n", comment.getUsername(), comment.getText());
                System.out.print("Enter your reply (leave blank to skip): ");
                String reply = scanner.nextLine();

                if (reply != null && !reply.isBlank()) {
                    replyToComment(comment.getId(), reply.trim());
                    count++;

                    if (count % 5 == 0) {
                        log.info("Sleeping for 60 seconds to avoid hitting API limits...");
                        Thread.sleep(60000);
                    }
                } else {
                    remaining.add(comment);
                }
            }

            objectMapper.writeValue(jsonPath.toFile(), remaining);
            log.info("Finished replying to comments. Remaining: {}", remaining.size());

        } catch (IOException | InterruptedException e) {
            log.error("Error during custom reply processing", e);
        }
    }

    public List<Comment> getPendingComments() {
        if (!Files.exists(jsonPath)) return Collections.emptyList();
        try {
            return objectMapper.readValue(jsonPath.toFile(), new TypeReference<>() {});
        } catch (IOException e) {
            log.error("Error reading comments from JSON", e);
            return Collections.emptyList();
        }
    }

    public void processReplies(Map<String, String> replies) {
        if (!Files.exists(jsonPath)) return;

        List<Comment> remaining = new ArrayList<>();

        try {
            List<Comment> comments = objectMapper.readValue(jsonPath.toFile(), new TypeReference<>() {});

            for (Comment comment : comments) {
                String reply = replies.get(comment.getId());
                if (reply != null && !reply.isBlank()) {
                    replyToComment(comment.getId(), reply);
                } else {
                    remaining.add(comment);
                }
            }

            objectMapper.writeValue(jsonPath.toFile(), remaining);
        } catch (IOException e) {
            log.error("Error processing reply map", e);
        }
    }
}