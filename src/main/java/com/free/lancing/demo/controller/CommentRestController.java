package com.free.lancing.demo.controller;

import com.free.lancing.demo.dbentity.Comment;
import com.free.lancing.demo.pojo.CommentPojo;
import com.free.lancing.demo.service.PostService;
import com.free.lancing.demo.service.StoreInDatabase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/comment")
public class CommentRestController {
    private final PostService postService;
    private final StoreInDatabase storeInDatabase;
    private final ObjectMapper objectMapper;

    @GetMapping("/getAllPost")
    public List<CommentPojo> getAllPost(){
        List<Comment> comments = storeInDatabase.saveRecord(postService.fetchAllPost());
        CommentPojo[] entityArray = objectMapper.convertValue(comments, CommentPojo[].class);
        return Arrays.asList(entityArray);
    }
}
