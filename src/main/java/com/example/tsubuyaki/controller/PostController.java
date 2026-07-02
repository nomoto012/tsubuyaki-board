package com.example.tsubuyaki.controller;

import com.example.tsubuyaki.domain.Post;
import com.example.tsubuyaki.service.LikeService;
import com.example.tsubuyaki.service.PostService;
import com.example.tsubuyaki.service.ReplyService;
import com.example.tsubuyaki.web.dto.PostForm;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

@Controller
public class PostController {

    private static final String VIEW_POST_LIST = "posts/list";

    private static final String VIEW_POST_SEARCH = "posts/index";

    private static final String VIEW_POST_FORM = "posts/form";

    private static final String VIEW_POST_DETAIL = "posts/detail";

    private static final String REDIRECT_POST_LIST = "redirect:/posts";

    private static final String REDIRECT_POST_DETAIL = "redirect:/posts/";

    private static final String DELETE_SUCCESS_MESSAGE = "正常に投稿が削除されました";

    private final PostService postService;

    private final LikeService likeService;

    private final ReplyService replyService;

    public PostController(PostService postService, LikeService likeService, ReplyService replyService) {
        this.postService = postService;
        this.likeService = likeService;
        this.replyService = replyService;
    }

    @GetMapping({ "/", "/posts", "/posts/" })
    public String list(@RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "replyTo", required = false) Long replyTo,
            Model model) {
        String keyword = nullToEmpty(q);
        List<Post> posts = findPosts(keyword);

        model.addAttribute("q", keyword);
        addPostListAttributes(model, posts, replyTo);
        return listViewName(keyword);
    }

    @GetMapping("/posts/new")
    public String newForm(Model model) {
        model.addAttribute("postForm", new PostForm());
        return VIEW_POST_FORM;
    }

    @PostMapping("/posts")
    public String create(@Valid @ModelAttribute("postForm") PostForm form,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return VIEW_POST_FORM;
        }

        postService.create(form.getAuthor(), form.getBody(), form.getAvatarColor());
        return REDIRECT_POST_LIST;
    }

    @PostMapping("/posts/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        postService.delete(id);
        redirectAttributes.addFlashAttribute("message", DELETE_SUCCESS_MESSAGE);
        return REDIRECT_POST_LIST;
    }

    @PostMapping("/posts/{id}/replies")
    public String createReply(@PathVariable Long id, @RequestParam String body) {
        findPostOrThrow(id);

        replyService.create(id, body);
        return redirectToOpenedReply(id);
    }

    @GetMapping("/posts/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Post post = findPostOrThrow(id);
        model.addAttribute("post", post);
        model.addAttribute("postId", id);
        model.addAttribute("likeCount", likeService.countByPostId(id));
        return VIEW_POST_DETAIL;
    }

    @PostMapping("/posts/{id}/likes")
    public String toggleLike(@PathVariable Long id, HttpServletRequest request) {
        findPostOrThrow(id);

        likeService.toggle(id, clientHash(request));
        return REDIRECT_POST_DETAIL + id;
    }

    private static String clientHash(HttpServletRequest request) {
        try {
            String userAgent = request.getHeader("User-Agent");
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest((request.getRemoteAddr() + nullToEmpty(userAgent))
                    .getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed).substring(0, 8);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String redirectToOpenedReply(Long postId) {
        return REDIRECT_POST_LIST + "?replyTo=" + postId + "#post-" + postId;
    }

    private List<Post> findPosts(String keyword) {
        if (StringUtils.hasText(keyword)) {
            return postService.search(keyword);
        }
        return postService.latest();
    }

    private static String listViewName(String keyword) {
        if (StringUtils.hasText(keyword)) {
            return VIEW_POST_SEARCH;
        }
        return VIEW_POST_LIST;
    }

    private Post findPostOrThrow(Long id) {
        return postService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void addPostListAttributes(Model model, List<Post> posts, Long replyTo) {
        model.addAttribute("posts", posts);
        model.addAttribute("replyCounts", countRepliesByPostId(posts));
        model.addAttribute("replyTo", replyTo);
        if (replyTo != null) {
            model.addAttribute("replies", replyService.findByPostId(replyTo));
        }
    }

    private Map<Long, Long> countRepliesByPostId(List<Post> posts) {
        Map<Long, Long> replyCounts = replyService.countByPostIds(posts.stream()
                .map(Post::getId)
                .toList());
        if (replyCounts == null) {
            return Map.of();
        }
        return replyCounts;
    }
}
