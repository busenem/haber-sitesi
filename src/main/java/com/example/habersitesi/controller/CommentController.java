package com.example.habersitesi.controller;

import com.example.habersitesi.model.Comment;
import com.example.habersitesi.repository.CommentRepository;
import com.example.habersitesi.repository.NewsRepository;
import com.example.habersitesi.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentRepository commentRepo;
    private final NewsRepository newsRepo;
    private final UserRepository userRepo;

    public CommentController(CommentRepository commentRepo,
                             NewsRepository newsRepo,
                             UserRepository userRepo) {
        this.commentRepo = commentRepo;
        this.newsRepo = newsRepo;
        this.userRepo = userRepo;
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(commentRepo.findAll());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        // 1. İstekten ID ve metin değerlerini oku
        Long newsId = Long.valueOf(body.get("newsId").toString());
        Long userId = Long.valueOf(body.get("userId").toString());
        String text = body.get("text").toString();

        // 2. İlgili haber ve kullanıcı var mı diye kontrol et
        var newsOpt = newsRepo.findById(newsId);
        var userOpt = userRepo.findById(userId);
        if (newsOpt.isEmpty() || userOpt.isEmpty()) {
            return ResponseEntity
                    .badRequest()
                    .body("Geçersiz newsId veya userId");
        }

        // 3. Yeni Comment objesini oluştur
        Comment c = new Comment();
        c.setNews(newsOpt.get());
        c.setUser(userOpt.get());
        c.setText(text);
        c.setCreatedAt(LocalDateTime.now());

        // 4. Kaydet ve 201 dön
        Comment saved = commentRepo.save(c);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(saved);
    }
}