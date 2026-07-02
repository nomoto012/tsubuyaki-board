package com.example.tsubuyaki.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class PostListStyleTest {

    @Test
    @DisplayName("投稿一覧_削除ボタン_投稿欄の右下に赤背景で表示するCSSを持つ")
    void 投稿一覧_削除ボタン_投稿欄の右下に赤背景で表示するCssを持つ() throws IOException {
        String css = Files.readString(Path.of("src/main/resources/static/css/app.css"));

        assertThat(css).contains(".post__actions");
        assertThat(css).contains("align-self: flex-end");
        assertThat(css).contains(".post__delete-button");
        assertThat(css).contains("background-color: #dc2626");
    }

    @Test
    @DisplayName("投稿一覧_投稿者行_アイコンと名前を横並びにするCSSを持つ")
    void 投稿一覧_投稿者行_アイコンと名前を横並びにするCssを持つ() throws IOException {
        String css = Files.readString(Path.of("src/main/resources/static/css/app.css"));

        assertThat(css).contains(".post__header");
        assertThat(css).contains("display: flex");
        assertThat(css).contains("align-items: center");
    }
}
