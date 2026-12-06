package com.lauriel.store.dto.store;

import java.util.List;

public record StoreAddressConfirmationResponse(
    String address,
    String province,
    boolean saved,
    List<StoreCustomerAddress> addresses
) {}
