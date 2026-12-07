/********************************************************************************************************
 * File:  DoctorResource.java Course Materials CST 8277
 *
 * REST resource for doctors:
 * <pre>
 * GET    /doctor              ADMIN, USER   all doctors
 * GET    /doctor/{id}         ADMIN, USER   one doctor
 * GET    /doctor/credential   ADMIN, USER   the list of credentials (for a dropdown)
 * POST   /doctor              ADMIN         add a doctor
 * PUT    /doctor/{id}         ADMIN         update a doctor
 * DELETE /doctor/{id}         ADMIN         delete a doctor
 * </pre>
 */
package com.algonquincollege.cst8277.rest.resource;

import static com.algonquincollege.cst8277.utility.MyConstants.ADMIN_ROLE;
import static com.algonquincollege.cst8277.utility.MyConstants.DOCTOR_CREDENTIAL_PATH;
import static com.algonquincollege.cst8277.utility.MyConstants.DOCTOR_RESOURCE_NAME;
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
import com.algonquincollege.cst8277.entity.Doctor;

@Path(DOCTOR_RESOURCE_NAME)
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class DoctorResource {

    private static final Logger LOG = LogManager.getLogger();

    @EJB
    protected ACMEHealthService service;

    @GET
    // Both roles can read the list of doctors
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    public Response getDoctors() {
        LOG.debug("retrieving all doctors ...");
        List<Doctor> doctors = service.getAllDoctors();
        return Response.ok(doctors).build();
    }

    @GET
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response getDoctorById(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id) {
        LOG.debug("try to retrieve specific doctor " + id);
        Doctor doctor = service.getDoctorById(id);
        return doctor == null ? error(Status.NOT_FOUND, "Doctor not found") : Response.ok(doctor).build();
    }

    @GET
    // List of credentials for the Doctor Management dropdown
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    @Path(DOCTOR_CREDENTIAL_PATH)
    public Response getCredentials() {
        List<String> credentials = service.getAllCredentials();
        return Response.ok(credentials).build();
    }

    @POST
    // Only an ADMIN_ROLE user can add a new doctor
    @RolesAllowed({ADMIN_ROLE})
    public Response addDoctor(Doctor newDoctor) {
        LOG.debug("adding a new doctor ...");
        Doctor newDoctorWithIdTimestamps = service.persistDoctor(newDoctor);
        return Response.ok(newDoctorWithIdTimestamps).build();
    }

    @PUT
    @RolesAllowed({ADMIN_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response updateDoctorById(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id, Doctor doctorWithUpdates) {
        LOG.debug("updating doctor " + id);
        Doctor updatedDoctor = service.updateDoctorById(id, doctorWithUpdates);
        return updatedDoctor == null ? error(Status.NOT_FOUND, "Doctor not found") : Response.ok(updatedDoctor).build();
    }

    @DELETE
    // Only an ADMIN_ROLE user can delete any entities
    @RolesAllowed({ADMIN_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response deleteDoctorById(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id) {
        LOG.debug("deleting doctor " + id);
        Doctor deletedDoctor = service.deleteDoctorById(id);
        return deletedDoctor == null ? error(Status.NOT_FOUND, "Doctor not found") : Response.ok(deletedDoctor).build();
    }

    private static Response error(Status status, String message) {
        return Response.status(status).entity(new HttpErrorResponse(status.getStatusCode(), message)).build();
    }

}