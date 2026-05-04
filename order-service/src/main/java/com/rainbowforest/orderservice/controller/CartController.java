package com.rainbowforest.orderservice.controller;

import com.rainbowforest.orderservice.http.header.HeaderGenerator;
import com.rainbowforest.orderservice.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import javax.servlet.http.HttpServletRequest;

@RestController
public class CartController {

	@Autowired
	CartService cartService;

	@Autowired
	private HeaderGenerator headerGenerator;

	@GetMapping(value = "/cart")
	public ResponseEntity<List<Object>> getCart(
			@CookieValue(value = "cartId", defaultValue = "") String cartId,
			@RequestHeader(value = "X-Cart-Id", required = false) String headerCartId) {
		
		String finalCartId = (headerCartId != null && !headerCartId.isEmpty()) ? headerCartId : cartId;
		
		if (finalCartId == null || finalCartId.isEmpty()) {
			return new ResponseEntity<List<Object>>(HttpStatus.OK);
		}
		List<Object> cart = cartService.getCart(finalCartId);
		return new ResponseEntity<List<Object>>(
				cart,
				headerGenerator.getHeadersForSuccessGetMethod(),
				HttpStatus.OK);
	}

	@PostMapping(value = "/cart")
	public ResponseEntity<List<Object>> addItemToCart(
			@RequestParam(value = "productId", required = false) Long productId,
			@RequestParam(value = "quantity", required = false) Integer quantity,
			@CookieValue(value = "cartId", defaultValue = "") String cartId,
			@RequestHeader(value = "X-Cart-Id", required = false) String headerCartId,
			HttpServletRequest request) {
		
		System.out.println("DEBUG: addItemToCart called - Flexible");
		System.out.println("DEBUG: productId=" + productId + ", quantity=" + quantity);
		System.out.println("DEBUG: cookie cartId='" + cartId + "'");
		System.out.println("DEBUG: header X-Cart-Id='" + headerCartId + "'");

		if (productId == null || quantity == null) {
			System.out.println("DEBUG: Missing productId or quantity");
			return new ResponseEntity<List<Object>>(HttpStatus.BAD_REQUEST);
		}

		String finalCartId = (headerCartId != null && !headerCartId.isEmpty()) ? headerCartId : cartId;
		System.out.println("DEBUG: finalCartId='" + finalCartId + "'");

		if (finalCartId == null || finalCartId.isEmpty()) {
			System.out.println("DEBUG: finalCartId is empty, returning BAD_REQUEST");
			return new ResponseEntity<List<Object>>(HttpStatus.BAD_REQUEST);
		}

		try {
			// Thực hiện thêm sản phẩm
			if (cartService.checkIfItemIsExist(finalCartId, productId)) {
				cartService.changeItemQuantity(finalCartId, productId, quantity);
			} else {
				cartService.addItemToCart(finalCartId, productId, quantity);
			}
			
			// Lấy giỏ hàng MỚI sau khi đã thêm để trả về
			List<Object> updatedCart = cartService.getCart(finalCartId);
			System.out.println("DEBUG: Item added successfully. Cart size: " + (updatedCart != null ? updatedCart.size() : 0));
			
			return new ResponseEntity<List<Object>>(
					updatedCart,
					headerGenerator.getHeadersForSuccessPostMethod(request, 1L),
					HttpStatus.CREATED);
		} catch (Exception e) {
			System.out.println("DEBUG: EXCEPTION in addItemToCart: " + e.getMessage());
			e.printStackTrace();
			// Trả về 500 kèm thông báo lỗi thay vì 400 mơ hồ
			return new ResponseEntity<List<Object>>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@DeleteMapping(value = "/cart", params = "productId")
	public ResponseEntity<Void> removeItemFromCart(
			@RequestParam("productId") Long productId,
			@CookieValue(value = "cartId", defaultValue = "") String cartId,
			@RequestHeader(value = "X-Cart-Id", required = false) String headerCartId) {
		
		String finalCartId = (headerCartId != null && !headerCartId.isEmpty()) ? headerCartId : cartId;
		
		if (finalCartId != null && !finalCartId.isEmpty()) {
			cartService.deleteItemFromCart(finalCartId, productId);
			return new ResponseEntity<Void>(
					headerGenerator.getHeadersForSuccessGetMethod(),
					HttpStatus.OK);
		}
		return new ResponseEntity<Void>(HttpStatus.NOT_FOUND);
	}
}
