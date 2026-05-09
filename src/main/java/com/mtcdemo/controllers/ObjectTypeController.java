package com.mtcdemo.controllers;

import com.mtcdemo.dtos.ObjectTypeAttributeRequest;
import com.mtcdemo.dtos.ObjectTypeAttributeResponse;
import com.mtcdemo.service.ObjectTypeAttributeService;
import jakarta.ejb.EJB;
import jakarta.ejb.EJBException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
@Path("/object-type-attribute")
public class ObjectTypeController {

    private static final Logger logger = Logger.getLogger(ObjectTypeController.class.getName());

    @EJB
    ObjectTypeAttributeService objectTypeAttributeService;

    @POST
    @Path("/set")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response setObjectTypeAttribute(List<ObjectTypeAttributeRequest> objectTypeAttributeRequests) {

        // Input validation at the controller boundary
        if (objectTypeAttributeRequests == null || objectTypeAttributeRequests.isEmpty()) {
            logger.warning("Received null or empty request body");
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Request body must be a non-empty JSON array"))
                    .build();
        }

        try {
            List<ObjectTypeAttributeResponse> responses =
                    objectTypeAttributeService.setObjectTypeAttribute(objectTypeAttributeRequests);
            return Response.status(Response.Status.OK).entity(responses).build();

        } catch (EJBException e) {
            logger.log(Level.SEVERE, "EJB error while processing object type attributes", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "An internal error occurred. Please try again."))
                    .build();

        } catch (IllegalStateException e) {
            logger.log(Level.SEVERE, "Unexpected state error", e);
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("error", e.getMessage()))
                    .build();

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Unexpected error while processing request", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "An unexpected error occurred"))
                    .build();
        }
    }
}
