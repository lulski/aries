package com.lulski.aries.blog.shared.dto;

/**
 * DTO for invalid request
 */
public record InvalidRequestDto(int httpCode, String message, String corrId) {

}
