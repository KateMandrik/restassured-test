package com.fakestore.helpers;

import com.fakestore.models.Cart;

/**
 * Считает позиции корзины как одно целое: число строк и суммарное количество.
 */
public final class CartLines {

    private CartLines() {
    }

    public static int lineCount(Cart cart) {
        return cart.getProducts() == null ? 0 : cart.getProducts().size();
    }

    public static int totalQuantity(Cart cart) {
        if (cart.getProducts() == null) {
            return 0;
        }
        return cart.getProducts().stream()
                .mapToInt(item -> item.getQuantity() == null ? 0 : item.getQuantity())
                .sum();
    }
}
