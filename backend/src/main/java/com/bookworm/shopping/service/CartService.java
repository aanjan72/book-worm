package com.bookworm.shopping.service;

import com.bookworm.catalog.entity.BookFormat;
import com.bookworm.catalog.repository.BookRepository;
import com.bookworm.coupon.entity.Coupon;
import com.bookworm.coupon.service.CouponService;
import com.bookworm.exception.BookNotFoundException;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.shopping.dto.*;
import com.bookworm.shopping.entity.Cart;
import com.bookworm.shopping.entity.CartItem;
import com.bookworm.shopping.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.10");

    private final CartRepository cartRepository;
    private final BookRepository bookRepository;
    private final CouponService couponService;

    @Transactional
    public CartResponse getOrCreate(UUID userId, String sessionId) {
        Cart cart = findActiveCart(userId, sessionId)
                .orElseGet(() -> createCart(userId, sessionId));
        return toResponse(cart, null, null);
    }

    @Transactional
    public CartResponse addItem(UUID userId, String sessionId, UUID bookId, UUID formatId, int quantity) {
        Cart cart = findActiveCart(userId, sessionId)
                .orElseGet(() -> createCart(userId, sessionId));

        // Verify the book and format exist
        var book = bookRepository.findByIdAndDeletedAtIsNull(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId.toString()));
        BookFormat format = book.getFormats().stream()
                .filter(f -> f.getId().equals(formatId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Book format not found: " + formatId));

        // If same book+format already in cart, increase quantity
        Optional<CartItem> existing = cart.getItems().stream()
                .filter(i -> i.getBookId().equals(bookId) && i.getFormatId().equals(formatId))
                .findFirst();

        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity() + quantity);
        } else {
            CartItem item = CartItem.builder()
                    .cart(cart)
                    .bookId(bookId)
                    .formatId(formatId)
                    .quantity(quantity)
                    .priceAtAddition(format.getPrice())
                    .build();
            cart.getItems().add(item);
        }

        return toResponse(cartRepository.save(cart), null, null);
    }

    @Transactional
    public CartResponse updateItem(UUID userId, String sessionId, UUID itemId, int quantity) {
        Cart cart = requireActiveCart(userId, sessionId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + itemId));

        if (quantity <= 0) {
            cart.getItems().remove(item);
        } else {
            item.setQuantity(quantity);
        }
        return toResponse(cartRepository.save(cart), null, null);
    }

    @Transactional
    public CartResponse removeItem(UUID userId, String sessionId, UUID itemId) {
        Cart cart = requireActiveCart(userId, sessionId);
        cart.getItems().removeIf(i -> i.getId().equals(itemId));
        return toResponse(cartRepository.save(cart), null, null);
    }

    @Transactional
    public CartResponse applyCoupon(UUID userId, String sessionId, String code) {
        Cart cart = requireActiveCart(userId, sessionId);
        BigDecimal subtotal = calculateSubtotal(cart);
        Coupon coupon = couponService.validate(code, subtotal);
        BigDecimal discount = couponService.calculateDiscount(coupon, subtotal);
        return toResponse(cart, coupon, discount);
    }

    @Transactional
    public CartResponse removeCoupon(UUID userId, String sessionId) {
        Cart cart = requireActiveCart(userId, sessionId);
        return toResponse(cart, null, null);
    }

    @Transactional
    public void markCheckedOut(UUID cartId) {
        cartRepository.findById(cartId).ifPresent(c -> {
            c.setStatus("CHECKED_OUT");
            cartRepository.save(c);
        });
    }

    public Cart getActiveCartEntity(UUID userId, String sessionId) {
        return findActiveCart(userId, sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("No active cart found"));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Optional<Cart> findActiveCart(UUID userId, String sessionId) {
        if (userId != null) return cartRepository.findByUserIdAndStatus(userId, "ACTIVE");
        if (StringUtils.hasText(sessionId)) return cartRepository.findBySessionIdAndStatus(sessionId, "ACTIVE");
        return Optional.empty();
    }

    private Cart requireActiveCart(UUID userId, String sessionId) {
        return findActiveCart(userId, sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("No active cart found"));
    }

    private Cart createCart(UUID userId, String sessionId) {
        return cartRepository.save(Cart.builder()
                .userId(userId)
                .sessionId(sessionId)
                .status("ACTIVE")
                .build());
    }

    private BigDecimal calculateSubtotal(Cart cart) {
        return cart.getItems().stream()
                .map(i -> i.getPriceAtAddition().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private CartResponse toResponse(Cart cart, Coupon coupon, BigDecimal discountAmount) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(i -> CartItemResponse.builder()
                        .id(i.getId())
                        .bookId(i.getBookId())
                        .formatId(i.getFormatId())
                        .format(null)
                        .quantity(i.getQuantity())
                        .unitPrice(i.getPriceAtAddition())
                        .subtotal(i.getPriceAtAddition().multiply(BigDecimal.valueOf(i.getQuantity())))
                        .estimatedDelivery(LocalDate.now().plusDays(5))
                        .build())
                .collect(Collectors.toList());

        BigDecimal subtotal = items.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = BigDecimal.ZERO;
        BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        BigDecimal total = subtotal.add(tax).add(shipping).subtract(discount).max(BigDecimal.ZERO);

        CartCouponResponse couponResp = coupon != null
                ? CartCouponResponse.builder().code(coupon.getCode()).discountAmount(discount).build()
                : null;

        return CartResponse.builder()
                .id(cart.getId())
                .items(items)
                .subtotal(subtotal)
                .taxAmount(tax)
                .shippingCharge(shipping)
                .discountAmount(discount)
                .coupon(couponResp)
                .total(total)
                .build();
    }
}
