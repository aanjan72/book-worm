package com.bookworm.shopping.service;

import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.shopping.dto.WishlistItemResponse;
import com.bookworm.shopping.dto.WishlistResponse;
import com.bookworm.shopping.entity.Wishlist;
import com.bookworm.shopping.entity.WishlistItem;
import com.bookworm.shopping.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;

    @Transactional
    public WishlistResponse getOrCreate(UUID userId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseGet(() -> wishlistRepository.save(Wishlist.builder().userId(userId).build()));
        return toResponse(wishlist);
    }

    @Transactional
    public WishlistResponse addItem(UUID userId, UUID bookId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseGet(() -> wishlistRepository.save(Wishlist.builder().userId(userId).build()));

        boolean exists = wishlist.getItems().stream().anyMatch(i -> i.getBookId().equals(bookId));
        if (!exists) {
            WishlistItem item = WishlistItem.builder().wishlist(wishlist).bookId(bookId).build();
            wishlist.getItems().add(item);
            wishlistRepository.save(wishlist);
        }
        return toResponse(wishlist);
    }

    @Transactional
    public void removeItem(UUID userId, UUID itemId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist not found"));
        wishlist.getItems().removeIf(i -> i.getId().equals(itemId));
        wishlistRepository.save(wishlist);
    }

    private WishlistResponse toResponse(Wishlist wishlist) {
        return WishlistResponse.builder()
                .id(wishlist.getId())
                .name(wishlist.getName())
                .items(wishlist.getItems().stream()
                        .map(i -> WishlistItemResponse.builder()
                                .id(i.getId())
                                .bookId(i.getBookId())
                                .addedAt(i.getAddedAt())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }
}
