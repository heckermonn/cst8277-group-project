/********************************************************************************************************
 * File:  PatientResource.java Course Materials CST 8277
 *
 * @author Teddy Yap
 * @author Shariar (Shawn) Emami
 * @author (original) Mike Norman
 * 
 */
package com.algonquincollege.cst8277.rest.resource;

import static com.algonquincollege.cst8277.utility.MyConstants.ADMIN_ROLE;
import static com.algonquincollege.cst8277.utility.MyConstants.INSURANCE_PLAN_RESOURCE_PATH;
import static com.algonquincollege.cst8277.utility.MyConstants.PATIENT_RESOURCE_NAME;
import static com.algonquincollege.cst8277.utility.MyConstants.RESOURCE_PATH_ID_ELEMENT;
import static com.algonquincollege.cst8277.utility.MyConstants.RESOURCE_PATH_ID_PATH;
import static com.algonquincollege.cst8277.utility.MyConstants.USER_ROLE;

import java.util.List;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.security.enterprise.SecurityContext;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.ForbiddenException;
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
import org.glassfish.soteria.WrappingCallerPrincipal;

import com.algonquincollege.cst8277.ejb.ACMEHealthService;
import com.algonquincollege.cst8277.entity.Patient;
import com.algonquincollege.cst8277.entity.SecurityUser;

@Path(PATIENT_RESOURCE_NAME)
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PatientResource {

    private static final Logger LOG = LogManager.getLogger();

    @EJB
    protected ACMEHealthService service;

    @Inject
    protected SecurityContext sc;

    @GET
    //Only a user with the SecurityRole ‘ADMIN_ROLE’ can get the list of all patients.
    @RolesAllowed({ADMIN_ROLE})
    public Response getPatients() {
        LOG.debug("retrieving all patients ...");
        List<Patient> patients = service.getAllPatients();
        Response response = Response.ok(patients).build();
        return response;
    }

    @GET
    //A user with either the role ‘ADMIN_ROLE’ or ‘USER_ROLE’ can get a specific patient.
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response getPatientById(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id) {
        LOG.debug("try to retrieve specific patient " + id);
        Response response = null;
        Patient patient = null;

        if (sc.isCallerInRole(ADMIN_ROLE)) {
        	patient = service.getPatientById(id);
            response = Response.status(patient == null ? Status.NOT_FOUND : Status.OK).entity(patient).build();
        } else if (sc.isCallerInRole(USER_ROLE)) {
            WrappingCallerPrincipal wCallerPrincipal = (WrappingCallerPrincipal) sc.getCallerPrincipal();
            SecurityUser sUser = (SecurityUser) wCallerPrincipal.getWrapped();
            patient = sUser.getPatient();
            if (patient != null && patient.getId() == id) {
                response = Response.status(Status.OK).entity(patient).build();
            } else {
            	//disallows a ‘USER_ROLE’ user from getting a patient that is not linked to the SecurityUser.
                throw new ForbiddenException("User trying to access resource it does not own (wrong userid)");
            }
        } else {
            response = Response.status(Status.BAD_REQUEST).build();
        }
        return response;
    }

    @POST
    //Only a user with the SecurityRole ‘ADMIN_ROLE’ can add a new patient.
    @RolesAllowed({ADMIN_ROLE})
    public Response addPatient(Patient newPatient) {
        Response response = null;
        Patient newPatientWithIdTimestamps = service.persistPatient(newPatient);
        // Build a SecurityUser linked to the new patient
        service.buildUserForNewPatient(newPatientWithIdTimestamps);
        response = Response.ok(newPatientWithIdTimestamps).build();
        return response;
    }

    @PUT
    @RolesAllowed({ADMIN_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response updatePatientById(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id, Patient patientWithUpdates) {
    	Response response = null;
    	Patient updatedPatient = service.updatePatientById(id, patientWithUpdates);
    	response = Response.status(updatedPatient == null ? Status.NOT_FOUND : Status.OK).entity(updatedPatient).build();
    	return response;
    }
    
    @DELETE
    @RolesAllowed({ADMIN_ROLE})
    @Path(RESOURCE_PATH_ID_PATH)
    public Response deletePatientById(@PathParam(RESOURCE_PATH_ID_ELEMENT) int id) {
    	Response response = null;
    	Patient patientDeleted = service.deletePatientById(id);
    	response = Response.ok(patientDeleted).build();
      	return response;
    }

    @GET
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    @Path(INSURANCE_PLAN_RESOURCE_PATH)
    public Response getInsurancePlans() {
    	Response response = null;
    	List<String> insurancePlans = service.getAllInsurancePlans();
    	response = Response.ok(insurancePlans).build();
    	return response;
    }
    
}