package com.babyshop.controller;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.Product;
import com.babyshop.entity.ProductCategory;
import com.babyshop.service.ProductCategoryService;
import com.babyshop.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductCategoryService productCategoryService;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("pageTitle", "商品管理");
        model.addAttribute("activeMenu", "product");
        model.addAttribute("categories", productCategoryService.getAllCategories());
        return "product/list";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("pageTitle", "添加商品");
        model.addAttribute("activeMenu", "product");
        model.addAttribute("categories", productCategoryService.getAllCategories());
        return "product/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Product product = productService.getDetail(id);
        model.addAttribute("product", product);
        model.addAttribute("pageTitle", "编辑商品");
        model.addAttribute("activeMenu", "product");
        model.addAttribute("categories", productCategoryService.getAllCategories());
        return "product/form";
    }

    @GetMapping("/category/list")
    public String categoryList(Model model) {
        model.addAttribute("pageTitle", "商品分类管理");
        model.addAttribute("activeMenu", "product-category");
        return "product/category";
    }

    @GetMapping("/page")
    @ResponseBody
    public PageResult<Product> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Long categoryId,
            String keyword,
            Integer status) {
        return productService.getPage(pageNum, pageSize, categoryId, keyword, status);
    }

    @GetMapping("/detail/{id}")
    @ResponseBody
    public Result<Product> detail(@PathVariable Long id) {
        Product product = productService.getDetail(id);
        return Result.success(product);
    }

    @GetMapping("/category/{categoryId}")
    @ResponseBody
    public List<Product> getByCategoryId(@PathVariable Long categoryId) {
        return productService.getByCategoryId(categoryId);
    }

    @GetMapping("/hot")
    @ResponseBody
    public List<Product> getHotProducts() {
        return productService.getHotProducts();
    }

    @GetMapping("/new")
    @ResponseBody
    public List<Product> getNewProducts() {
        return productService.getNewProducts();
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<Product> add(@RequestBody Product product) {
        return productService.addProduct(product);
    }

    @PostMapping("/update")
    @ResponseBody
    public Result<Product> update(@RequestBody Product product) {
        return productService.updateProduct(product);
    }

    @PostMapping("/delete")
    @ResponseBody
    public Result<?> delete(@RequestBody List<Long> ids) {
        return productService.deleteProduct(ids);
    }

    @PostMapping("/stock/update")
    @ResponseBody
    public Result<?> updateStock(Long id, Integer stock) {
        return productService.updateStock(id, stock);
    }

    @GetMapping("/category/tree")
    @ResponseBody
    public List<ProductCategory> categoryTree() {
        return productCategoryService.getTree();
    }

    @GetMapping("/category/all")
    @ResponseBody
    public List<ProductCategory> categoryAll() {
        return productCategoryService.getAllCategories();
    }

    @PostMapping("/category/add")
    @ResponseBody
    public Result<ProductCategory> addCategory(@RequestBody ProductCategory category) {
        return productCategoryService.addCategory(category);
    }

    @PostMapping("/category/update")
    @ResponseBody
    public Result<ProductCategory> updateCategory(@RequestBody ProductCategory category) {
        return productCategoryService.updateCategory(category);
    }

    @PostMapping("/category/delete/{id}")
    @ResponseBody
    public Result<?> deleteCategory(@PathVariable Long id) {
        return productCategoryService.deleteCategory(id);
    }
}
