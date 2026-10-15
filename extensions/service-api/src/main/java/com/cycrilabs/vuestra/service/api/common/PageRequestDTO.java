package com.cycrilabs.vuestra.service.api.common;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class PageRequestDTO {
    /**
     * The number of items to return.
     */
    @Positive
    @Builder.Default
    private Integer top = Integer.valueOf(100);
    /**
     * The number of items to skip.
     */
    @PositiveOrZero
    @Builder.Default
    private Integer skip = Integer.valueOf(0);
    /**
     * The sort field and order.
     */
    @Builder.Default
    private List<SortRequestDTO> sort = new ArrayList<>();
}
