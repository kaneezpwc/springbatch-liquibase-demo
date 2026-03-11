package com.gehc.spring_batch.batch;

import com.gehc.spring_batch.dto.Customer;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class CustomerProcessor implements ItemProcessor<Customer, Customer> {

    @Override
    public Customer process(Customer customer) {
        System.out.println("Processing : " + customer);
        if (customer.getAge() > 25) {
            customer.setName(customer.getName().toUpperCase());
            return customer;
        }
        return null;
    }
}