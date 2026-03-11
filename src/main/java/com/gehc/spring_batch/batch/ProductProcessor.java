package com.gehc.spring_batch.batch;


import com.gehc.spring_batch.dto.Product;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class ProductProcessor implements ItemProcessor<Product, Product> {


    @Override
    public Product process(Product product) throws Exception {
        System.out.println("Processing : " + product);
        if (product.getName().contains("Black")) {
            product.setName(product.getName().toUpperCase());
            return product;
        }
        return product;

    }
}
