package org.csu.mybookstore.controller;

import jakarta.servlet.http.HttpSession;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.csu.mybookstore.entity.User;
import org.csu.mybookstore.mapper.UserMapper;
import org.csu.mybookstore.service.CartService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/**
 * 临时开发登录入口，仅在 dev profile 注册，供 M3 购物车自测。
 * 直接把 userId 写入 Session，不实现注册/登录/加密；
 * M1 真实登录完成后应删除本类，由正式登录入口写入同一个 Session 键。
 */
@Controller
@Profile("dev")
public class DevLoginController {

    private final UserMapper userMapper;

    public DevLoginController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /** 例：GET /dev/login?userId=1 */
    @GetMapping("/dev/login")
    public String login(@RequestParam("userId") Long userId, HttpSession session) {
        // 只校验 id 是否存在（selectCount 不加载实体字段，避开 User 实体与 store_user 列的既有差异）
        boolean exists = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getId, userId)) > 0;
        if (!exists) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在：" + userId);
        }
        session.setAttribute(CartService.SESSION_CURRENT_USER_ID, userId);
        return "redirect:/main";
    }

}
