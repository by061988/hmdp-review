package com.hmdp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hmdp.dto.Result;
import com.hmdp.entity.Blog;

import java.util.List;

public interface IBlogService extends IService<Blog> {

    /**
     * 发布探店笔记
     */
    Result<Void> saveBlog(Blog blog);

    /**
     * 点赞/取消点赞
     */
    Result<Void> likeBlog(Long id);

    /**
     * 查询点赞排行榜 Top5
     */
    Result<List<?>> queryBlogLikes(Long id);

    /**
     * 滚动分页查询
     */
    Result<?> queryBlogByScroll(Long max, Integer offset);
}
