package com.lauriel.store.dto.store;

public record StoreCustomerAddress(
    Long addressId,
    String address,
    String province,
    boolean defaultAddress
) {}
