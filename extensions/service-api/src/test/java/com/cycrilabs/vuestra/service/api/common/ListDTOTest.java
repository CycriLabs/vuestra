package com.cycrilabs.vuestra.service.api.common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

record TestDTO(String name) {
}

class ListDTOTest {
    @Test
    void shouldSupportConstructorCreation() {
        final ListDTO<TestDTO> list = new ListDTO<>();
        list.setData(List.of(new TestDTO("Test1"), new TestDTO("Test2")));
        list.setMeta(new ListMetaDTO());
        list.getMeta().setCount(Long.valueOf(2));
        list.getMeta().setTotalCount(Long.valueOf(2));
        list.getMeta().setFilterCount(Long.valueOf(2));

        assertEquals(2, list.getData().size());
        assertEquals(2, list.getMeta().getCount().intValue());
        assertEquals(2, list.getMeta().getTotalCount().intValue());
        assertEquals(2, list.getMeta().getFilterCount().intValue());
    }

    @Test
    void shouldSupportBuilderPattern() {
        final ListDTO<TestDTO> list = ListDTO.<TestDTO>builder()
                .data(List.of(new TestDTO("Test1"), new TestDTO("Test2")))
                .meta(ListMetaDTO.builder()
                        .count(Long.valueOf(2))
                        .totalCount(Long.valueOf(2))
                        .filterCount(Long.valueOf(2))
                        .build())
                .build();

        assertEquals(2, list.getData().size());
        assertEquals(2, list.getMeta().getCount().intValue());
        assertEquals(2, list.getMeta().getTotalCount().intValue());
        assertEquals(2, list.getMeta().getFilterCount().intValue());
    }
}
