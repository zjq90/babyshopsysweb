package com.babyshop.controller;

import com.babyshop.common.Result;
import com.babyshop.entity.Product;
import com.babyshop.entity.ProductCategory;
import com.babyshop.entity.ProductSku;
import com.babyshop.service.ProductService;
import com.babyshop.repository.ProductCategoryRepository;
import com.babyshop.repository.ProductSkuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/product")
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private ProductCategoryRepository categoryRepository;
    
    @Autowired
    private ProductSkuRepository skuRepository;
    
    @GetMapping("")
    public String list(Model model) {
        List<Product> products = productService.findAll();
        model.addAttribute("products", products);
        return "product/index";
    }
    
    @GetMapping("/add")
    public String add(Model model) {
        return "product/index";
    }
    
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        return "product/index";
    }
    
    @PostMapping("/api/save")
    @ResponseBody
    public Result<Product> save(@RequestBody Product product) {
        try {
            if (product.getId() == null) {
                Product saved = productService.createProduct(product);
                return Result.success("添加成功", saved);
            } else {
                Product saved = productService.updateProduct(product.getId(), product);
                return Result.success("修改成功", saved);
            }
        } catch (Exception e) {
            return Result.error("保存失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/api/delete/{id}")
    @ResponseBody
    public Result<Void> delete(@PathVariable Long id) {
        try {
            productService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/api/{id}")
    @ResponseBody
    public Result<Product> getById(@PathVariable Long id) {
        Optional<Product> productOpt = productService.findById(id);
        return productOpt.map(Result::success).orElseGet(() -> Result.error("商品不存在"));
    }
    
    @GetMapping("/api/search")
    @ResponseBody
    public Result<List<Product>> search(@RequestParam String keyword) {
        List<Product> products = productService.searchByKeyword(keyword);
        return Result.success(products);
    }
    
    @GetMapping("/api/skus/{productId}")
    @ResponseBody
    public Result<List<ProductSku>> getSkusByProductId(@PathVariable Long productId) {
        List<ProductSku> skus = skuRepository.findByProductId(productId);
        return Result.success(skus);
    }
}
