package com.insta.autocomments.service;

import com.insta.autocomments.model.Comment;
import com.insta.autocomments.model.MediaComments;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InstagramService {

    @Value("${instagram.graph.base-url}")
    private String graphBaseUrl;

    @Value("${instagram.access-token}")
    private String accessToken;

    private final RestTemplate restTemplate = new RestTemplate();

    public List<Comment> getMediaComments(String mediaId) {
        String url = String.format("%s/%s/comments?fields=id,text,username&access_token=%s", graphBaseUrl, mediaId, accessToken);
        MediaComments response = restTemplate.getForObject(url, MediaComments.class);
        List<Comment> mediaComments = response.getData();
        List<String> commentIds = new ArrayList<>();
        mediaComments.forEach(comment -> commentIds.add(comment.getId()));
        return mediaComments;
    }

    public void replyToComment(String commentId, String message) {
        String url = String.format("%s/%s/replies?access_token=%s", graphBaseUrl, commentId, accessToken);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = new HashMap<>();
        body.put("message", message);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        restTemplate.postForEntity(url, request, String.class);
    }


}
