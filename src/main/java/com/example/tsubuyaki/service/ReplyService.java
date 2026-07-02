package com.example.tsubuyaki.service;

import com.example.tsubuyaki.domain.PostReply;
import com.example.tsubuyaki.repository.PostReplyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReplyService {

    private final PostReplyRepository postReplyRepository;

    private final Clock clock;

    public ReplyService(PostReplyRepository postReplyRepository, Clock clock) {
        this.postReplyRepository = postReplyRepository;
        this.clock = clock;
    }

    public Map<Long, Long> countByPostIds(List<Long> postIds) {
        Map<Long, Long> counts = new LinkedHashMap<>();
        for (Long postId : postIds) {
            counts.put(postId, postReplyRepository.countByPostId(postId));
        }
        return counts;
    }

    public List<PostReply> findByPostId(Long postId) {
        return postReplyRepository.findByPostIdOrderByCreatedAtAsc(postId);
    }

    @Transactional
    public void create(Long postId, String body) {
        postReplyRepository.save(new PostReply(postId, body, Instant.now(clock)));
    }
}
