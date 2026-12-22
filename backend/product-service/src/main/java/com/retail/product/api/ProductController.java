package com.retail.product.api;

import com.retail.common.domain.dto.ProductDto;
import com.retail.product.api.ProductDtos.UpdateProductRequest;
import com.retail.product.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/products")
public class ProductController {
  private final ProductService service;
  public ProductController(ProductService service) { this.service = service; }

  @GetMapping("/{id}") ProductDto get(@PathVariable String id) { return service.getById(id); }
  @GetMapping Page<ProductDto> list(@RequestParam(required = false) String category, @RequestParam(required = false) String search,
      @RequestParam(defaultValue = "false") boolean lowStock, @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) { return service.listProducts(category, search, lowStock, page, size); }
  @PostMapping ProductDto create(@Valid @RequestPart("data") String data, @RequestPart(required = false) MultipartFile image,
      @RequestHeader("X-User-Id") UUID adminId) { return service.createProduct(data, image, adminId); }
  @PutMapping("/{id}") ProductDto update(@PathVariable String id, @RequestBody UpdateProductRequest request,
      @RequestPart(required = false) MultipartFile image, @RequestHeader("X-User-Id") UUID adminId) { return service.updateProduct(id, request, image, adminId); }
  @DeleteMapping("/{id}") void delete(@PathVariable String id, @RequestHeader("X-User-Id") UUID adminId) { service.deleteProduct(id, adminId); }
  @DeleteMapping("/batch") void batch(@RequestBody List<String> ids) { service.batchDeleteProducts(ids); }
}
