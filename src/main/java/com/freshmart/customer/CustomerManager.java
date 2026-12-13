package com.freshmart.customer;

import com.freshmart.model.Customer;
import com.freshmart.util.IdGenerator;
import com.freshmart.util.Validators;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Customer registration, authentication (by NIC) and account maintenance. */
public class CustomerManager {

    private final Map<String, Customer> customersByNic = new LinkedHashMap<>();

    public Customer register(String nic, String fullName, String contactNumber,
                              String deliveryAddress, String email) {
        if (Validators.isBlank(nic)) {
            throw new IllegalArgumentException("NIC is required.");
        }
        if (Validators.isBlank(fullName)) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (Validators.isBlank(contactNumber)) {
            throw new IllegalArgumentException("Contact number is required.");
        }
        if (Validators.isBlank(deliveryAddress)) {
            throw new IllegalArgumentException("Delivery address is required.");
        }
        if (!Validators.isValidEmail(email)) {
            throw new IllegalArgumentException("A valid email address is required.");
        }
        if (customersByNic.containsKey(nic.trim())) {
            throw new IllegalArgumentException("A customer with this NIC is already registered.");
        }
        Customer customer = new Customer(IdGenerator.nextCustomerId(), nic.trim(), fullName.trim(),
                contactNumber.trim(), deliveryAddress.trim(), email.trim());
        customersByNic.put(customer.getNic(), customer);
        return customer;
    }

    public void updateAccount(Customer customer, String fullName, String contactNumber,
                               String deliveryAddress, String email) {
        if (Validators.isBlank(fullName)) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (Validators.isBlank(contactNumber)) {
            throw new IllegalArgumentException("Contact number is required.");
        }
        if (Validators.isBlank(deliveryAddress)) {
            throw new IllegalArgumentException("Delivery address is required.");
        }
        if (!Validators.isValidEmail(email)) {
            throw new IllegalArgumentException("A valid email address is required.");
        }
        customer.setFullName(fullName.trim());
        customer.setContactNumber(contactNumber.trim());
        customer.setDeliveryAddress(deliveryAddress.trim());
        customer.setEmail(email.trim());
    }

    public Optional<Customer> login(String nic) {
        if (nic == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(customersByNic.get(nic.trim()));
    }

    public Collection<Customer> getAll() {
        return customersByNic.values();
    }
}
