package com.example.nagoyameshi.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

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
@Table(name = "reservations")
@Data
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // 🔗 店舗（restaurants テーブル）
    @ManyToOne
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    // 🔗 ユーザー（users テーブル）
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 🗓 来店予定日
    @Column(name = "visit_date", nullable = false)
    private LocalDate visitDate;

 // 🕒 来店時間
    @Column(name = "visit_time", nullable = false)
    private LocalTime visitTime;

    // 👥 来店人数
    @Column(name = "number_of_people", nullable = false)
    private Integer numberOfPeople;

    // 🕒 作成日時
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // 🕒 更新日時
    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}
