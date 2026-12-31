package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    public ShoppingCart getByUserId(int userId)
    {
        // load the user's cart rows, look up each product, and build the ShoppingCart

        // Create a cart, it starts empty
        ShoppingCart cart = new ShoppingCart();

        // Load the user's cart and items if there are any
        List<CartItem> cartItems = shoppingCartRepository.findByUserId(userId);

        for (CartItem cartItem : cartItems)
        {
            // For each cart item, load the product
            Product product = productService.getById(cartItem.getProductId());

            ShoppingCartItem item = new ShoppingCartItem();

            // Create a Shopping cart item for each product
            item.setProduct(product);
            item.setQuantity(cartItem.getQuantity());

            // Add the shopping cart item to the cart
            cart.add(item);
        }
        return cart;
    }

    // add additional methods here

    @Transactional
    public ShoppingCart addProduct(int userId, int productId)
    {

        // Does the product exist?
        Product product = productService.getById(productId);
        if (product == null){
            return null;
        }
        // Is the product already in the cart?
        CartItem cartItem = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        // If it isn't already in cart, create the item
        if (cartItem == null) {
            cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(productId);
            cartItem.setQuantity(1);
        }
        // If it is already in the cart, just bump up the quantity by 1
        else {
            cartItem.setQuantity(cartItem.getQuantity() + 1);
        }
        // Save the updated cart item in the database
        shoppingCartRepository.save(cartItem);

        // return the shopping cart to the controller
        return getByUserId(userId);
    }

    @Transactional
    public ShoppingCart updateQuantity(int userId, int productId, int quantity) {

        // Get the cart item
        CartItem cartItem = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        // Make sure the cart item actually exists
        if (cartItem == null) {
            return null;
        }

        // Set the new quantity
        cartItem.setQuantity(quantity);

        // Save the updated cart item
        shoppingCartRepository.save(cartItem);

        // Return the shopping cart
        return getByUserId(userId);
    }

    @Transactional
    public ShoppingCart clearCart(int userId)
    {
        shoppingCartRepository.deleteByUserId(userId);
        return new ShoppingCart();
    }
}
