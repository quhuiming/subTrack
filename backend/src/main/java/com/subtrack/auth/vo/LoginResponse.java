package com.subtrack.auth.vo;

import com.subtrack.user.vo.UserProfileVo;

public record LoginResponse(String token, UserProfileVo user) {
}
