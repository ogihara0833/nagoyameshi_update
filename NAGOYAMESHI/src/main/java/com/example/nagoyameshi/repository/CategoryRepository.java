package com.example.nagoyameshi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.nagoyameshi.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {

    // 🔍 名前で部分一致検索
    List<Category> findByNameContainingIgnoreCaseOrderByIdAsc(String name);

    // ✅ 同名カテゴリが存在するかチェック（大文字小文字を無視）
    boolean existsByNameIgnoreCase(String name);
    
    List<Category> findAllByOrderByNameAsc();
    List<Category> findAllByOrderByIdAsc();
}
