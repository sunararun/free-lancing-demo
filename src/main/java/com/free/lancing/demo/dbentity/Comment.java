package com.free.lancing.demo.dbentity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "comments")
@Setter
@Getter
public class Comment {

    @Id
    private Long id; // Using the 'id' from JSON placeholder as the Primary Key
    private Long postId;
    private String name;
    private String email;

    @Column(columnDefinition = "TEXT") // 'body' can be long, TEXT type avoids truncation
    private String body;

}
