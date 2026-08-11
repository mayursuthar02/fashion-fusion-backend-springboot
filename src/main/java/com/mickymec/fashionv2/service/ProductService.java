package com.mickymec.fashionv2.service;

import com.mickymec.fashionv2.dto.CreateProductRequest;
import com.mickymec.fashionv2.dto.FilterProductRequest;
import com.mickymec.fashionv2.dto.FilterPropertiesResponse;
import com.mickymec.fashionv2.dto.UpdateProductRequest;
import com.mickymec.fashionv2.model.Product;
import com.mickymec.fashionv2.model.User;
import com.mickymec.fashionv2.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final MongoTemplate mongoTemplate; //for distinct query

    //    Helper Methods
    private User getCurrentBusinessUser() {
        User user = (User) SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getPrincipal();
        if(!user.isBusinessAccount()) {
            throw new RuntimeException("This feature requires a business account.");
        }
        return user;
    }


    //Vendor Services
    public Product createProduct(CreateProductRequest request) {
        User vendor = getCurrentBusinessUser();

        if (request.getImages() == null || request.getImages().isEmpty()) {
            throw new RuntimeException("Images are required");
        }

        Product newProduct = Product.builder()
                .name(request.getName())
                .brandName(request.getBrandName())
                .description(request.getDescription())
                .price(request.getPrice())
                .category(request.getCategory())
                .subCategory(request.getSubCategory())
                .sizes(request.getSizes())
                .color(request.getColor())
                .material(request.getMaterial())
                .images(request.getImages())
                .stock(request.getStock())
                .discount(request.getDiscount() == null? 0 : request.getDiscount())
                .vendorId(vendor.getId())
                .build();

        return productRepository.save(newProduct);
    }

    public List<Product> getVendorProducts() {
        User currentUser = getCurrentBusinessUser();
        return productRepository.findByVendorIdOrderByCreatedAtDesc(currentUser.getId());
    }

    public Product updateProduct( String productId, UpdateProductRequest request) {

        User currentUser = getCurrentBusinessUser();

        Product product = productRepository
                .findByIdAndVendorId(
                        productId,
                        currentUser.getId()
                )
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        if (!product.getVendorId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }

        if (request.getName() != null)
            product.setName(request.getName());

        if (request.getBrandName() != null)
            product.setBrandName(request.getBrandName());

        if (request.getDescription() != null)
            product.setDescription(request.getDescription());

        if (request.getPrice() != null)
            product.setPrice(request.getPrice());

        if (request.getCategory() != null)
            product.setCategory(request.getCategory());

        if (request.getSubCategory() != null)
            product.setSubCategory(request.getSubCategory());

        if (request.getSizes() != null)
            product.setSizes(request.getSizes());

        if (request.getColor() != null)
            product.setColor(request.getColor());

        if (request.getMaterial() != null)
            product.setMaterial(request.getMaterial());

        if (request.getImages() != null)
            product.setImages(request.getImages());

        if (request.getStock() != null)
            product.setStock(request.getStock());

        if (request.getDiscount() != null)
            product.setDiscount(request.getDiscount());

        return productRepository.save(product);
    }

    public Map<String,String> deleteProduct(String productId) {
        User currentUser = getCurrentBusinessUser();
        Product product = productRepository.findByIdAndVendorId(productId,currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        productRepository.delete(product);
        return Map.of("message" , "Product Delete Successfully");
    }



    //Public Service
    public Product getProductDetails(String id) {
        return productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found."));
    }

    public List<Product> getProductByName(String name) {
        List<Product> products = productRepository.findByNameIgnoreCase(name);
        if (products.isEmpty()) {
            throw new RuntimeException("Product not found.");
        }
        return products;
    }

    public List<Product> getAllProducts() {
        List<Product> products = productRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        if (products.isEmpty()) {
            throw new RuntimeException("Products not found.");
        }
        return products;
    }

    public Page<Product> getAllProductsV2(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return productRepository.findAll(pageable);
    }

    public FilterPropertiesResponse getFilterProperties() {
        List<String> sizes = mongoTemplate.findDistinct(new Query(), "sizes", Product.class, String.class);

        List<String> colors = mongoTemplate.findDistinct(new Query(), "color", Product.class, String.class);

        List<String> brandNames = mongoTemplate.findDistinct(new Query(), "brandName", Product.class, String.class);

        Collections.sort(sizes);
        Collections.sort(colors);
        Collections.sort(brandNames);

        return new FilterPropertiesResponse(sizes, colors, brandNames);
    }

    public List<Product> getFilterProducts(FilterProductRequest request) {
        Query query = new Query();

        if (request.getCategory() != null) {
            query.addCriteria(Criteria.where("category").is(request.getCategory()));
        }

        if (request.getSubCategory() != null) {
            query.addCriteria(Criteria.where("subCategory").is(request.getSubCategory()));
        }

        if (request.getSizes() != null && !request.getSizes().isEmpty()) {
            query.addCriteria(Criteria.where("sizes").in(request.getSizes()));
        }

        if (request.getColors() != null && !request.getColors().isEmpty()) {
            query.addCriteria(Criteria.where("color").in(request.getColors()));
        }

        if (request.getBrandNames() != null && !request.getBrandNames().isEmpty()) {
            query.addCriteria(Criteria.where("brandName").in(request.getBrandNames()));
        }

        if (request.getMinPrice() != null && request.getMaxPrice() != null) {
            query.addCriteria(Criteria.where("price").gte(request.getMinPrice()).lte(request.getMaxPrice())
            );
        }

        query.with(Sort.by(Sort.Direction.DESC, "createdAt"));

        return mongoTemplate.find(query, Product.class);
    }

    public List<Product> searchProductV1(String query) {
        Criteria criteria = new Criteria().orOperator(
                Criteria.where("name").regex(query, "i"),
                Criteria.where("category").regex(query, "i"),
                Criteria.where("subCategory").regex(query, "i"),
                Criteria.where("color").regex(query, "i"),
                Criteria.where("brandName").regex(query, "i")
        );
        Query searchQuery = new Query(criteria);
        return mongoTemplate.find(searchQuery, Product.class);
    }


}

