package com.free.lancing.demo.service;

import com.free.lancing.demo.config.PostConfig;
import com.free.lancing.demo.dbentity.Comment;
import com.free.lancing.demo.pojo.CommentPojo;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostConfig postConfig;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public List<Comment> fetchAllPost() {
        ResponseEntity<List<CommentPojo>> response = restTemplate.exchange(
                postConfig.getServiceUrl(),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                }
        );
        Comment[] entityArray = objectMapper.convertValue(response.getBody(), Comment[].class);
        return Arrays.asList(entityArray);
    }
}
