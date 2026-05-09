package com.mtcdemo.service;

import com.mtcdemo.dtos.ObjectTypeAttributeRequest;
import com.mtcdemo.dtos.ObjectTypeAttributeResponse;
import com.mtcdemo.entities.ObjectTypeAttribute;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class ObjectTypeAttributeServiceImpl implements ObjectTypeAttributeService {

    private static final Logger logger = Logger.getLogger(ObjectTypeAttributeServiceImpl.class.getName());

    @EJB
    private ObjectTypeAttributeHelper helper;

    @Override
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public List<ObjectTypeAttributeResponse> setObjectTypeAttribute(List<ObjectTypeAttributeRequest> requests) {
        logger.log(Level.INFO, "Processing {0} object type attribute request(s)", requests.size());

        // 1. Collect, validate, and deduplicate input pairs
        LinkedHashMap<String, String[]> uniquePairs = new LinkedHashMap<>();
        for (ObjectTypeAttributeRequest request : requests) {
            if (request.getObjectType() == null || request.getObjectType().isBlank()) {
                logger.warning("Skipping request with null/blank objectType");
                continue;
            }
            if (request.getAttributeName() == null || request.getAttributeName().isEmpty()) {
                logger.warning("Skipping request with null/empty attributeName list");
                continue;
            }
            for (String attrName : request.getAttributeName()) {
                if (attrName == null || attrName.isBlank()) continue;
                String key = request.getObjectType() + "|" + attrName;
                uniquePairs.putIfAbsent(key, new String[]{request.getObjectType(), attrName});
            }
        }

        if (uniquePairs.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. Group by objectType for batch operations
        Map<String, List<String>> pairsByObjectType = new LinkedHashMap<>();
        for (String[] pair : uniquePairs.values()) {
            pairsByObjectType.computeIfAbsent(pair[0], k -> new ArrayList<>()).add(pair[1]);
        }

        // 3. Delegate to Singleton helper (serialized, 1 DB connection at a time)
        Map<String, ObjectTypeAttribute> allEntities = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : pairsByObjectType.entrySet()) {
            List<ObjectTypeAttribute> entities = helper.findOrCreateAll(entry.getKey(), entry.getValue());
            for (ObjectTypeAttribute e : entities) {
                allEntities.put(e.getObjectType() + "|" + e.getAttributeName(), e);
            }
        }

        // 4. Build response preserving original input order
        List<ObjectTypeAttributeResponse> responses = new ArrayList<>();
        for (String key : uniquePairs.keySet()) {
            ObjectTypeAttribute entity = allEntities.get(key);
            if (entity != null) {
                responses.add(toDTO(entity));
            }
        }

        logger.log(Level.INFO, "Returning {0} unique object type attribute(s)", responses.size());
        return responses;
    }

    private ObjectTypeAttributeResponse toDTO(ObjectTypeAttribute entity) {
        return new ObjectTypeAttributeResponse(
                entity.getId(),
                entity.getObjectType(),
                entity.getAttributeName());
    }
}