package com.wyprawka.wyprawka.web;

import com.wyprawka.wyprawka.dto.ItemDto;
import com.wyprawka.wyprawka.dto.PackingListDto;
import com.wyprawka.wyprawka.service.PackingListService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class PackingListController {

    private final PackingListService packingListService;

    public PackingListController(PackingListService packingListService) {
        this.packingListService = packingListService;
    }

    @PostMapping("/api/lists")
    public ResponseEntity<PackingListDto> createList(@RequestBody PackingListDto dto) {
        PackingListDto created = packingListService.createList(dto);
        return ResponseEntity.status(201).body(created);
    }

    @GetMapping("/api/lists/{id}")
    public ResponseEntity<PackingListDto> getList(@PathVariable Long id) {
        return packingListService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/api/lists/{id}")
    public ResponseEntity<PackingListDto> updateList(@PathVariable Long id, @RequestBody PackingListDto dto) {
        return packingListService.updateList(id, dto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/api/lists/{id}")
    public ResponseEntity<Void> deleteList(@PathVariable Long id) {
        boolean deleted = packingListService.deleteList(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PostMapping("/api/lists/{id}/items")
    public ResponseEntity<ItemDto> addItem(@PathVariable Long id, @RequestBody ItemDto dto) {
        return packingListService.addItemToList(id, dto)
                .map(i -> ResponseEntity.status(201).body(i))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/api/lists/{listId}/items/{itemId}")
    public ResponseEntity<ItemDto> updateItem(@PathVariable Long listId, @PathVariable Long itemId, @RequestBody ItemDto dto) {
        return packingListService.updateItemInList(listId, itemId, dto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/api/lists/{listId}/items/{itemId}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long listId, @PathVariable Long itemId) {
        boolean deleted = packingListService.deleteItemFromList(listId, itemId);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/lists/shared/{token}")
    public ResponseEntity<PackingListDto> getSharedList(@PathVariable String token) {
        return packingListService.findByShareToken(token)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
