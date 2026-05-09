package com.mtcdemo.service;

import com.mtcdemo.entities.ObjectTypeAttribute;
import jakarta.ejb.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

@Singleton
@ConcurrencyManagement(ConcurrencyManagementType.CONTAINER)
@AccessTimeout(value = 10, unit = TimeUnit.MINUTES)
public class ObjectTypeAttributeHelper {

    private static final Logger logger = Logger.getLogger(ObjectTypeAttributeHelper.class.getName());

    @PersistenceContext(name = "MyPU")
    private EntityManager em;

    @Lock(LockType.WRITE)
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public List<ObjectTypeAttribute> findOrCreateAll(String objectType, List<String> attributeNames) {
        List<ObjectTypeAttribute> existing = em.createQuery(
                        "SELECT o FROM ObjectTypeAttribute o " +
                                "WHERE o.objectType = :objectType AND o.attributeName IN :attributeNames",
                        ObjectTypeAttribute.class)
                .setParameter("objectType", objectType)
                .setParameter("attributeNames", attributeNames)
                .getResultList();

        Set<String> existingNames = new HashSet<>();
        Map<String, ObjectTypeAttribute> resultMap = new HashMap<>();
        for (ObjectTypeAttribute e : existing) {
            existingNames.add(e.getAttributeName());
            resultMap.put(e.getAttributeName(), e);
        }

        int insertCount = 0;
        for (String attrName : attributeNames) {
            if (!existingNames.contains(attrName)) {
                ObjectTypeAttribute entity = new ObjectTypeAttribute(objectType, attrName);
                em.persist(entity);
                resultMap.put(attrName, entity);
                insertCount++;
            }
        }

        if (insertCount > 0) {
            em.flush();
            logger.log(Level.INFO, "Inserted {0} new records for objectType={1}", new Object[]{insertCount, objectType});
        } else {
            logger.log(Level.INFO, "All {0} records already exist for objectType={1}", new Object[]{attributeNames.size(), objectType});
        }

        List<ObjectTypeAttribute> result = new ArrayList<>();
        for (String attrName : attributeNames) {
            ObjectTypeAttribute entity = resultMap.get(attrName);
            if (entity != null) {
                result.add(entity);
            }
        }
        return result;
    }
}
