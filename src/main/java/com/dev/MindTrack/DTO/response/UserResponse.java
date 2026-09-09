package com.dev.MindTrack.DTO.response;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String userName
) {
}
