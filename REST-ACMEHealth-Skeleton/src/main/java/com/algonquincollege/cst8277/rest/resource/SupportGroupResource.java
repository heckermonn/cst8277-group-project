package com.algonquincollege.cst8277.rest.resource;

import static com.algonquincollege.cst8277.utility.MyConstants.ADMIN_ROLE;
import static com.algonquincollege.cst8277.utility.MyConstants.RESOURCE_PATH_ID_ELEMENT;
import static com.algonquincollege.cst8277.utility.MyConstants.RESOURCE_PATH_ID_PATH;
import static com.algonquincollege.cst8277.utility.MyConstants.SUPPORT_GROUP_MEMBER_PATH;
import static com.algonquincollege.cst8277.utility.MyConstants.SUPPORT_GROUP_PATIENT_ID_ELEMENT;
import static com.algonquincollege.cst8277.utility.MyConstants.SUPPORT_GROUP_RESOURCE_NAME;
import static com.algonquincollege.cst8277.utility.MyConstants.USER_ROLE;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.algonquincollege.cst8277.ejb.ACMEHealthService;
import com.algonquincollege.cst8277.entity.Patient;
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

// Any logged in user can list/read support groups.
// Only ADMIN_ROLE can create, update, delete or add a member.
// The service doesn't throw for not-found/duplicates, so 404/409 are decided here.
@Path(SUPPORT_GROUP_RESOURCE_NAME)
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SupportGroupResource {
    private static final Logger LOG = LogManager.getLogger();

    @EJB
    protected ACMEHealthService service;

    @GET
    @RolesAllowed({ ADMIN_ROLE, USER_ROLE })
    public Response getSupportGroups() {
        LOG.debug("retrieving all support groups");
        List<SupportGroup> groups = service.getAllSupportGroups();
        return Response.ok(groups).build();
    }

    @GET
    @RolesAllowed({ ADMIN_ROLE, USER_ROLE })
    @Path(RESOURCE_PATH_ID_PATH)
    public Response getSupportGroupById(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id) {
        SupportGroup sg = service.getSupportGroupById(id);
        return Response.status(sg == null ? Status.NOT_FOUND : Status.OK).entity(sg).build();
    }

    @POST
    @RolesAllowed({ ADMIN_ROLE })
    public Response addSupportGroup(SupportGroup newGroup) {
        if (!isValid(newGroup)) {
            return Response.status(Status.BAD_REQUEST).build();
        }
        // support_group.name is UNIQUE in the db, check first so it's a 409 and not a 500
        if (nameTaken(newGroup.getName(), -1)) {
            return Response.status(Status.CONFLICT).build();
        }
        SupportGroup created = service.persistSupportGroup(newGroup);
        return Response.status(Status.CREATED).entity(created).build();
    }

    @PUT
    @RolesAllowed({ ADMIN_ROLE })
    @Path(RESOURCE_PATH_ID_PATH)
    public Response updateSupportGroup(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id, SupportGroup updated) {
        if (service.getSupportGroupById(id) == null) {
            return Response.status(Status.NOT_FOUND).build();
        }
        if (!isValid(updated)) {
            return Response.status(Status.BAD_REQUEST).build();
        }
        if (nameTaken(updated.getName(), id)) {
            return Response.status(Status.CONFLICT).build();
        }
        SupportGroup sg = service.updateSupportGroupById(id, updated);
        return Response.ok(sg).build();
    }

    // Join Support Group: POST /supportgroup/{id}/patient/{patientId}
    @POST
    @RolesAllowed({ ADMIN_ROLE })
    @Path(SUPPORT_GROUP_MEMBER_PATH)
    public Response joinSupportGroup(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id,
                                     @PathParam(SUPPORT_GROUP_PATIENT_ID_ELEMENT) int patientId) {
        SupportGroup sg = service.getSupportGroupById(id);
        Patient p = service.getPatientById(patientId);
        if (sg == null || p == null) {
            return Response.status(Status.NOT_FOUND).build();
        }
        // compare ids, not contains(p): p and the fetched patients are different objects and
        // PojoBase.hashCode() is identity based, so contains() would always be false here
        if (sg.getPatients().stream().anyMatch(member -> member.getId() == patientId)) {
            return Response.status(Status.CONFLICT).build();
        }
        SupportGroup joined = service.addPatientToSupportGroup(id, patientId);
        return Response.ok(joined).build();
    }

    @DELETE
    @RolesAllowed({ ADMIN_ROLE })
    @Path(RESOURCE_PATH_ID_PATH)
    public Response deleteSupportGroup(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id) {
        SupportGroup sg = service.deleteSupportGroupById(id);
        return Response.status(sg == null ? Status.NOT_FOUND : Status.OK).entity(sg).build();
    }

    // name and description are NOT NULL (max 100) in the db, check first so it's a 400 and not a 500
    private static boolean isValid(SupportGroup group) {
        return group != null
            && group.getName() != null && !group.getName().isBlank() && group.getName().length() <= 100
            && group.getDescription() != null && !group.getDescription().isBlank()
            && group.getDescription().length() <= 100;
    }

    private boolean nameTaken(String name, int exceptId) {
        return service.getAllSupportGroups().stream()
            .anyMatch(g -> g.getName().equalsIgnoreCase(name) && g.getId() != exceptId);
    }
}
