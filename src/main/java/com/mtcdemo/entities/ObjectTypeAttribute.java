package com.mtcdemo.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "objectType_attribute", uniqueConstraints = {@UniqueConstraint(columnNames = {"objectType", "attributeName"})})
public class ObjectTypeAttribute {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String objectType;

    private String attributeName;

    public ObjectTypeAttribute() {}

    public ObjectTypeAttribute(String objectType, String attributeName) {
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
