package com.example.nagoyameshi.entity;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Data;

@Entity
@Table(name = "reviews")
@Data
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // 🍽️ 店舗（多対一）
    @ManyToOne
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    // 👤 レビューユーザー（多対一）
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // ⭐ 評価スコア（1〜5）
    @Column(nullable = false)
    private Integer score;
    
    public String getStarRating() {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            sb.append(i <= score ? "★" : "☆");
        }
        return sb.toString();
    }

    // 📝 レビュー内容
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // 🕒 作成日時（DBで自動設定）
    @Column(name = "created_at", insertable = false, updatable = false)
    private Timestamp createdAt;

    // 🔁 更新日時（DBで自動更新）
    @Column(name = "updated_at", insertable = false, updatable = false)
    private Timestamp updatedAt;
}
