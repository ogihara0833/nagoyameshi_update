package com.example.nagoyameshi.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.nagoyameshi.entity.Favorite;
import com.example.nagoyameshi.entity.Restaurant;
import com.example.nagoyameshi.entity.User;

public interface FavoriteRepository extends JpaRepository<Favorite, Integer> {

    // 指定ユーザーのお気に入り一覧
	Page<Favorite> findByUser(User user, Pageable pageable);

    // 指定の店舗をお気に入り済みか？
    Optional<Favorite> findByUserAndRestaurant(User user, Restaurant restaurant);

    // お気に入り解除用（必要に応じて）
    void deleteByUserAndRestaurant(User user, Restaurant restaurant);
}
