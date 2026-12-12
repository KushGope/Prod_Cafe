
package com.floras.cafe.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.floras.cafe.dto.request.UpdateOrderDto;
import com.floras.cafe.dto.response.OrderResponseDto;
import com.floras.cafe.dto.response.UserResponseDto;
import com.floras.cafe.model.MenuItem;
import com.floras.cafe.model.ShopSettings;
import com.floras.cafe.model.User;
import com.floras.cafe.service.MenuImageService;
import com.floras.cafe.service.OrderService;
import com.floras.cafe.service.ShopService;
import com.floras.cafe.service.UserService;

import lombok.RequiredArgsConstructor;

// @Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

        private final UserService userService;
        private final OrderService orderService;
        private final ShopService shopService;
        private final MenuImageService menuImageService;

        // Get all customers
        @GetMapping("/customers")
        public ResponseEntity<List<UserResponseDto>> getAllCustomers() {

                return ResponseEntity.ok(userService.getAllCustomers());
        }

        // Get all orders
        @GetMapping("/orders")
        public ResponseEntity<List<OrderResponseDto>> getAllOrders() {

                return ResponseEntity.ok(
                                orderService.getAllOrders());
        }

        // update Order status
        @PatchMapping("/orders/{orderId}/status")
        public ResponseEntity<Void> updateOrder(
                        @PathVariable String orderId,
                        @RequestBody UpdateOrderDto request) {

                orderService.updateOrder(
                                orderId,
                                request.getStatus());

                return ResponseEntity.noContent().build();
        }

        // image upload
        @PutMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<MenuItem> uploadMenuImage(
                        @PathVariable Long id,
                        @RequestParam("file") MultipartFile file) {

                MenuItem updatedMenuItem = menuImageService.uploadImage(id, file);

                return ResponseEntity.ok(updatedMenuItem);
        }

        // Shut down / Open
        @PutMapping("/shop/status")
        public ResponseEntity<ShopSettings> updateShopStatus(
                        @RequestBody Map<String, Boolean> request) {

                boolean open = request.get("open");

                return ResponseEntity.ok(
                                shopService.updateStatus(open));
        }

        private UserResponseDto mapToResponse(User user) {
                return UserResponseDto.builder()
                                .id(user.getId())
                                .username(user.getUsername())
                                .name(user.getName())
                                .role(user.getRole())
                                .createdAt(user.getCreatedAt())
                                .build();
        }

}
