package com.matchme.dto;

import java.util.List;

public record MessagePageResponse(List<MessageResponse> messages, boolean hasMore) {
}