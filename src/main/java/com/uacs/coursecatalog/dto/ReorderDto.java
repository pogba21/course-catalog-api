package com.uacs.coursecatalog.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ReorderDto {

    public static class Request {
        @NotNull(message = "Target position is required")
        @Positive(message = "Position must be positive")
        private Integer newOrder;

        public Request() {}
        public Integer getNewOrder() { return newOrder; }
        public void setNewOrder(Integer newOrder) { this.newOrder = newOrder; }
    }
}
