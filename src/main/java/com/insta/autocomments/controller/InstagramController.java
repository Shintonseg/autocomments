package com.insta.autocomments.controller;

import com.insta.autocomments.model.Comment;
import com.insta.autocomments.service.InstagramService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/instagram")
public class InstagramController {

    private final InstagramService instagramService;

    public InstagramController(InstagramService instagramService) {
        this.instagramService = instagramService;
    }

    @GetMapping("/comments/{mediaId}")
    public ResponseEntity<List<Comment>> getComments(@PathVariable String mediaId) {
        List<Comment> commentList = instagramService.getMediaComments(mediaId);
        return ResponseEntity.ok(commentList);
    }

    @PostMapping("/reply/{commentId}")
    public ResponseEntity<String> replyToComment(@PathVariable String commentId, @RequestBody Map<String, String> payload) {
        String message = payload.get("message");
        instagramService.replyToComment(commentId, message);
        return ResponseEntity.ok("Reply posted successfully");
    }
}
