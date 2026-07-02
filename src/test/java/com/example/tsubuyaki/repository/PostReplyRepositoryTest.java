package com.example.tsubuyaki.repository;

import com.example.tsubuyaki.domain.Post;
import com.example.tsubuyaki.domain.PostReply;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("h2")
class PostReplyRepositoryTest {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private PostReplyRepository postReplyRepository;

    @Test
    @DisplayName("返信一覧_投稿ID指定_作成日時昇順で本文を取得し件数を数える")
    void 返信一覧_投稿Id指定_作成日時昇順で本文を取得し件数を数える() {
        Post post = postRepository.save(new Post("alice", "本文", Instant.parse("2026-07-01T05:00:00Z")));
        postReplyRepository.save(new PostReply(post.getId(), "2件目", Instant.parse("2026-07-01T05:02:00Z")));
        postReplyRepository.save(new PostReply(post.getId(), "1件目", Instant.parse("2026-07-01T05:01:00Z")));
        postReplyRepository.flush();

        assertThat(postReplyRepository.countByPostId(post.getId())).isEqualTo(2L);
        assertThat(postReplyRepository.findByPostIdOrderByCreatedAtAsc(post.getId()))
                .extracting(PostReply::getBody)
                .containsExactly("1件目", "2件目");
    }
}
