/********************************************************************************************************
 * File:  SupportGroupResource.java Course Materials CST 8277
 *
 * @author Lu He
 */
package com.algonquincollege.cst8277.rest.resource;

import static com.algonquincollege.cst8277.utility.MyConstants.ADMIN_ROLE;
import static com.algonquincollege.cst8277.utility.MyConstants.PATIENT_ID_ELEMENT;
import static com.algonquincollege.cst8277.utility.MyConstants.RESOURCE_PATH_ID_ELEMENT;
import static com.algonquincollege.cst8277.utility.MyConstants.RESOURCE_PATH_ID_PATH;
import static com.algonquincollege.cst8277.utility.MyConstants.SUPPORT_GROUP_ID_ELEMENT;
import static com.algonquincollege.cst8277.utility.MyConstants.SUPPORT_GROUP_MEMBERSHIP_PATH;
import static com.algonquincollege.cst8277.utility.MyConstants.SUPPORT_GROUP_RESOURCE_NAME;
import static com.algonquincollege.cst8277.utility.MyConstants.USER_ROLE;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.algonquincollege.cst8277.ejb.ACMEHealthService;
import com.algonquincollege.cst8277.entity.SupportGroup;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

/**
 * Support groups.  Any logged-in user (ADMIN_ROLE or USER_ROLE) can read support groups;
 * only ADMIN_ROLE can create, update, delete, or add a member (Join Support Group).
 *
 * <pre>
 * GET    /supportgroup                                   ADMIN, USER  list all support groups
 * GET    /supportgroup/{id}                              ADMIN, USER  one support group
 * POST   /supportgroup                                   ADMIN        create (chronicCare picks ChronicCare/NonChronicCare)
 * PUT    /supportgroup/{id}                              ADMIN        update name, description, chronicCare
 * PUT    /supportgroup/{groupId}/patient/{patientId}     ADMIN        Join Support Group (add patient as member)
 * DELETE /supportgroup/{id}                              ADMIN        delete (membership rows removed first)
 * </pre>
 *
 * The JSON shows the member count ("memberCount"), not the list of patients.
 */
@Path(SUPPORT_GROUP_RESOURCE_NAME)
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SupportGroupResource {

    private static final Logger LOG = LogManager.getLogger();

    @EJB
    protected ACMEHealthService service;

    @GET
    // Any user can retrieve the list of support groups
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    public Response getSupportGroups() {
        LOG.debug("retrieving all support groups ...");
        List<SupportGroup> groups = service.getAllSupportGroups();
        return Response.ok(groups).build();
    }

    @GET
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response getSupportGroupById(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id) {
        LOG.debug("retrieving support group {}", id);
        SupportGroup group = service.getSupportGroupById(id);
        return group == null ? error(Status.NOT_FOUND, "Support group " + id + " not found") : Response.ok(group).build();
    }

    @POST
    @RolesAllowed({ADMIN_ROLE})
    public Response addSupportGroup(SupportGroup newGroup) {
        LOG.debug("adding support group {}", newGroup);
        String invalid = validate(newGroup);
        if (invalid != null) {
            return error(Status.BAD_REQUEST, invalid);
        }
        // Checked here, not inside the EJB: an exception thrown from the EJB is wrapped and rolls back as a 500
        if (service.getSupportGroupByName(newGroup.getName()) != null) {
            return error(Status.CONFLICT, "A support group named '" + newGroup.getName() + "' already exists");
        }
        SupportGroup created = service.persistSupportGroup(newGroup);
        return Response.status(Status.CREATED).entity(created).build();
    }

    @PUT
    @RolesAllowed({ADMIN_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response updateSupportGroup(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id, SupportGroup groupWithUpdates) {
        LOG.debug("updating support group {}", id);
        String invalid = validate(groupWithUpdates);
        if (invalid != null) {
            return error(Status.BAD_REQUEST, invalid);
        }
        SupportGroup sameName = service.getSupportGroupByName(groupWithUpdates.getName());
        if (sameName != null && sameName.getId() != id) {
            return error(Status.CONFLICT, "A support group named '" + groupWithUpdates.getName() + "' already exists");
        }
        SupportGroup updated = service.updateSupportGroupById(id, groupWithUpdates);
        return updated == null ? error(Status.NOT_FOUND, "Support group " + id + " not found") : Response.ok(updated).build();
    }

    @PUT
    // Join Support Group (create a new support group membership)
    @RolesAllowed({ADMIN_ROLE})
    @Path(SUPPORT_GROUP_MEMBERSHIP_PATH)
    public Response joinSupportGroup(@PathParam(SUPPORT_GROUP_ID_ELEMENT) int groupId,
        @PathParam(PATIENT_ID_ELEMENT) int patientId) {
        LOG.debug("adding patient {} to support group {}", patientId, groupId);
        SupportGroup group = service.getSupportGroupById(groupId);
        if (group == null || service.getPatientById(patientId) == null) {
            return error(Status.NOT_FOUND, "Support group " + groupId + " or patient " + patientId + " not found");
        }
        // compare ids: PojoBase.hashCode is identity based, so Set.contains is not reliable across transactions
        if (group.getPatients().stream().anyMatch(p -> p.getId() == patientId)) {
            return error(Status.CONFLICT, "Patient " + patientId + " is already a member of support group " + groupId);
        }
        SupportGroup joined = service.addPatientToSupportGroup(groupId, patientId);
        return Response.ok(joined).build();
    }

    @DELETE
    // Only an ADMIN_ROLE user can delete any entities
    @RolesAllowed({ADMIN_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response deleteSupportGroup(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id) {
        LOG.debug("deleting support group {}", id);
        SupportGroup deleted = service.deleteSupportGroupById(id);
        return deleted == null ? error(Status.NOT_FOUND, "Support group " + id + " not found") : Response.ok(deleted).build();
    }

    /**
     * Check the request body before it reaches the database, so bad input is a 400 and not a 500.
     *
     * @return a message describing what is wrong, or null if the support group is valid
     */
    protected String validate(SupportGroup group) {
        if (group == null) {
            return "Request body is required";
        }
        if (group.getName() == null || group.getName().isBlank() || group.getName().length() > 100) {
            return "name is required (max 100 characters)";
        }
        if (group.getDescription() == null || group.getDescription().isBlank() || group.getDescription().length() > 100) {
            return "description is required (max 100 characters)";
        }
        return null;
    }

    private static Response error(Status status, String message) {
        return Response.status(status).entity(new HttpErrorResponse(status.getStatusCode(), message)).build();
    }
}
