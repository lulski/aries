package com.lulski.aries.shared.dto;

/**
 * DTO for invalid request
 */
public record InvalidRequestDto(int httpCode, String message, String corrId) {

}
