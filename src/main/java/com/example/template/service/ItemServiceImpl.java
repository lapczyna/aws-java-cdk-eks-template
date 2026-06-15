package com.example.template.service;

import com.example.template.dto.CreateItemRequest;
import com.example.template.dto.ItemResponse;
import com.example.template.exception.ItemNotFoundException;
import com.example.template.model.Item;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ItemServiceImpl implements ItemService {

    private final List<Item> store = new ArrayList<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public ItemServiceImpl() {
        store.add(new Item(idSequence.getAndIncrement(), "Widget", "A useful widget", 9.99));
        store.add(new Item(idSequence.getAndIncrement(), "Gadget", "A handy gadget", 24.99));
        store.add(new Item(idSequence.getAndIncrement(), "Doohickey", "A mysterious doohickey", 4.99));
    }

    @Override
    public List<ItemResponse> findAll() {
        return store.stream().map(this::toResponse).toList();
    }

    @Override
    public ItemResponse findById(Long id) {
        return store.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst()
                .map(this::toResponse)
                .orElseThrow(() -> new ItemNotFoundException(id));
    }

    @Override
    public ItemResponse create(CreateItemRequest request) {
        Item item = new Item(idSequence.getAndIncrement(), request.name(), request.description(), request.price());
        store.add(item);
        return toResponse(item);
    }

    private ItemResponse toResponse(Item item) {
        return new ItemResponse(item.getId(), item.getName(), item.getDescription(), item.getPrice());
    }
}
