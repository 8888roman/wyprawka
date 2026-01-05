package com.wyprawka.wyprawka.service;

import com.wyprawka.wyprawka.dto.ItemDto;
import com.wyprawka.wyprawka.dto.PackingListDto;
import com.wyprawka.wyprawka.model.Item;
import com.wyprawka.wyprawka.model.PackingList;
import com.wyprawka.wyprawka.repository.PackingListRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class PackingListService {

    private final PackingListRepository packingListRepository;

    public PackingListService(PackingListRepository packingListRepository) {
        this.packingListRepository = packingListRepository;
    }

    public PackingListDto createList(PackingListDto dto) {
        PackingList list = new PackingList();
        list.setTitle(dto.getTitle());
        list.setShareToken(generateToken());

        if (dto.getItems() != null) {
            dto.getItems().forEach(i -> {
                Item item = new Item();
                item.setName(i.getName());
                item.setQuantity(i.getQuantity() == null ? 1 : i.getQuantity());
                item.setChecked(i.getChecked() == null ? false : i.getChecked());
                list.addItem(item);
            });
        }

        PackingList saved = packingListRepository.save(list);
        return toDto(saved);
    }

    public Optional<PackingListDto> findByShareToken(String token) {
        return packingListRepository.findByShareToken(token).map(this::toDto);
    }

    public Optional<PackingListDto> findById(Long id) {
        return packingListRepository.findById(id).map(this::toDto);
    }

    public Optional<PackingListDto> updateList(Long id, PackingListDto dto) {
        return packingListRepository.findById(id).map(list -> {
            list.setTitle(dto.getTitle() == null ? list.getTitle() : dto.getTitle());
            // items managed via dedicated endpoints
            PackingList saved = packingListRepository.save(list);
            return toDto(saved);
        });
    }

    public boolean deleteList(Long id) {
        return packingListRepository.findById(id).map(list -> {
            packingListRepository.delete(list);
            return true;
        }).orElse(false);
    }

    public Optional<ItemDto> addItemToList(Long listId, ItemDto itemDto) {
        return packingListRepository.findById(listId).map(list -> {
            Item item = new Item();
            item.setName(itemDto.getName());
            item.setQuantity(itemDto.getQuantity() == null ? 1 : itemDto.getQuantity());
            item.setChecked(itemDto.getChecked() == null ? false : itemDto.getChecked());
            list.addItem(item);
            PackingList saved = packingListRepository.save(list);
            // find the saved item (last)
            Item savedItem = saved.getItems().get(saved.getItems().size() - 1);
            ItemDto result = itemToDto(savedItem);
            return result;
        });
    }

    public Optional<ItemDto> updateItemInList(Long listId, Long itemId, ItemDto itemDto) {
        return packingListRepository.findById(listId).flatMap(list -> {
            Optional<Item> maybe = list.getItems().stream().filter(i -> i.getId() != null && i.getId().equals(itemId)).findFirst();
            if (maybe.isPresent()) {
                Item item = maybe.get();
                item.setName(itemDto.getName() == null ? item.getName() : itemDto.getName());
                item.setQuantity(itemDto.getQuantity() == null ? item.getQuantity() : itemDto.getQuantity());
                item.setChecked(itemDto.getChecked() == null ? item.getChecked() : itemDto.getChecked());
                PackingList saved = packingListRepository.save(list);
                // find updated
                Item updated = saved.getItems().stream().filter(i -> i.getId() != null && i.getId().equals(itemId)).findFirst().get();
                return Optional.of(itemToDto(updated));
            }
            return Optional.empty();
        });
    }

    public boolean deleteItemFromList(Long listId, Long itemId) {
        return packingListRepository.findById(listId).map(list -> {
            list.getItems().removeIf(i -> i.getId() != null && i.getId().equals(itemId));
            packingListRepository.save(list);
            return true;
        }).orElse(false);
    }

    private String generateToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private PackingListDto toDto(PackingList list) {
        PackingListDto dto = new PackingListDto();
        dto.setId(list.getId());
        dto.setTitle(list.getTitle());
        dto.setCreatedAt(list.getCreatedAt());
        dto.setShareToken(list.getShareToken());
        if (list.getItems() != null) {
            dto.setItems(list.getItems().stream().map(this::itemToDto).collect(Collectors.toList()));
        }
        return dto;
    }

    private ItemDto itemToDto(Item item) {
        ItemDto dto = new ItemDto();
        dto.setId(item.getId());
        dto.setName(item.getName());
        dto.setQuantity(item.getQuantity());
        dto.setChecked(item.getChecked());
        return dto;
    }
}

