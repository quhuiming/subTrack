package com.subtrack.user;

import com.subtrack.common.api.ApiResponse;
import com.subtrack.common.security.UserContext;
import com.subtrack.user.vo.UserProfileVo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserController {
    private final UserMapper userMapper;

    @GetMapping("/users/me")
    public ApiResponse<UserProfileVo> me() {
        Long userId = UserContext.userId();
        User user = userMapper.selectById(userId);
        return ApiResponse.ok(new UserProfileVo(user.getId(), user.getUsername(), user.getNickname(), user.getAvatar()));
    }
}
