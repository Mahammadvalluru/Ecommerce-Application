package com.ecommerce.app.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class ReviewDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class CreateRequest {
        @NotNull private Long productId;
        @NotNull private Long orderId;
        @Min(1) @Max(5) private int rating;
        @Size(max = 200) private String title;
        @Size(max = 2000) private String comment;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReviewResponse {
        private Long id;
        private String userName;
        private String userAvatar;
        private int rating;
        private String title;
        private String comment;
        private String createdAt;
    }
}
