package com.mtcdemo.dtos;

public class ObjectTypeAttributeResponse {
    private Long id;
    private String objectType;
    private String attributeName;

    public ObjectTypeAttributeResponse() {}

    public ObjectTypeAttributeResponse(Long id, String objectType, String attributeName) {
        this.id = id;
        this.objectType = objectType;
        this.attributeName = attributeName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getObjectType() {
        return objectType;
    }

    public void setObjectType(String objectType) {
        this.objectType = objectType;
    }

    public String getAttributeName() {
        return attributeName;
    }

    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }
}
