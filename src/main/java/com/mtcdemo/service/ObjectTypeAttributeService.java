package com.mtcdemo.service;

import com.mtcdemo.dtos.ObjectTypeAttributeRequest;
import com.mtcdemo.dtos.ObjectTypeAttributeResponse;
import jakarta.ejb.Local;

import java.util.List;

@Local
public interface ObjectTypeAttributeService {
    List<ObjectTypeAttributeResponse> setObjectTypeAttribute(List<ObjectTypeAttributeRequest> objectTypeAttributeRequests);
}
