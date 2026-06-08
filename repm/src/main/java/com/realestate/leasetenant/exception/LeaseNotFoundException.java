package com.realestate.leasetenant.exception;

public class LeaseNotFoundException extends RuntimeException {

    public LeaseNotFoundException(String message) {
        super(message);
    }
}