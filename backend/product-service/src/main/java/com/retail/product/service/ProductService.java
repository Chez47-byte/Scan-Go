package com.retail.product.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.retail.common.domain.dto.ProductDto;
import com.retail.common.domain.exception.DuplicateResourceException;
import com.retail.common.domain.exception.ResourceNotFoundException;
import com.retail.common.domain.util.BillCalculator;
import com.retail.product.api.ProductDtos.CreateProductRequest;
import com.retail.product.api.ProductDtos.UpdateProductRequest;
import com.retail.product.domain.ActiveProduct;
import com.retail.product.repo.ActiveProductRepository;
import com.retail.utils.S3Util;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProductService {
  private final ActiveProductRepository products;
  private final S3Util s3Util;
  private final ObjectMapper mapper;

  public ProductService(ActiveProductRepository products, S3Util s3Util, ObjectMapper mapper) {
    this.products = products; this.s3Util = s3Util; this.mapper = mapper;
  }

  public ProductDto getById(String id) {
    return products.findById(id).map(this::toDto).orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
  }

  public Page<ProductDto> listProducts(String category, String search, boolean lowStock, int page, int size) {
    return products.findAll((root, query, cb) -> {
      List<Predicate> ps = new ArrayList<>();
      if (category != null && !category.isBlank()) ps.add(cb.equal(root.get("category"), category));
      if (lowStock) ps.add(cb.lessThan(root.get("stockQty"), 5));
      if (search != null && !search.isBlank()) {
        String like = "%" + search.toLowerCase() + "%";
        ps.add(cb.or(cb.like(cb.lower(root.get("name")), like), cb.like(cb.lower(root.get("brand")), like)));
      }
      return cb.and(ps.toArray(Predicate[]::new));
    }, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))).map(this::toDto);
  }

  @Transactional
  public ProductDto createProduct(String json, MultipartFile image, UUID adminId) {
    try {
      CreateProductRequest req = mapper.readValue(json, CreateProductRequest.class);
      if (products.existsById(req.productId())) throw new DuplicateResourceException("Barcode already exists");
      ActiveProduct p = new ActiveProduct();
      p.setId(req.productId()); p.setName(req.name()); p.setBrand(req.brand()); p.setCategory(req.category());
      p.setDescription(req.description()); p.setOriginalPrice(req.originalPrice()); p.setDiscountPercent(req.discountPercent());
      p.setVariant(req.variant());
      p.setStockQty(req.stockQty() == null ? 1 : req.stockQty());
      p.setCreatedBy(adminId);
      if (image != null && !image.isEmpty()) p.setImageUrl(s3Util.uploadMultipart("products/" + req.productId() + "/image.jpg", image));
      return toDto(products.saveAndFlush(p));
    } catch (Exception ex) {
      if (ex instanceof RuntimeException re) throw re;
      throw new IllegalArgumentException("Invalid product payload", ex);
    }
  }

  @Transactional
  public ProductDto updateProduct(String id, UpdateProductRequest req, MultipartFile image, UUID adminId) {
    ActiveProduct p = products.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    if (req.name() != null) p.setName(req.name()); if (req.brand() != null) p.setBrand(req.brand());
    if (req.category() != null) p.setCategory(req.category()); if (req.description() != null) p.setDescription(req.description());
    if (req.originalPrice() != null) p.setOriginalPrice(req.originalPrice()); if (req.discountPercent() != null) p.setDiscountPercent(req.discountPercent());
    if (req.variant() != null) p.setVariant(req.variant());
    if (req.stockQty() != null) p.setStockQty(req.stockQty());
    if (image != null && !image.isEmpty()) p.setImageUrl(s3Util.uploadMultipart("products/" + id + "/image.jpg", image));
    return toDto(products.saveAndFlush(p));
  }

  @Transactional public void deleteProduct(String id, UUID adminId) { products.deleteById(id); }
  @Transactional public void batchDeleteProducts(List<String> ids) { products.deleteAllByIdIn(ids); }

  private ProductDto toDto(ActiveProduct p) {
    var finalPrice = p.getFinalPrice() == null
        ? BillCalculator.finalPrice(p.getOriginalPrice(), p.getDiscountPercent())
        : p.getFinalPrice();
    return new ProductDto(p.getId(), p.getName(), p.getBrand(), p.getCategory(), p.getDescription(),
        p.getOriginalPrice(), p.getDiscountPercent(), finalPrice, p.getVariant(), p.getStockQty(), p.getImageUrl());
  }
}
