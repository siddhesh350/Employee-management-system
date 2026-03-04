package com.project.service;


import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.project.controller.ProductController;

import com.project.model.Product;
import com.project.repository.ProductRepo;

import jakarta.transaction.Transactional;

@Service
public class ProductService {

   
	
	@Autowired
	ProductRepo repo;

   
	public List<Product> getAllProducts(){
		return repo.findAll();
	}

	public Product getById(int id) {
	 
		return repo.findById(id).orElse(new Product());
	}

	public Product addProduct(Product product, MultipartFile imageFile) throws IOException {
		product.setImageName(imageFile.getOriginalFilename());
		product.setImageType(imageFile.getContentType());
		product.setImageData(imageFile.getBytes());
		System.out.println("The request is in addProduct method");
		
	  return	repo.save(product);
	  
				
	}
	
	
	@Transactional
	public Product updateProduct(int id, Product product, MultipartFile imageFile) throws IOException {

	    Product existing = repo.findById(id)
	            .orElseThrow(() -> new RuntimeException("Product not found"));

	    // 🔹 Update normal fields
	    existing.setName(product.getName());
	    existing.setBrand(product.getBrand());
	    existing.setCategory(product.getCategory());
	    existing.setDescription(product.getDescription());
	    existing.setPrice(product.getPrice());
	    existing.setQuantity(product.getQuantity());
	    existing.setAvailable(product.getAvailable());


	    // 🔹 Update image only if provided
	    if (imageFile != null && !imageFile.isEmpty()) {
	        existing.setImageName(imageFile.getOriginalFilename());
	        existing.setImageType(imageFile.getContentType());
	        existing.setImageData(imageFile.getBytes());
	    }

	    return repo.save(existing); // 🔥 UPDATE happens here
	}

	@Transactional
	public void deleteProduct(int id) {
		repo.deleteById(id);
	}

	public List<Product> searchProducts(String keyword) {
		
		List<Product> products = repo.searchProduct(keyword);
		
		return products;
	}
	
}
