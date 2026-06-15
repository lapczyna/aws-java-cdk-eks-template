package com.example.template.service;

import com.example.template.dto.CreateItemRequest;
import com.example.template.dto.ItemResponse;

import java.util.List;

public interface ItemService {

    List<ItemResponse> findAll();

    ItemResponse findById(Long id);

    ItemResponse create(CreateItemRequest request);
}
