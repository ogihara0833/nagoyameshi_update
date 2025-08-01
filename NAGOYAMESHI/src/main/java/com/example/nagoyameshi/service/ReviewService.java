package com.example.nagoyameshi.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nagoyameshi.entity.Restaurant;
import com.example.nagoyameshi.entity.Review;
import com.example.nagoyameshi.entity.User;
import com.example.nagoyameshi.form.ReviewEditForm;
import com.example.nagoyameshi.form.ReviewRegisterForm;
import com.example.nagoyameshi.repository.ReviewRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    // ✅ レビューIDで取得（編集・削除用）
    public Optional<Review> findReviewById(Integer id) {
        return reviewRepository.findById(id);
    }

    // ✅ 最新レビュー6件（店舗詳細）
    public List<Review> findTop6ReviewsByRestaurantOrderByCreatedAtDesc(Restaurant restaurant) {
        return reviewRepository.findTop6ByRestaurantOrderByCreatedAtDesc(restaurant);
    }

    // ✅ 店舗×ユーザーでレビュー取得（投稿済みチェック・編集用）
    public Review findReviewByRestaurantAndUser(Restaurant restaurant, User user) {
        return reviewRepository.findByRestaurantAndUser(restaurant, user);
    }

    // ✅ 店舗別レビュー件数取得
    public long countReviewsByRestaurant(Restaurant restaurant) {
        return reviewRepository.countByRestaurant(restaurant);
    }

    // ✅ ページネーション付きレビュー取得（一覧ページ）
    public Page<Review> findReviewsByRestaurantOrderByCreatedAtDesc(Restaurant restaurant, Pageable pageable) {
        return reviewRepository.findByRestaurantOrderByCreatedAtDesc(restaurant, pageable);
    }

    // ✅ 新規レビュー作成（投稿）
    @Transactional
    public void createReview(ReviewRegisterForm reviewRegisterForm, Restaurant restaurant, User user) {
        Review review = new Review();
        review.setRestaurant(restaurant);
        review.setUser(user);
        review.setScore(reviewRegisterForm.getScore());
        review.setContent(reviewRegisterForm.getContent());

        reviewRepository.save(review);
    }

    // ✅ 既存レビュー更新（編集）
    @Transactional
    public void updateReview(ReviewEditForm reviewEditForm, Review review) {
        review.setScore(reviewEditForm.getScore());
        review.setContent(reviewEditForm.getContent());

        reviewRepository.save(review);
    }

    // ✅ レビュー削除
    @Transactional
    public void deleteReview(Review review) {
        reviewRepository.delete(review);
    }

    // ✅ ユーザーがその店舗にレビュー済みかどうか判定
    public boolean hasUserAlreadyReviewed(Restaurant restaurant, User user) {
        return reviewRepository.findByRestaurantAndUser(restaurant, user) != null;
    }
}
