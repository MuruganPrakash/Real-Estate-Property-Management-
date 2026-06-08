package com.realestate.leasetenant.dto;


public class PropertyResponseDTO {

    private String message;

    private String time;

    private Object data;

    // IMPORTANT

    public String getMessage() {

        return message;

    }

    public void setMessage(String message) {

        this.message = message;

    }

    public String getTime() {

        return time;

    }

    public void setTime(String time) {

        this.time = time;

    }

    public Object getData() {

        return data;

    }

    public void setData(Object data) {

        this.data = data;

    }

}
