package com.bookworm.shipping.service;

import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.shipping.dto.ShipmentEventResponse;
import com.bookworm.shipping.dto.ShipmentResponse;
import com.bookworm.shipping.entity.Shipment;
import com.bookworm.shipping.entity.ShipmentEvent;
import com.bookworm.shipping.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;

    @Transactional
    public Shipment createForOrder(UUID orderId) {
        String trackingNum = "BWT-" + System.currentTimeMillis();
        Shipment shipment = Shipment.builder()
                .orderId(orderId)
                .trackingNumber(trackingNum)
                .status("PREPARING")
                .estimatedDelivery(LocalDate.now().plusDays(5))
                .build();

        ShipmentEvent event = ShipmentEvent.builder()
                .shipment(shipment)
                .status("PREPARING")
                .description("Order received and being prepared for dispatch")
                .location("Warehouse")
                .build();
        shipment.getEvents().add(event);

        return shipmentRepository.save(shipment);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getByOrderId(UUID orderId) {
        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found for order: " + orderId));
        return toResponse(shipment);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getTracking(UUID shipmentId) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + shipmentId));
        return toResponse(shipment);
    }

    private ShipmentResponse toResponse(Shipment s) {
        List<ShipmentEventResponse> events = s.getEvents().stream()
                .map(e -> ShipmentEventResponse.builder()
                        .id(e.getId())
                        .status(e.getStatus())
                        .description(e.getDescription())
                        .location(e.getLocation())
                        .occurredAt(e.getOccurredAt())
                        .build())
                .collect(Collectors.toList());

        return ShipmentResponse.builder()
                .id(s.getId())
                .orderId(s.getOrderId())
                .trackingNumber(s.getTrackingNumber())
                .carrier(s.getCarrier())
                .status(s.getStatus())
                .estimatedDelivery(s.getEstimatedDelivery())
                .actualDelivery(s.getActualDelivery())
                .events(events)
                .build();
    }
}
