package com.example.template.controller;

import com.example.template.dto.CreateItemRequest;
import com.example.template.dto.ItemResponse;
import com.example.template.exception.ItemNotFoundException;
import com.example.template.service.ItemService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ItemService itemService;

    @Test
    void getAll_returnsItemList() throws Exception {
        when(itemService.findAll()).thenReturn(List.of(
                new ItemResponse(1L, "Widget", "A useful widget", 9.99),
                new ItemResponse(2L, "Gadget", "A handy gadget", 24.99)
        ));

        mockMvc.perform(get("/api/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Widget"));
    }

    @Test
    void getById_returnsItem() throws Exception {
        when(itemService.findById(1L)).thenReturn(
                new ItemResponse(1L, "Widget", "A useful widget", 9.99)
        );

        mockMvc.perform(get("/api/items/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Widget"))
                .andExpect(jsonPath("$.price").value(9.99));
    }

    @Test
    void getById_returns404WhenNotFound() throws Exception {
        when(itemService.findById(999L)).thenThrow(new ItemNotFoundException(999L));

        mockMvc.perform(get("/api/items/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Item not found with id: 999"));
    }

    @Test
    void create_returns201WithCreatedItem() throws Exception {
        CreateItemRequest request = new CreateItemRequest("New Item", "A new item", 15.99);
        when(itemService.create(any())).thenReturn(
                new ItemResponse(4L, "New Item", "A new item", 15.99)
        );

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.name").value("New Item"));
    }

    @Test
    void create_returns400WhenNameIsBlank() throws Exception {
        CreateItemRequest request = new CreateItemRequest("", null, 10.0);

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.name").value("Name is required"));
    }

    @Test
    void create_returns400WhenPriceIsNegative() throws Exception {
        CreateItemRequest request = new CreateItemRequest("Valid Name", null, -5.0);

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.price").value("Price must be positive"));
    }
}
