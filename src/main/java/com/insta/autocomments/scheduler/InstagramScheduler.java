package com.insta.autocomments.scheduler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.insta.autocomments.model.Comment;
import com.insta.autocomments.service.InstagramService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Component
public class InstagramScheduler {

    private static final Logger log = LoggerFactory.getLogger(InstagramScheduler.class);

    private final InstagramService instagramService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${instagram.media-id}")
    private String mediaId;

    @Value("${instagram.reply-message}")
    private String replyMessage;

    public InstagramScheduler(InstagramService instagramService) {
        this.instagramService = instagramService;
    }

//    @Scheduled(fixedRate = 60000) // Run every 60 seconds
    public void autoReplyWithDelay() {
        log.info("Scheduler started for mediaId: {}", mediaId);
        List<Comment> mediaComments =  instagramService.getMediaComments(mediaId);
        Path filePath = Paths.get("src/main/resources/csv/" + mediaId + ".json");

        try {
            Files.createDirectories(filePath.getParent());
            objectMapper.writeValue(filePath.toFile(), mediaComments);
            log.info("Comments written to file: {}", filePath);
        } catch (IOException e) {
            log.error("Failed to write comments to file", e);
            e.printStackTrace();
            return;
        }

        int maxPerHour = 50;
        int processed = 0;

        try {
            Comment[] commentIdsArray = objectMapper.readValue(filePath.toFile(), Comment[].class);
            for (Comment comment : commentIdsArray) {
                if (processed >= maxPerHour) {
                    log.info("Reached hourly limit of {} replies. Stopping this run.", maxPerHour);
                    break;
                }
                instagramService.replyToComment(comment.getId(), replyMessage);
                log.info("Replied to comment ID: {} and user name: {}", comment.getId(),comment.getUsername());
                processed++;
                Thread.sleep(72000);
            }
        } catch (Exception e) {
            log.error("Failed to read or reply to comments", e);
        }

        log.info("Scheduler completed for mediaId: {}", mediaId);

        // Delete the CSV file after completion
//        try {
//            Files.deleteIfExists(filePath); // filePath is of type Path
//            log.info("Deleted CSV file: {}", filePath);
//        } catch (IOException e) {
//            log.error("Failed to delete CSV file: {}", filePath, e);
//        }
    }

}
