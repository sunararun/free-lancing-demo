package com.free.lancing.demo.service;

import com.free.lancing.demo.dbentity.Comment;
import com.free.lancing.demo.repository.CommentRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreInDatabase {
    private final CommentRepo commentRepo;

    public List<Comment> saveRecord(List<Comment> comments){
       return commentRepo.saveAll(comments);
    }
}
