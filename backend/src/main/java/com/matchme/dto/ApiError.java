package com.matchme.dto;

import java.util.Map;

public record ApiError(int status, String message, Map<String, String> fieldErrors) {
}