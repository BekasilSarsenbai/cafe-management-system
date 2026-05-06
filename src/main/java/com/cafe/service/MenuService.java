package com.cafe.service;

import com.cafe.dto.MenuItemCreateDTO;
import com.cafe.dto.MenuItemDTO;
import com.cafe.exception.ResourceNotFoundException;
import com.cafe.model.Category;
import com.cafe.model.MenuItem;
import com.cafe.repository.CategoryRepository;
import com.cafe.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MenuService {

    private final MenuItemRepository menuItemRepository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<MenuItemDTO> getAllMenuItems() {
        log.debug("Fetching all menu items");
        return menuItemRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public MenuItemDTO getMenuItemById(Long id) {
        log.debug("Fetching menu item id={}", id);
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
        return toDTO(item);
    }

    @Transactional(readOnly = true)
    public List<MenuItemDTO> getMenuItemsByCategory(Long categoryId) {
        log.debug("Fetching menu items by categoryId={}", categoryId);
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found with id: " + categoryId);
        }
        return menuItemRepository.findByCategoryId(categoryId).stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<MenuItemDTO> getAvailableItems() {
        log.debug("Fetching available menu items");
        return menuItemRepository.findByAvailableTrue().stream().map(this::toDTO).toList();
    }

    public MenuItemDTO createMenuItem(MenuItemCreateDTO dto) {
        log.info("Creating menu item name={}", dto.getName());
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id: " + dto.getCategoryId()));

        MenuItem item = MenuItem.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .imageUrl(dto.getImageUrl())
                .available(dto.isAvailable())
                .category(category)
                .build();

        return toDTO(menuItemRepository.save(item));
    }

    public MenuItemDTO updateMenuItem(Long id, MenuItemCreateDTO dto) {
        log.info("Updating menu item id={}", id);
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id: " + dto.getCategoryId()));

        item.setName(dto.getName());
        item.setDescription(dto.getDescription());
        item.setPrice(dto.getPrice());
        item.setImageUrl(dto.getImageUrl());
        item.setAvailable(dto.isAvailable());
        item.setCategory(category);

        return toDTO(menuItemRepository.save(item));
    }

    public void deleteMenuItem(Long id) {
        log.info("Deleting menu item id={}", id);
        if (!menuItemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Menu item not found with id: " + id);
        }
        menuItemRepository.deleteById(id);
    }

    public MenuItemDTO toggleAvailability(Long id) {
        log.info("Toggling availability of menu item id={}", id);
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
        item.setAvailable(!item.isAvailable());
        return toDTO(menuItemRepository.save(item));
    }

    private MenuItemDTO toDTO(MenuItem item) {
        return new MenuItemDTO(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getImageUrl(),
                item.isAvailable(),
                item.getCategory() != null ? item.getCategory().getId() : null,
                item.getCategory() != null ? item.getCategory().getName() : null
        );
    }

    private MenuItem toEntity(MenuItemCreateDTO dto, Category category) {
        return MenuItem.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .imageUrl(dto.getImageUrl())
                .available(dto.isAvailable())
                .category(category)
                .build();
    }
}
