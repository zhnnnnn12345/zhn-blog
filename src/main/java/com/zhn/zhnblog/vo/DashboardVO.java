package com.zhn.zhnblog.vo;

import lombok.Data;

@Data
public class DashboardVO {
    private Long totalUsers;      // 总用户数
    private Long totalArticles;   // 总文章数
    private Long totalComments;   // 总评论数
    private Long todayVisits;     // 今日访问量（可选）
}