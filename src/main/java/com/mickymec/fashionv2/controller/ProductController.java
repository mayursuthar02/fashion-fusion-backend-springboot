package com.mickymec.fashionv2.controller;

import com.mickymec.fashionv2.dto.CreateProductRequest;
import com.mickymec.fashionv2.dto.FilterProductRequest;
import com.mickymec.fashionv2.dto.UpdateProductRequest;
import com.mickymec.fashionv2.model.Product;
import com.mickymec.fashionv2.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;


    //    Vendor APIs
    @PostMapping("/create")
    public ResponseEntity<?> createProduct(@RequestBody CreateProductRequest request) {
        return ResponseEntity.ok(productService.createProduct(request));
    }

    @GetMapping("/vendor")
    public ResponseEntity<?> getVendorProducts() {
        return ResponseEntity.ok(productService.getVendorProducts());
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable String id, @RequestBody UpdateProductRequest request ) {
        Product updatedProduct = productService.updateProduct(id, request);
        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable String id) {
//        productService.deleteProduct(id);
        return ResponseEntity.ok(productService.deleteProduct(id));
    }

//    Public APIs

    @GetMapping("/get-product-details/{id}")
    public ResponseEntity<?> getProductDetails(@PathVariable String id) {
        return ResponseEntity.ok(productService.getProductDetails(id));
    }

    @GetMapping("/get-product/{name}")
    public ResponseEntity<?> getProductByName(@PathVariable String name) {
        return ResponseEntity.ok(productService.getProductByName(name));
    }

    @GetMapping("/get-all-product")
    public ResponseEntity<?> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/filter-properties")
    public ResponseEntity<?> getFilterProperties() {
        return ResponseEntity.ok(productService.getFilterProperties());
    }

    @PostMapping("/get-filter-product")
    public ResponseEntity<?> getFilterProducts(@RequestBody FilterProductRequest request) {
        return ResponseEntity.ok(productService.getFilterProducts(request));
    }

    @GetMapping("/v1/search/{query}")
    public ResponseEntity<?> searchProductV1(@PathVariable String query) {
        return ResponseEntity.ok(productService.searchProductV1(query));
    }

    @GetMapping("/v2/search")
    public ResponseEntity<?> searchProductV2(@RequestParam String q) {
        return ResponseEntity.ok(productService.searchProductV1(q));
    }


    //V2
    @GetMapping("/v2/get-all-product")
    public ResponseEntity<?> getAllProductsV2(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(productService.getAllProductsV2(page, size));
    }


}
