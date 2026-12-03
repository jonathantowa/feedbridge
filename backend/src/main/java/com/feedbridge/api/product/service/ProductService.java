package com.feedbridge.api.product.service;

import com.feedbridge.api.product.dto.ProductDTO;
import com.feedbridge.api.product.repository.ProductRepository;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 상품 목록 조회를 처리하는 Service이다. */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> findAll() {
        return productRepository.findAllByOrderByBusinessIdAscProductCodeAsc()
                .stream()
                .map(ProductDTO::from)
                .toList();
    }
}
