package com.project.controller;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.project.model.Product;

import com.project.repository.ProductRepo;
import com.project.service.ProductService;
import com.sun.net.httpserver.HttpServer;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class ProductController {

	private final ProductRepo productRepo;

	@Autowired
	ProductService service;

	ProductController(ProductRepo productRepo) {
		this.productRepo = productRepo;
	}

	@GetMapping("/products")
	public ResponseEntity<List<Product>> getAllProducts() {
		return new ResponseEntity<>(service.getAllProducts(), HttpStatus.OK);
	}

	@GetMapping("/product/{id}")
	public ResponseEntity<Product> getProductById(@PathVariable int id) {
		Product product = service.getById(id);

		if (product != null)
			return new ResponseEntity<>(service.getById(id), HttpStatus.OK);
		else {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}

	}

	@PostMapping("/product")
	public ResponseEntity<?> addProduct(@RequestPart Product product, @RequestPart MultipartFile imageFile) {

		System.out.println("The Request is comming ....");

		try {
			Product product2 = service.addProduct(product, imageFile);
			System.out.println("Calling the addproduct in the service...");
			return new ResponseEntity<>(product2, HttpStatus.CREATED);

		} catch (Exception e) {
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}

	}

	@GetMapping("product/{productId}/image")
	public ResponseEntity<byte[]> getImageByProductId(@PathVariable int productId) {
		Product product1 = service.getById(productId);

		byte[] imgaeFile = product1.getImageData();

		return ResponseEntity.ok().contentType(MediaType.valueOf(product1.getImageType())).body(imgaeFile);

	}

	@PutMapping("/product/{id}")
	public ResponseEntity<String> updateProduct(@PathVariable int id, @RequestPart Product product,
			@RequestPart MultipartFile imageFile) {

		System.out.println("Request is comming for updating product");
		Product updateProduct = null;
		try {
			updateProduct = service.updateProduct(id, product, imageFile);

		} catch (Exception e) {
			System.out.println(e.getMessage());
		}

		if (updateProduct != null) {
			return new ResponseEntity<String>("Updated ", HttpStatus.OK);
		} else {
			return new ResponseEntity<String>("not Updated", HttpStatus.BAD_REQUEST);
		}

	}

	@DeleteMapping("/product/{id}")
	public ResponseEntity<String> deleteProduct(@PathVariable int id) {
		System.out.println("THE DELETE REQUEST IS COMMING");
		service.deleteProduct(id);

		return new ResponseEntity<String>("deleted", HttpStatus.OK);
	}

	@GetMapping("/products/search")
	public ResponseEntity<Product> serachProducts(@RequestParam String keyword) {
		System.out.println("searching keyword with : " + keyword);

		List<Product> products = service.searchProducts(keyword);

		return new ResponseEntity<Product>((@Nullable Product) products, HttpStatus.OK);

	}

}
