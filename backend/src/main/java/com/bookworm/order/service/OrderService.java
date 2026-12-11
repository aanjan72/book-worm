package com.bookworm.order.service;

import com.bookworm.catalog.entity.Book;
import com.bookworm.catalog.entity.BookFormat;
import com.bookworm.catalog.repository.BookRepository;
import com.bookworm.common.dto.PageableResponse;
import com.bookworm.exception.OrderCancellationException;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.order.dto.*;
import com.bookworm.order.entity.Order;
import com.bookworm.order.entity.OrderAddress;
import com.bookworm.order.entity.OrderItem;
import com.bookworm.order.repository.OrderRepository;
import com.bookworm.shipping.service.ShipmentService;
import com.bookworm.shopping.entity.Cart;
import com.bookworm.shopping.entity.CartItem;
import com.bookworm.shopping.repository.CartRepository;
import com.bookworm.user.entity.Address;
import com.bookworm.user.repository.AddressRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.10");
    private static final long CANCEL_WINDOW_HOURS = 48;

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final BookRepository bookRepository;
    private final AddressRepository addressRepository;
    private final ShipmentService shipmentService;

    private static final AtomicInteger SEQ = new AtomicInteger(1000);

    @Transactional
    public OrderPlacedResponse placeOrder(UUID userId, PlaceOrderRequest request) {
        // Load cart
        Cart cart = cartRepository.findById(request.getCartId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found: " + request.getCartId()));
        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cannot place order with an empty cart");
        }

        // Load delivery address
        Address address = addressRepository.findByIdAndUserIdAndDeletedAtIsNull(request.getAddressId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + request.getAddressId()));

        // Build order items (snapshot prices and details at order time)
        List<OrderItem> orderItems = cart.getItems().stream().map(ci -> {
            Book book = bookRepository.findByIdAndDeletedAtIsNull(ci.getBookId())
                    .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + ci.getBookId()));
            BookFormat fmt = book.getFormats().stream()
                    .filter(f -> f.getId().equals(ci.getFormatId()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Format not found: " + ci.getFormatId()));

            String authors = book.getAuthors().stream()
                    .map(a -> a.getName()).collect(Collectors.joining(", "));

            BigDecimal lineTotal = ci.getPriceAtAddition().multiply(BigDecimal.valueOf(ci.getQuantity()));
            return OrderItem.builder()
                    .bookId(book.getId())
                    .formatId(fmt.getId())
                    .titleSnapshot(book.getTitle())
                    .authorSnapshot(authors.isBlank() ? "Unknown Author" : authors)
                    .formatSnapshot(fmt.getFormatType())
                    .price(ci.getPriceAtAddition())
                    .quantity(ci.getQuantity())
                    .subtotal(lineTotal)
                    .estimatedDelivery(LocalDate.now().plusDays(5))
                    .build();
        }).collect(Collectors.toList());

        BigDecimal subtotal = orderItems.stream()
                .map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(tax);

        String orderNumber = "BW-" + System.currentTimeMillis() % 1_000_000 + "-" + SEQ.incrementAndGet();

        Order order = Order.builder()
                .userId(userId)
                .orderNumber(orderNumber)
                .status("PLACED")
                .subtotal(subtotal)
                .taxAmount(tax)
                .shippingCharge(BigDecimal.ZERO)
                .discountAmount(BigDecimal.ZERO)
                .totalAmount(total)
                .placedAt(OffsetDateTime.now())
                .notes(request.getNotes())
                .build();

        // Link items
        orderItems.forEach(i -> { i.setOrder(order); order.getItems().add(i); });

        // Snapshot delivery address
        OrderAddress snap = OrderAddress.builder()
                .order(order)
                .firstName(address.getFirstName())
                .lastName(address.getLastName())
                .addressLine1(address.getAddressLine1())
                .addressLine2(address.getAddressLine2())
                .city(address.getCity())
                .state(address.getState())
                .postalCode(address.getPostalCode())
                .country(address.getCountry())
                .phone(address.getPhone())
                .email(address.getEmail())
                .build();
        order.setDeliveryAddress(snap);

        Order saved = orderRepository.save(order);

        // Mark cart as checked out
        cart.setStatus("CHECKED_OUT");
        cartRepository.save(cart);

        // Create shipment record
        shipmentService.createForOrder(saved.getId());

        log.info("Order placed: {} for user {}", saved.getOrderNumber(), userId);
        return OrderPlacedResponse.builder()
                .orderId(saved.getId())
                .orderNumber(saved.getOrderNumber())
                .status(saved.getStatus())
                .total(saved.getTotalAmount())
                .placedAt(saved.getPlacedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public PageableResponse<OrderSummaryResponse> listOrders(UUID userId, Pageable pageable) {
        return PageableResponse.from(
                orderRepository.findByUserIdOrderByPlacedAtDesc(userId, pageable)
                        .map(o -> OrderSummaryResponse.builder()
                                .id(o.getId())
                                .orderNumber(o.getOrderNumber())
                                .status(o.getStatus())
                                .totalAmount(o.getTotalAmount())
                                .itemCount(o.getItems().size())
                                .placedAt(o.getPlacedAt())
                                .build()));
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse getOrder(UUID orderId, UUID userId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        return toDetail(order);
    }

    @Transactional
    public void cancelOrder(UUID orderId, UUID userId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if ("SHIPPED".equals(order.getStatus()) || "DELIVERED".equals(order.getStatus())) {
            throw new OrderCancellationException("Cannot cancel an order that is already " + order.getStatus());
        }
        if ("CANCELLED".equals(order.getStatus())) {
            throw new OrderCancellationException("Order is already cancelled");
        }
        long hoursSincePlaced = java.time.Duration.between(order.getPlacedAt(), OffsetDateTime.now()).toHours();
        if (hoursSincePlaced > CANCEL_WINDOW_HOURS) {
            throw new OrderCancellationException("Cancellation window of 48 hours has passed");
        }

        order.setStatus("CANCELLED");
        order.setCancelledAt(OffsetDateTime.now());
        orderRepository.save(order);
        log.info("Order cancelled: {} by user {}", order.getOrderNumber(), userId);
    }

    private OrderDetailResponse toDetail(Order o) {
        List<OrderItemResponse> items = o.getItems().stream()
                .map(i -> OrderItemResponse.builder()
                        .id(i.getId())
                        .bookId(i.getBookId())
                        .formatId(i.getFormatId())
                        .titleSnapshot(i.getTitleSnapshot())
                        .authorSnapshot(i.getAuthorSnapshot())
                        .formatSnapshot(i.getFormatSnapshot())
                        .price(i.getPrice())
                        .quantity(i.getQuantity())
                        .subtotal(i.getSubtotal())
                        .estimatedDelivery(i.getEstimatedDelivery())
                        .build())
                .collect(Collectors.toList());

        OrderAddressResponse addr = null;
        if (o.getDeliveryAddress() != null) {
            OrderAddress a = o.getDeliveryAddress();
            addr = OrderAddressResponse.builder()
                    .firstName(a.getFirstName()).lastName(a.getLastName())
                    .addressLine1(a.getAddressLine1()).addressLine2(a.getAddressLine2())
                    .city(a.getCity()).state(a.getState())
                    .postalCode(a.getPostalCode()).country(a.getCountry())
                    .phone(a.getPhone()).email(a.getEmail())
                    .build();
        }

        return OrderDetailResponse.builder()
                .id(o.getId())
                .orderNumber(o.getOrderNumber())
                .status(o.getStatus())
                .subtotal(o.getSubtotal())
                .taxAmount(o.getTaxAmount())
                .shippingCharge(o.getShippingCharge())
                .discountAmount(o.getDiscountAmount())
                .totalAmount(o.getTotalAmount())
                .placedAt(o.getPlacedAt())
                .cancelledAt(o.getCancelledAt())
                .items(items)
                .deliveryAddress(addr)
                .build();
    }
}
