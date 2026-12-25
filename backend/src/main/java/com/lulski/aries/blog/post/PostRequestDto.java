package com.lulski.aries.blog.post;

/**
 * DTO for PostController
 */
public record PostRequestDto(String title, String content, String id) {
}
