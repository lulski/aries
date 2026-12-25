package com.lulski.aries.blog.user;

import java.util.List;

public record UserControllerResponseDto(List<UserDto> items, String message) {
}
