package com.uacs.coursecatalog.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class ReorderDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotNull(message = "Target position is required")
        @Positive(message = "Position must be positive")
        private Integer newOrder;
    }
}
