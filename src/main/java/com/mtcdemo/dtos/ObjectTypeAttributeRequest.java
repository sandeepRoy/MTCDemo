package com.mtcdemo.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class ObjectTypeAttributeRequest {

    @NotBlank(message = "objectType must not be blank")
    private String objectType;

    @NotEmpty(message = "attributeName list must not be empty")
    private List<@NotBlank(message = "each attribute name must not be blank") String> attributeName;

    public ObjectTypeAttributeRequest() {}

    public ObjectTypeAttributeRequest(String objectType, List<String> attributeName) {
        this.objectType = objectType;
        this.attributeName = attributeName;
    }

    public String getObjectType() {
        return objectType;
    }

    public void setObjectType(String objectType) {
        this.objectType = objectType;
    }

    public List<String> getAttributeName() {
        return attributeName;
    }

    public void setAttributeName(List<String> attributeName) {
        this.attributeName = attributeName;
    }
}
