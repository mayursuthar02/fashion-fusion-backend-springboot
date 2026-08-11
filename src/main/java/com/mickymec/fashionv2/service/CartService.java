package com.mickymec.fashionv2.service;

import com.mickymec.fashionv2.dto.AddToCartRequest;
import com.mickymec.fashionv2.dto.CartResponse;
import com.mickymec.fashionv2.dto.DeleteCartRequest;
import com.mickymec.fashionv2.dto.UpdateCartQuantityRequest;
import com.mickymec.fashionv2.model.Cart;
import com.mickymec.fashionv2.model.Product;
import com.mickymec.fashionv2.model.User;
import com.mickymec.fashionv2.repository.CartRepository;
import com.mickymec.fashionv2.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public Cart addToCart(AddToCartRequest request) {

        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Cart existingCart = cartRepository.findByProductIdAndUserIdAndSize( request.getProductId(), currentUser.getId(), request.getSize() ).orElse(null);

        if (existingCart != null) {
            existingCart.setQuantity(existingCart.getQuantity() + 1);
            return cartRepository.save(existingCart);
        }

        Product product = productRepository.findById(request.getProductId()).orElseThrow(() ->new RuntimeException("Product not found"));

        Cart cart = Cart.builder()
                .productId(product.getId())
                .userId(currentUser.getId())
                .quantity(1)
                .size(request.getSize())
                .price(product.getPrice())
                .discount(product.getDiscount())
                .build();

        return cartRepository.save(cart);
    }

    public List<CartResponse> getCartItems() {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        List<Cart> cartItems = cartRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());

        return cartItems.stream().map(
                cart -> {
                    Product product = productRepository.findById(cart.getProductId()).orElse(null);
                    return CartResponse.builder()
                            .cartId(cart.getId())
                            .productId(cart.getProductId())
                            .name(product != null ? product.getName() : null)
                            .brandName(product != null ? product.getBrandName() : null)
                            .category(product != null ? product.getCategory() : null)
                            .subCategory(product != null ? product.getSubCategory() : null)
                            .color(product != null ? product.getColor() : null)
                            .images(product != null ? product.getImages() : null)
                            .price(cart.getPrice())
                            .discount(cart.getDiscount())
                            .vendorId(product != null ? product.getVendorId() : null)
                            .size(cart.getSize())
                            .quantity(cart.getQuantity())
                            .build();
                }
        ).toList();
    }

    public Cart updateQuantity(UpdateCartQuantityRequest request) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Cart cart = cartRepository.findById(request.getCartId()).orElseThrow(() ->new RuntimeException("Cart item not found"));

        // Ownership check
        if (!cart.getUserId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }
        cart.setQuantity(request.getQuantity());
        return cartRepository.save(cart);
    }

    public String deleteCart(DeleteCartRequest request) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Cart cart = cartRepository.findById(request.getCartId()).orElseThrow(() -> new RuntimeException("Cart Not Found"));

        if(!cart.getUserId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }
        cartRepository.delete(cart);
        return "Cart delete successfully";
    }

    public Map<String, String> deleteUserCarts() {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        long deletedCount = cartRepository.deleteByUserId(currentUser.getId());
        if (deletedCount == 0) {
            throw new RuntimeException("No cart items found for this user.");
        }
        return Map.of("message", "Cart cleared successfully.");
    }
}