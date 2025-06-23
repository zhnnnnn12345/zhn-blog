package com.zhn.zhnblog.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文章浏览量实体类
 */
@Entity
@Table(name = "post_views")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostView {

    @Id
    @OneToOne
    @MapsId
    @JoinColumn(name = "post_id")
    private Post post;

    @Column(name = "view_count", nullable = false)
    private Long viewCount;

    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated;

    @PrePersist
    protected void onCreate() {
        this.viewCount = 0L;
        this.lastUpdated = LocalDateTime.now();
    }
}