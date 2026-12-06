/********************************************************************************************************
 * File:  ProcedureResource.java Course Materials CST 8277
 *
 * REST resource for procedures:
 * <pre>
 * GET    /procedure        ADMIN, USER   all procedures
 * GET    /procedure/{id}   ADMIN, USER   one procedure
 * POST   /procedure        ADMIN         add a procedure
 * PUT    /procedure/{id}   ADMIN         update a procedure
 * DELETE /procedure/{id}   ADMIN         delete a procedure
 * </pre>
 */
package com.algonquincollege.cst8277.rest.resource;

import static com.algonquincollege.cst8277.utility.MyConstants.ADMIN_ROLE;
import static com.algonquincollege.cst8277.utility.MyConstants.PROCEDURE_RESOURCE_NAME;
import static com.algonquincollege.cst8277.utility.MyConstants.RESOURCE_PATH_ID_ELEMENT;
import static com.algonquincollege.cst8277.utility.MyConstants.RESOURCE_PATH_ID_PATH;
import static com.algonquincollege.cst8277.utility.MyConstants.USER_ROLE;

import java.util.List;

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

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.algonquincollege.cst8277.ejb.ACMEHealthService;
import com.algonquincollege.cst8277.entity.Procedure;

@Path(PROCEDURE_RESOURCE_NAME)
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ProcedureResource {

    private static final Logger LOG = LogManager.getLogger();

    @EJB
    protected ACMEHealthService service;

    @GET
    // Both roles can read the list of procedures
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    public Response getProcedures() {
        LOG.debug("retrieving all procedures ...");
        List<Procedure> procedures = service.getAllProcedures();
        return Response.ok(procedures).build();
    }

    @GET
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response getProcedureById(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id) {
        LOG.debug("try to retrieve specific procedure " + id);
        Procedure procedure = service.getProcedureById(id);
        return procedure == null ? error(Status.NOT_FOUND, "Procedure not found") : Response.ok(procedure).build();
    }

    @POST
    // Only an ADMIN_ROLE user can add a new procedure
    @RolesAllowed({ADMIN_ROLE})
    public Response addProcedure(Procedure newProcedure) {
        LOG.debug("adding a new procedure ...");
        Procedure newProcedureWithIdTimestamps = service.persistProcedure(newProcedure);
        return Response.ok(newProcedureWithIdTimestamps).build();
    }

    @PUT
    @RolesAllowed({ADMIN_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response updateProcedureById(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id, Procedure procedureWithUpdates) {
        LOG.debug("updating procedure " + id);
        Procedure updatedProcedure = service.updateProcedureById(id, procedureWithUpdates);
        return updatedProcedure == null ? error(Status.NOT_FOUND, "Procedure not found") : Response.ok(updatedProcedure).build();
    }

    @DELETE
    // Only an ADMIN_ROLE user can delete any entities
    @RolesAllowed({ADMIN_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response deleteProcedureById(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id) {
        LOG.debug("deleting procedure " + id);
        Procedure deletedProcedure = service.deleteProcedureById(id);
        return deletedProcedure == null ? error(Status.NOT_FOUND, "Procedure not found") : Response.ok(deletedProcedure).build();
    }

    private static Response error(Status status, String message) {
        return Response.status(status).entity(new HttpErrorResponse(status.getStatusCode(), message)).build();
    }

}