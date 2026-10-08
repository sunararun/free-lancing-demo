package com.free.lancing.demo.repository;

import com.free.lancing.demo.dbentity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentRepo  extends JpaRepository<Comment,Long> {
}
