package com.example.tsubuyaki.service;

import com.example.tsubuyaki.domain.PostReply;
import com.example.tsubuyaki.repository.PostReplyRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ReplyServiceTest {

    private final PostReplyRepository postReplyRepository = mock(PostReplyRepository.class);

    private final Clock clock = Clock.fixed(Instant.parse("2026-07-01T05:00:00Z"), ZoneOffset.UTC);

    private final ReplyService replyService = new ReplyService(postReplyRepository, clock);

    @Test
    @DisplayName("返信作成_create_投稿ID本文現在時刻を保存する")
    void 返信作成_create_投稿Id本文現在時刻を保存する() {
        replyService.create(1L, "返信本文");

        ArgumentCaptor<PostReply> captor = ArgumentCaptor.forClass(PostReply.class);
        verify(postReplyRepository).save(captor.capture());
        assertThat(captor.getValue().getPostId()).isEqualTo(1L);
        assertThat(captor.getValue().getBody()).isEqualTo("返信本文");
        assertThat(captor.getValue().getCreatedAt()).isEqualTo(Instant.parse("2026-07-01T05:00:00Z"));
    }

    @Test
    @DisplayName("返信件数_countByPostIds_投稿IDごとの件数を返す")
    void 返信件数_countByPostIds_投稿Idごとの件数を返す() {
        given(postReplyRepository.countByPostId(1L)).willReturn(2L);
        given(postReplyRepository.countByPostId(2L)).willReturn(0L);

        Map<Long, Long> counts = replyService.countByPostIds(List.of(1L, 2L));

        assertThat(counts).containsEntry(1L, 2L)
                .containsEntry(2L, 0L);
    }

    @Test
    @DisplayName("返信一覧_findByPostId_Repositoryから作成日時昇順で取得する")
    void 返信一覧_findByPostId_Repositoryから作成日時昇順で取得する() {
        List<PostReply> expected = List.of(
                new PostReply(1L, "返信", Instant.parse("2026-07-01T05:00:00Z")));
        given(postReplyRepository.findByPostIdOrderByCreatedAtAsc(1L)).willReturn(expected);

        List<PostReply> replies = replyService.findByPostId(1L);

        assertThat(replies).isSameAs(expected);
        verify(postReplyRepository).findByPostIdOrderByCreatedAtAsc(1L);
    }
}
