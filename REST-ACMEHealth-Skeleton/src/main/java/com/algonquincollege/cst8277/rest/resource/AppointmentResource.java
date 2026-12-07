/********************************************************************************************************
 * File:  AppointmentResource.java Course Materials CST 8277
 *
 * @author Louis Tran
 *
 */
package com.algonquincollege.cst8277.rest.resource;

import static com.algonquincollege.cst8277.utility.MyConstants.ADMIN_ROLE;
import static com.algonquincollege.cst8277.utility.MyConstants.APPOINTMENT_BY_PATIENT_PATH;
import static com.algonquincollege.cst8277.utility.MyConstants.APPOINTMENT_DOCTOR_PATH;
import static com.algonquincollege.cst8277.utility.MyConstants.APPOINTMENT_PATH;
import static com.algonquincollege.cst8277.utility.MyConstants.APPOINTMENT_RESOURCE_NAME;
import static com.algonquincollege.cst8277.utility.MyConstants.DOCTOR_ID_ELEMENT;
import static com.algonquincollege.cst8277.utility.MyConstants.PATIENT_ID_ELEMENT;
import static com.algonquincollege.cst8277.utility.MyConstants.PROCEDURE_ID_ELEMENT;
import static com.algonquincollege.cst8277.utility.MyConstants.QUARTER_RESOURCE_PATH;
import static com.algonquincollege.cst8277.utility.MyConstants.APPOINTMENT_STATUS_RESOURCE_PATH;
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
import com.algonquincollege.cst8277.entity.Appointment;
import com.algonquincollege.cst8277.entity.Patient;
import com.algonquincollege.cst8277.entity.SecurityUser;

/**
 * REST resource for appointments.  An appointment is identified by its composite key (patient, procedure):
 * <pre>
 * GET    /appointment                                             ADMIN, USER all appointments (USER: own only)
 * GET    /appointment/patient/{patientId}                         ADMIN, USER a patient's appointments (USER: own only)
 * GET    /appointment/patient/{patientId}/procedure/{procedureId} ADMIN, USER one appointment (USER: own only)
 * POST   /appointment/patient/{patientId}/procedure/{procedureId} ADMIN       set up a new appointment
 * PUT    /appointment/patient/{patientId}/procedure/{procedureId} ADMIN       update year, quarter, status
 * PUT    /appointment/patient/{p}/procedure/{q}/doctor/{doctorId} ADMIN       assign a doctor
 * DELETE /appointment/patient/{patientId}/procedure/{procedureId} ADMIN       delete an appointment
 * GET    /appointment/quarter                                     ADMIN, USER valid quarters (for dropdowns)
 * GET    /appointment/status                                      ADMIN, USER valid status codes (for dropdowns)
 * </pre>
 */
@Path(APPOINTMENT_RESOURCE_NAME)
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AppointmentResource {

    private static final Logger LOG = LogManager.getLogger();

    @EJB
    protected ACMEHealthService service;

    @Inject
    protected SecurityContext sc;

    @GET
    // ADMIN_ROLE sees every appointment; a USER_ROLE user can read their own appointments
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    public Response getAppointments() {
        LOG.debug("retrieving appointments ...");
        List<Appointment> appointments = null;
        if (sc.isCallerInRole(ADMIN_ROLE)) {
            appointments = service.getAllAppointments();
        } else {
            Patient patient = getCallerPatient();
            if (patient == null) {
                throw new ForbiddenException("User is not linked to a patient");
            }
            appointments = service.getAppointmentsForPatient(patient.getId());
        }
        return Response.ok(appointments).build();
    }

    @GET
    // A USER_ROLE user can read their own appointments
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    @Path(APPOINTMENT_BY_PATIENT_PATH)
    public Response getAppointmentsForPatient(@PathParam(PATIENT_ID_ELEMENT) int patientId) {
        LOG.debug("retrieving appointments for patient {}", patientId);
        checkCallerOwnsPatient(patientId);
        List<Appointment> appointments = service.getAppointmentsForPatient(patientId);
        return Response.ok(appointments).build();
    }

    @GET
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    @Path(APPOINTMENT_PATH)
    public Response getAppointment(@PathParam(PATIENT_ID_ELEMENT) int patientId,
        @PathParam(PROCEDURE_ID_ELEMENT) int procedureId) {
        LOG.debug("retrieving appointment for patient {} and procedure {}", patientId, procedureId);
        checkCallerOwnsPatient(patientId);
        Appointment appointment = service.getAppointment(patientId, procedureId);
        return appointment == null ? error(Status.NOT_FOUND, "Appointment not found") : Response.ok(appointment).build();
    }

    @POST
    // Only an ADMIN_ROLE user can associate a procedure (and/or a doctor) to an appointment, so only ADMIN creates one
    @RolesAllowed({ADMIN_ROLE})
    @Path(APPOINTMENT_PATH)
    public Response addAppointment(@PathParam(PATIENT_ID_ELEMENT) int patientId,
        @PathParam(PROCEDURE_ID_ELEMENT) int procedureId, Appointment newAppointment) {
        LOG.debug("adding appointment for patient {} and procedure {}", patientId, procedureId);
        String invalid = validate(newAppointment);
        if (invalid != null) {
            return error(Status.BAD_REQUEST, invalid);
        }
        // Checked here, not inside the EJB: an exception thrown from the EJB is wrapped and rolls back as a 500
        if (service.getAppointment(patientId, procedureId) != null) {
            return error(Status.CONFLICT, "Patient " + patientId + " already has an appointment for procedure " + procedureId);
        }
        Appointment appointment = service.persistAppointment(patientId, procedureId, newAppointment);
        if (appointment == null) {
            return error(Status.NOT_FOUND, "Patient, procedure or doctor not found");
        }
        return Response.ok(appointment).build();
    }

    @PUT
    // Used for "Set Appointment Status" (and correcting year/quarter)
    @RolesAllowed({ADMIN_ROLE})
    @Path(APPOINTMENT_PATH)
    public Response updateAppointment(@PathParam(PATIENT_ID_ELEMENT) int patientId,
        @PathParam(PROCEDURE_ID_ELEMENT) int procedureId, Appointment appointmentWithUpdates) {
        LOG.debug("updating appointment for patient {} and procedure {}", patientId, procedureId);
        String invalid = validate(appointmentWithUpdates);
        if (invalid != null) {
            return error(Status.BAD_REQUEST, invalid);
        }
        Appointment appointment = service.updateAppointment(patientId, procedureId, appointmentWithUpdates);
        return appointment == null ? error(Status.NOT_FOUND, "Appointment not found") : Response.ok(appointment).build();
    }

    @PUT
    // Only an ADMIN_ROLE user can associate a doctor to an appointment ("Assign Doctor")
    @RolesAllowed({ADMIN_ROLE})
    @Path(APPOINTMENT_DOCTOR_PATH)
    public Response assignDoctor(@PathParam(PATIENT_ID_ELEMENT) int patientId,
        @PathParam(PROCEDURE_ID_ELEMENT) int procedureId, @PathParam(DOCTOR_ID_ELEMENT) int doctorId) {
        LOG.debug("assigning doctor {} to appointment for patient {} and procedure {}", doctorId, patientId, procedureId);
        Appointment appointment = service.assignDoctorToAppointment(patientId, procedureId, doctorId);
        return appointment == null ? error(Status.NOT_FOUND, "Appointment or doctor not found") : Response.ok(appointment).build();
    }

    @DELETE
    // Only an ADMIN_ROLE user can delete any entities
    @RolesAllowed({ADMIN_ROLE})
    @Path(APPOINTMENT_PATH)
    public Response deleteAppointment(@PathParam(PATIENT_ID_ELEMENT) int patientId,
        @PathParam(PROCEDURE_ID_ELEMENT) int procedureId) {
        LOG.debug("deleting appointment for patient {} and procedure {}", patientId, procedureId);
        Appointment appointment = service.deleteAppointment(patientId, procedureId);
        return appointment == null ? error(Status.NOT_FOUND, "Appointment not found") : Response.ok(appointment).build();
    }

    @GET
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    @Path(QUARTER_RESOURCE_PATH)
    public Response getQuarters() {
        return Response.ok(service.getAllQuarters()).build();
    }

    @GET
    @RolesAllowed({ADMIN_ROLE, USER_ROLE})
    @Path(APPOINTMENT_STATUS_RESOURCE_PATH)
    public Response getAppointmentStatuses() {
        return Response.ok(service.getAllAppointmentStatuses()).build();
    }

    /**
     * Check the request body before it reaches the database, so bad input is a 400 and not a 500.
     *
     * @return a message describing what is wrong, or null if the appointment is valid
     */
    protected String validate(Appointment appointment) {
        if (appointment == null) {
            return "Request body is required";
        }
        if (appointment.getYear() <= 0) {
            return "year is required and must be positive";
        }
        if (appointment.getQuarter() == null || !service.getAllQuarters().contains(appointment.getQuarter())) {
            return "quarter must be one of " + service.getAllQuarters();
        }
        String status = appointment.getAppointmentStatus();
        if (status != null && !service.getAllAppointmentStatuses().contains(status)) {
            return "appointmentStatus must be one of " + service.getAllAppointmentStatuses();
        }
        return null;
    }

    private static Response error(Status status, String message) {
        return Response.status(status).entity(new HttpErrorResponse(status.getStatusCode(), message)).build();
    }

    /**
     * ADMIN_ROLE may access any patient's appointments.  A USER_ROLE caller may only access the appointments
     * of the patient linked to their SecurityUser (same approach as PatientResource.getPatientById).
     *
     * @throws ForbiddenException if a USER_ROLE caller asks for another patient's appointments
     */
    protected void checkCallerOwnsPatient(int patientId) {
        if (sc.isCallerInRole(ADMIN_ROLE)) {
            return;
        }
        Patient patient = getCallerPatient();
        if (patient == null || patient.getId() != patientId) {
            throw new ForbiddenException("User trying to access resource it does not own (wrong userid)");
        }
    }

    /**
     * Same approach as PatientResource.getPatientById: unwrap the SecurityUser from the caller principal.
     *
     * @return the patient linked to the logged-in user, or null if there is none (e.g. admin)
     */
    protected Patient getCallerPatient() {
        WrappingCallerPrincipal wCallerPrincipal = (WrappingCallerPrincipal) sc.getCallerPrincipal();
        SecurityUser sUser = (SecurityUser) wCallerPrincipal.getWrapped();
        return sUser.getPatient();
    }
}
