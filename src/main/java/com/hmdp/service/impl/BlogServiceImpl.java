package com.hmdp.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmapper.BlogMapper;
import com.hmdp.dto.Result;
import com.hmdp.dto.ScrollResult;
import com.hmdp.dto.UserDTO;
import com.hmdp.entity.Blog;
import com.hmdp.entity.User;
import com.hmdp.service.IBlogService;
import com.hmdp.service.IUserService;
import com.hmdp.utils.RedisConstants;
import com.hmdp.utils.UserHolder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BlogServiceImpl extends ServiceImpl<BlogMapper, Blog> implements IBlogService {

    @Resource
    private IUserService userService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<Void> saveBlog(Blog blog) {
        UserDTO user = UserHolder.getUser();
        blog.setUserId(user.getId());
        blog.setLiked(0);
        blog.setComments(0);
        save(blog);
        return Result.ok();
    }

    @Override
    public Result<Void> likeBlog(Long id) {
        Long userId = UserHolder.getUser().getId();
        String key = RedisConstants.BLOG_LIKED_KEY + id;
        Double score = stringRedisTemplate.opsForZSet().score(key, userId.toString());
        if (score == null) {
            boolean isSuccess = lambdaUpdate()
                    .eq(Blog::getId, id)
                    .setSql("liked = liked + 1")
                    .update();
            if (isSuccess) {
                stringRedisTemplate.opsForZSet().add(key, userId.toString(), System.currentTimeMillis());
            }
        } else {
            boolean isSuccess = lambdaUpdate()
                    .eq(Blog::getId, id)
                    .setSql("liked = liked - 1")
                    .update();
            if (isSuccess) {
                stringRedisTemplate.opsForZSet().remove(key, userId.toString());
            }
        }
        return Result.ok();
    }

    @Override
    public Result<List<?>> queryBlogLikes(Long id) {
        String key = RedisConstants.BLOG_LIKED_KEY + id;
        Set<String> top5 = stringRedisTemplate.opsForZSet().range(key, 0, 4);
        if (top5 == null || top5.isEmpty()) {
            return Result.ok(Collections.emptyList());
        }
        List<Long> ids = top5.stream().map(Long::valueOf).collect(Collectors.toList());
        List<UserDTO> users = ids.stream().map(uid -> {
            User user = userService.getById(uid);
            if (user == null) return null;
            UserDTO dto = new UserDTO();
            dto.setId(user.getId());
            dto.setNickName(user.getNickName());
            dto.setIcon(user.getIcon());
            return dto;
        }).collect(Collectors.toList());
        return Result.ok(users);
    }

    @Override
    public Result<?> queryBlogByScroll(Long max, Integer offset) {
        Page<Blog> page = lambdaQuery()
                .lt(max != null, Blog::getCreateTime, max)
                .orderByDesc(Blog::getCreateTime)
                .page(new Page<>(1, 5));
        List<Blog> records = page.getRecords();
        if (records == null || records.isEmpty()) {
            return Result.ok(new ScrollResult<>());
        }
        records.forEach(blog -> {
            Long userId = blog.getUserId();
            User user = userService.getById(userId);
            blog.setTitle(user != null ? user.getNickName() : "未知用户");
        });
        ScrollResult<Blog> r = new ScrollResult<>();
        r.setList(records);
        r.setMinTime(records.get(records.size() - 1).getCreateTime()
                .atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli());
        r.setOffset(records.size());
        return Result.ok(r);
    }
}
