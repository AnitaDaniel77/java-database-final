package com.project.code.Service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.code.Model.Customer;
import com.project.code.Model.Inventory;
import com.project.code.Model.OrderDetails;
import com.project.code.Model.OrderItem;
import com.project.code.Model.PlaceOrderRequestDTO;
import com.project.code.Model.Product;
import com.project.code.Model.PurchaseProductDTO;
import com.project.code.Model.Store;
import com.project.code.Repo.CustomerRepository;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.OrderDetailsRepository;
import com.project.code.Repo.OrderItemRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Repo.StoreRepository;

@Service
public class OrderService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private OrderDetailsRepository orderDetailsRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Transactional // the whole order saves, or nothing does
    public void saveOrder(PlaceOrderRequestDTO placeOrderRequest) {
        // 1. reuse the customer if the email is known, otherwise create one
        Customer customer = customerRepository.findByEmail(placeOrderRequest.getCustomerEmail());
        if (customer == null) {
            customer = new Customer(placeOrderRequest.getCustomerName(),
                    placeOrderRequest.getCustomerEmail(), placeOrderRequest.getCustomerPhone());
            customer = customerRepository.save(customer);
        }

        // 2. the store must exist
        Store store = storeRepository.findById(placeOrderRequest.getStoreId())
                .orElseThrow(() -> new RuntimeException("Store not found"));

        // 3. save the order header with the current time
        OrderDetails orderDetails = new OrderDetails(customer, store,
                placeOrderRequest.getTotalPrice(), LocalDateTime.now());
        orderDetails = orderDetailsRepository.save(orderDetails);

        // 4. each product: take it off the shelf, then save the order line
        for (PurchaseProductDTO item : placeOrderRequest.getPurchaseProduct()) {
            Inventory inventory = inventoryRepository.findByProductIdandStoreId(item.getId(), store.getId());
            if (inventory == null) {
                throw new RuntimeException("Product " + item.getId() + " is not stocked in this store");
            }
            if (inventory.getStockLevel() < item.getQuantity()) {
                throw new RuntimeException("Not enough stock for product " + item.getId());
            }
            inventory.setStockLevel(inventory.getStockLevel() - item.getQuantity());
            inventoryRepository.save(inventory);

            Product product = productRepository.findByid(item.getId());
            OrderItem orderItem = new OrderItem(orderDetails, product, item.getQuantity(), item.getPrice());
            orderItemRepository.save(orderItem);
        }
    }
}