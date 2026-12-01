package com.sparkflow.quickmart.customer.data.model;

public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private Object errors;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public Object getErrors() {
        return errors;
    }
}