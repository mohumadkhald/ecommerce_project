package com.projects.ecommerce.cart;

import com.projects.ecommerce.product.domain.Color;
import com.projects.ecommerce.product.domain.Product;
import com.projects.ecommerce.product.domain.ProductVariation;
import com.projects.ecommerce.product.domain.Size;
import com.projects.ecommerce.product.service.ProductCommandService;
import com.projects.ecommerce.product.service.impl.ProdcutVariationService;
import com.projects.ecommerce.user.expetion.NotFoundException;
import com.projects.ecommerce.user.model.User;
import com.projects.ecommerce.user.repository.UserRepo;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import org.springframework.cache.annotation.Cacheable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class CartService {

    private CartRepository cartRepository;

    private CartItemRepository cartItemRepository;

    private ProdcutVariationService prodcutVariationService;

    @Autowired
    private UserRepo userRepository;
    @Autowired
    private ProductCommandService productServiceImpl;

    @Transactional
    public Cart getOrCreateCart(Integer userId) {
        // First try to find existing cart
        Optional<Cart> optionalCart = cartRepository.findByUserId(userId);
        if (optionalCart.isPresent()) {
            return optionalCart.get();
        }

        // No cart exists → create new one
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = Cart.builder()
                .user(user)
                .items(new ArrayList<>())
                .build();

        try {
            return cartRepository.save(cart);
        } catch (DataIntegrityViolationException e) {
            // Another thread inserted a cart at the same time → reload
            return cartRepository.findByUserId(userId)
                    .orElseThrow(() -> new RuntimeException("Cart creation failed"));
        }
    }

    @CacheEvict(value = "cartByUser", key = "#userId")
    public CartItemDto addProductToCart(Integer userId, CartRequest cartRequest) {
        Cart cart = getOrCreateCart(userId);
        CartItem cartItem = new CartItem();
        ProductVariation productVariation = prodcutVariationService.findByProductIdAndColorAndSize(
                cartRequest.getProductId(),
                Color.valueOf(cartRequest.getColor()),
                cartRequest.getSize()
        );
        if (productVariation == null) {
            Product product = productServiceImpl.findProductById(cartRequest.getProductId());
            ProductVariation newProductVariation = new ProductVariation();
            newProductVariation.setColor(Color.valueOf(cartRequest.getColor()));
            newProductVariation.setSize(Size.valueOf(cartRequest.getSize()));
            newProductVariation.setQuantity(0);
            newProductVariation.setProduct(
                    product
            );
            prodcutVariationService.save(newProductVariation);
            productVariation = newProductVariation;
        }
        // Check if the cart already contains this product variation
        ProductVariation finalProductVariation = productVariation;
        Optional<CartItem> existingCartItem = cart.getItems().stream()
                .filter(item -> item.getProductVariation().getId().equals(finalProductVariation.getId()))
                .findFirst();

        if (existingCartItem.isPresent())
        {
            CartItem cartItem1 = existingCartItem.get();
            cartItem1.setQuantity(existingCartItem.get().getQuantity() + cartRequest.getQuantity());
            cartItem1.setPrice(existingCartItem.get().getPrice() + cartRequest.getQuantity() * productVariation.getProduct().getPrice());
            cartItem = cartItem1;
        } else {
            cartItem.setQuantity(cartRequest.getQuantity());
            cartItem.setCart(cart);
            cartItem.setProductVariation(productVariation);
            Product product = productVariation.getProduct();
            cartItem.setPrice(product.getPrice() * cartRequest.getQuantity());
        }

        return CartItemMappingHelper.map(cartItemRepository.save(cartItem));
    }

    @CacheEvict(value = "cartByUser", key = "#userId")
    public void removeItemFromCart(Integer userId, Integer itemId) {
        Cart cart = getOrCreateCart(userId);

        // Remove the item with the matching itemId
        cart.getItems().removeIf(item -> item.getId().equals(itemId));

        // Save the updated cart
        cartRepository.save(cart);
    }

    public Double calculateTotal(Integer userId) {
        Cart cart = getOrCreateCart(userId);
        return cart.getItems().stream()
                .mapToDouble(CartItem::getPrice)
                .sum();
    }

    @Cacheable(value = "cartByUser", key = "#userId")
    public List<CartItemDto> getAllItem(Integer userId) {
        Cart cart = getOrCreateCart(userId);

        return cart.getItems().stream()
                .map(CartItemMappingHelper::map)
                .collect(Collectors.toList());
    }


    @CacheEvict(value = "cartByUser", key = "#userId")
    public void syncCart(Integer userId, List<CartRequest> cartItems) {
        // Retrieve user cart from the database
        Cart cart = getOrCreateCart(userId);

        // Create or update cart items based on the data received from the client
        List<CartItem> newCartItems = new ArrayList<>();

        for (CartRequest dto : cartItems) {
            ProductVariation productVariation = prodcutVariationService.findByProductIdAndColorAndSize(
                    dto.getProductId(),
                    Color.valueOf(dto.getColor()),
                    dto.getSize()
            );

            if (productVariation == null) {
                throw new RuntimeException("Product variation not found");
            }

            // Check if the cart already contains this product variation
            Optional<CartItem> existingCartItem = cart.getItems().stream()
                    .filter(item -> item.getProductVariation().getId().equals(productVariation.getId()))
                    .findFirst();

            if (existingCartItem.isPresent()) {
                // Update the quantity and price of the existing cart item
                CartItem cartItem = existingCartItem.get();
                cartItem.setQuantity(cartItem.getQuantity() + dto.getQuantity());
                cartItem.setPrice(cartItem.getQuantity() * dto.getPrice());
                newCartItems.add(cartItem);
            } else {
                // Create a new cart item
                CartItem cartItem = new CartItem();
                cartItem.setCart(cart);
                cartItem.setPrice(dto.getQuantity() * dto.getPrice());
                cartItem.setQuantity(dto.getQuantity());
                cartItem.setProductVariation(productVariation);
                newCartItems.add(cartItem);
            }
        }

        // Save new or updated cart items to the database
        cartItemRepository.saveAll(newCartItems);
    }


    @CacheEvict(value = "cartByUser", key = "#userId")
    public void removeAllItemsFromCart(Integer userId) {
        // Retrieve the cart associated with the given user ID
        Cart cart = getOrCreateCart(userId);

        if (cart != null) {
            // Clear all items from the cart
            cart.getItems().clear();

            // Save the updated cart
            cartRepository.save(cart);
        } else {
            throw new IllegalArgumentException("Cart not found for user ID: " + userId);
        }
    }

    @CacheEvict(value = "cartByUser", key = "#userId")
    public CartItemDto editQuantity(Integer userId, Integer itemId, String state) {
        Optional<CartItem> cartItemOptional = cartItemRepository.findById(itemId);

        if (cartItemOptional.isPresent() && cartItemOptional.get().getCart().getUser().getId().equals(userId)) {
            CartItem cartItem = cartItemOptional.get();

            if ("INCREASE".equals(state)) {
                cartItem.setQuantity(cartItem.getQuantity() + 1);
                cartItem.setPrice(cartItem.getQuantity() * cartItem.getProductVariation().getProduct().getPrice());
                cartItemRepository.save(cartItem);
                return CartItemMappingHelper.map(cartItem);
            } else if ("DECREASE".equals(state)) {
                if (cartItem.getQuantity() > 1) {
                    cartItem.setQuantity(cartItem.getQuantity() - 1);
                    cartItem.setPrice(cartItem.getQuantity() * cartItem.getProductVariation().getProduct().getPrice());
                    cartItemRepository.save(cartItem);
                    return CartItemMappingHelper.map(cartItem);
                } else {
                    // Quantity is 1 → delete item
                    cartItemRepository.delete(cartItem);
                    return null; // or return some DTO indicating deletion
                }
            } else {
                throw new IllegalArgumentException("Invalid state: " + state);
            }

        } else {
            throw new NotFoundException("Item", "Not Found");
        }
    }

    public int getCount(Integer userId) {
        Cart cart = getOrCreateCart(userId);
        return cart.getItems().size();
    }
}
