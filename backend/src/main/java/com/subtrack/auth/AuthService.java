package com.subtrack.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.subtrack.auth.dto.LoginRequest;
import com.subtrack.auth.vo.LoginResponse;
import com.subtrack.common.exception.BusinessException;
import com.subtrack.common.exception.ErrorCode;
import com.subtrack.common.security.CurrentUser;
import com.subtrack.config.JwtTokenService;
import com.subtrack.user.User;
import com.subtrack.user.UserMapper;
import com.subtrack.user.vo.UserProfileVo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;

    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
            .eq(User::getUsername, request.username())
            .eq(User::getDeleted, 0));
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Invalid username or password");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "User is disabled");
        }
        String token = jwtTokenService.createToken(new CurrentUser(user.getId(), user.getUsername(), user.getNickname()));
        return new LoginResponse(token, new UserProfileVo(user.getId(), user.getUsername(), user.getNickname(), user.getAvatar()));
    }
}
