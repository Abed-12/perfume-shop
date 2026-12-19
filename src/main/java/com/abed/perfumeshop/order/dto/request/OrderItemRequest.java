package com.abed.perfumeshop.order.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderItemRequest {

    @NotNull(message = "{order.item.id.required}")
    private Long itemId;

    @NotNull(message = "{perfume.size.required}")
    @Min(value = 1, message = "{perfume.size.min}")
    @Max(value = 1000, message = "{perfume.size.max}")
    private Integer sizeMl;

    @NotNull(message = "{order.item.quantity.required}")
    @Min(value = 1, message = "{order.item.quantity.min}")
    private Integer quantity;

}
