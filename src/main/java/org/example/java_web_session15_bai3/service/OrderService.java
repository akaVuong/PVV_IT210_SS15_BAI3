package org.example.java_web_session15_bai3.service;

import lombok.RequiredArgsConstructor;
import org.example.java_web_session15_bai3.model.Order;
import org.example.java_web_session15_bai3.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public Page<Order> getOrdersByUser(
            Long userId,
            int page,
            int size,
            String status,
            String sortBy,
            String direction
    ) {
        // Bẫy 1: page âm
        if (page < 0) {
            page = 0;
        }

        // Bẫy 2: sortBy không hợp lệ
        List<String> validSortFields = List.of("createdAt", "totalPrice");

        if (!validSortFields.contains(sortBy)) {
            sortBy = "createdAt";
        }

        // direction
        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Order> result;

        if (status == null || status.equalsIgnoreCase("ALL")) {
            result = orderRepository.findByUserId(userId, pageable);
        } else {
            result = orderRepository.findByUserIdAndStatus(userId, status, pageable);
        }

        // Bẫy 1: page > totalPages
        if (page >= result.getTotalPages() && result.getTotalPages() > 0) {
            pageable = PageRequest.of(result.getTotalPages() - 1, size, sort);

            if (status == null || status.equalsIgnoreCase("ALL")) {
                result = orderRepository.findByUserId(userId, pageable);
            } else {
                result = orderRepository.findByUserIdAndStatus(userId, status, pageable);
            }
        }

        return result;
    }
}
