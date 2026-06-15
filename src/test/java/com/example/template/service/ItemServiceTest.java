package com.example.template.service;

import com.example.template.dto.CreateItemRequest;
import com.example.template.dto.ItemResponse;
import com.example.template.exception.ItemNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class ItemServiceTest {

    private ItemService service;

    @BeforeEach
    void setUp() {
        service = new ItemServiceImpl();
    }

    @Test
    void findAll_returnsSeededItems() {
        List<ItemResponse> items = service.findAll();
        assertThat(items).hasSize(3);
    }

    @Test
    void findById_returnsCorrectItem() {
        ItemResponse item = service.findById(1L);
        assertThat(item.id()).isEqualTo(1L);
        assertThat(item.name()).isEqualTo("Widget");
    }

    @Test
    void findById_throwsWhenNotFound() {
        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(ItemNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void create_addsItemAndReturnsIt() {
        CreateItemRequest request = new CreateItemRequest("Test Item", "A test", 5.00);
        ItemResponse created = service.create(request);

        assertThat(created.id()).isNotNull();
        assertThat(created.name()).isEqualTo("Test Item");
        assertThat(created.description()).isEqualTo("A test");
        assertThat(created.price()).isEqualTo(5.00);
        assertThat(service.findAll()).hasSize(4);
    }

    @Test
    void create_assignsUniqueIds() {
        ItemResponse first = service.create(new CreateItemRequest("First", null, 1.0));
        ItemResponse second = service.create(new CreateItemRequest("Second", null, 2.0));

        assertThat(first.id()).isNotEqualTo(second.id());
    }
}
