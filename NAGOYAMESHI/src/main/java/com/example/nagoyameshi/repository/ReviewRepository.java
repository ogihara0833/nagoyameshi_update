package com.example.nagoyameshi.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.nagoyameshi.entity.Restaurant;
import com.example.nagoyameshi.entity.Review;
import com.example.nagoyameshi.entity.User;

public interface ReviewRepository extends JpaRepository<Review, Integer> {

    // 🔍 最新レビュー6件（店舗単位）
    List<Review> findTop6ByRestaurantOrderByCreatedAtDesc(Restaurant restaurant);

    // 🔍 店舗 × ユーザーの1レビュー取得（投稿済みチェックや編集時に使用）
    Review findByRestaurantAndUser(Restaurant restaurant, User user);

    // 📊 店舗ごとのレビュー数取得
    long countByRestaurant(Restaurant restaurant);

    // 🗂️ 店舗ごとのレビュー一覧（ページング用）
    Page<Review> findByRestaurantOrderByCreatedAtDesc(Restaurant restaurant, Pageable pageable);
}
