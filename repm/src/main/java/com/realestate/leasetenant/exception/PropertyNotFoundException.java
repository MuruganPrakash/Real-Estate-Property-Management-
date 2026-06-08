package com.realestate.leasetenant.exception;


public class PropertyNotFoundException extends RuntimeException {

    // ✅ Constructor
    public PropertyNotFoundException(String message) {
        super(message);
    }
}