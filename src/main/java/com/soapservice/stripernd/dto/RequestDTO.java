package com.soapservice.stripernd.dto;

import com.stripe.model.Product;

public class RequestDTO {
    String merchantReference;
    Long amount;

    public String getMerchantReference() {
        return merchantReference;
    }

    public void setMerchantReference(String merchantReference) {
        this.merchantReference = merchantReference;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }
//    Product[] items;
//    String customerName;
//    String customerEmail;

//    public Product[] getItems() {
//        return items;
//    }
//
//    public String getCustomerName() {
//        return customerName;
//    }
//
//    public String getCustomerEmail() {
//        return customerEmail;
//    }

}