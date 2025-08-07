package com.insta.autocomments.controller;

import com.insta.autocomments.model.Comment;
import com.insta.autocomments.service.InstagramService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@Controller
public class ReplyController {

    private final InstagramService instagramService;

    public ReplyController(InstagramService instagramService) {
        this.instagramService = instagramService;
    }

    @GetMapping("/reply")
    public String showReplyForm(Model model) {
        List<Comment> comments = instagramService.getPendingComments();
        model.addAttribute("comments", comments);
        return "reply";
    }

    @PostMapping("/reply")
    public String handleReplies(@RequestParam Map<String, String> replies) {
        instagramService.processReplies(replies);
        return "redirect:/reply";
    }
}

