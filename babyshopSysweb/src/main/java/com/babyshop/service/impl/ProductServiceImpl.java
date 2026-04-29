package com.babyshop.service.impl;

import com.babyshop.entity.Product;
import com.babyshop.entity.ProductSku;
import com.babyshop.repository.ProductRepository;
import com.babyshop.repository.ProductSkuRepository;
import com.babyshop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ProductServiceImpl implements ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private ProductSkuRepository productSkuRepository;
    
    @Override
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }
    
    @Override
    public Optional<Product> findByProductCode(String productCode) {
        return productRepository.findByProductCode(productCode);
    }
    
    @Override
    public Optional<Product> findByBarcode(String barcode) {
        return productRepository.findByBarcode(barcode);
    }
    
    @Override
    public List<Product> findAll() {
        return productRepository.findAll();
    }
    
    @Override
    public List<Product> findByCategoryId(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }
    
    @Override
    public List<Product> findByStatus(Integer status) {
        return productRepository.findByStatus(status);
    }
    
    @Override
    public List<Product> searchByKeyword(String keyword) {
        return productRepository.searchByKeyword(keyword);
    }
    
    @Override
    public Product save(Product product) {
        return productRepository.save(product);
    }
    
    @Override
    @Transactional
    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }
    
    @Override
    public boolean existsByProductCode(String productCode) {
        return productRepository.existsByProductCode(productCode);
    }
    
    @Override
    @Transactional
    public Product createProduct(Product product) {
        if (existsByProductCode(product.getProductCode())) {
            throw new RuntimeException("商品编码已存在");
        }
        product.setStatus(product.getStatus() != null ? product.getStatus() : 1);
        product.setHasSpec(product.getHasSpec() != null ? product.getHasSpec() : 0);
        return productRepository.save(product);
    }
    
    @Override
    @Transactional
    public Product updateProduct(Long id, Product product) {
        Optional<Product> existingProductOpt = productRepository.findById(id);
        if (!existingProductOpt.isPresent()) {
            throw new RuntimeException("商品不存在");
        }
        Product existingProduct = existingProductOpt.get();
        
        if (product.getName() != null) {
            existingProduct.setName(product.getName());
        }
        if (product.getBarcode() != null) {
            existingProduct.setBarcode(product.getBarcode());
        }
        if (product.getCategoryId() != null) {
            existingProduct.setCategoryId(product.getCategoryId());
        }
        if (product.getUnit() != null) {
            existingProduct.setUnit(product.getUnit());
        }
        if (product.getBrand() != null) {
            existingProduct.setBrand(product.getBrand());
        }
        if (product.getDescription() != null) {
            existingProduct.setDescription(product.getDescription());
        }
        if (product.getBasePrice() != null) {
            existingProduct.setBasePrice(product.getBasePrice());
        }
        if (product.getCostPrice() != null) {
            existingProduct.setCostPrice(product.getCostPrice());
        }
        if (product.getStatus() != null) {
            existingProduct.setStatus(product.getStatus());
        }
        if (product.getHasSpec() != null) {
            existingProduct.setHasSpec(product.getHasSpec());
        }
        
        return productRepository.save(existingProduct);
    }
    
    @Override
    public Object searchByBarcodeOrCode(String code) {
        Map<String, Object> result = new HashMap<>();
        
        Optional<ProductSku> skuOpt = productSkuRepository.findBySkuCodeOrBarcode(code);
        if (skuOpt.isPresent()) {
            ProductSku sku = skuOpt.get();
            Optional<Product> productOpt = productRepository.findById(sku.getProductId());
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                result.put("type", "sku");
                result.put("product", product);
                result.put("sku", sku);
                return result;
            }
        }
        
        Optional<Product> productByBarcode = productRepository.findByBarcode(code);
        if (productByBarcode.isPresent()) {
            Product product = productByBarcode.get();
            List<ProductSku> skus = productSkuRepository.findByProductId(product.getId());
            result.put("type", product.getHasSpec() == 1 ? "product_with_spec" : "product_no_spec");
            result.put("product", product);
            result.put("skus", skus);
            return result;
        }
        
        Optional<Product> productByCode = productRepository.findByProductCode(code);
        if (productByCode.isPresent()) {
            Product product = productByCode.get();
            List<ProductSku> skus = productSkuRepository.findByProductId(product.getId());
            result.put("type", product.getHasSpec() == 1 ? "product_with_spec" : "product_no_spec");
            result.put("product", product);
            result.put("skus", skus);
            return result;
        }
        
        return null;
    }
    
    @Override
    public List<ProductSku> getSkusByProductId(Long productId) {
        return productSkuRepository.findByProductId(productId);
    }
}
