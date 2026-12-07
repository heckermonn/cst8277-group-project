/********************************************************************************************************
 * File:  AppointmentController.java
 * Course Materials CST 8277
 *
 * @author Louis Tran
 *
 */
package com.algonquincollege.cst8277.jsf;

import java.io.Serializable;
import java.net.URI;
import java.util.List;
import java.util.Map;

import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;
import org.glassfish.jersey.logging.LoggingFeature;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.core.UriBuilder;

import com.algonquincollege.cst8277.entity.Appointment;
import com.algonquincollege.cst8277.rest.resource.MyObjectMapperProvider;
import com.algonquincollege.cst8277.utility.MyConstants;

/**
 * Calls the REST AppointmentResource for the "Set Up Appointment", "Assign Doctor" and
 * "Set Appointment Status" screens (same client set-up as PatientController).
 */
@Named("appointmentController")
@SessionScoped
public class AppointmentController implements Serializable, MyConstants {
    /** explicit set serialVersionUID */
    private static final long serialVersionUID = 1L;

    @Inject
    protected FacesContext facesContext;
    @Inject
    protected LoginBean loginBean;

    protected List<Appointment> listOfAppointments;
    protected List<String> listOfQuarters;
    protected List<String> listOfAppointmentStatuses;
    protected boolean adding;
    protected boolean assigning;
    protected boolean settingStatus;

    static URI uri;
    static HttpAuthenticationFeature auth;
    protected Client client;
    protected WebTarget webTarget;

    public AppointmentController() {
        super();
    }

    @PostConstruct
    public void initialize() {
        uri = UriBuilder
                .fromUri(APPLICATION_CONTEXT_ROOT + APPLICATION_API_VERSION)
                .scheme(HTTP_SCHEMA)
                .host(HOST)
                .port(PORT)
                .build();

        auth = HttpAuthenticationFeature.basic(loginBean.getUsername(), loginBean.getPassword());

        client = ClientBuilder.newClient(
                new ClientConfig().register(MyObjectMapperProvider.class).register(new LoggingFeature()));

        webTarget = client.target(uri);
    }

    public List<Appointment> getAppointments() {
        return listOfAppointments;
    }

    public void loadAppointments() {
        Response response = webTarget
                .register(auth)
                .path(APPOINTMENT_RESOURCE_NAME)
                .request()
                .get();
        listOfAppointments = response.readEntity(new GenericType<List<Appointment>>(){});
    }

    public List<String> getQuarters() {
        if (listOfQuarters == null) {
            Response response = webTarget
                    .register(auth)
                    .path(APPOINTMENT_RESOURCE_NAME + QUARTER_RESOURCE_PATH)
                    .request()
                    .get();
            listOfQuarters = response.readEntity(new GenericType<List<String>>(){});
        }
        return listOfQuarters;
    }

    public List<String> getAppointmentStatuses() {
        if (listOfAppointmentStatuses == null) {
            Response response = webTarget
                    .register(auth)
                    .path(APPOINTMENT_RESOURCE_NAME + APPOINTMENT_STATUS_RESOURCE_PATH)
                    .request()
                    .get();
            listOfAppointmentStatuses = response.readEntity(new GenericType<List<String>>(){});
        }
        return listOfAppointmentStatuses;
    }

    public boolean isAdding() {
        return adding;
    }

    public void setAdding(boolean adding) {
        this.adding = adding;
    }

    /**
     * Toggles the "add-appointment" mode which determines whether the Set Up Appointment form is rendered
     */
    public void toggleAdding() {
        setAdding(!isAdding());
    }

    public boolean isAssigning() {
        return assigning;
    }

    public void setAssigning(boolean assigning) {
        this.assigning = assigning;
    }

    /**
     * Toggles the "assign-doctor" mode which determines whether the Assign Doctor form is rendered
     */
    public void toggleAssigning() {
        setAssigning(!isAssigning());
    }

    public boolean isSettingStatus() {
        return settingStatus;
    }

    public void setSettingStatus(boolean settingStatus) {
        this.settingStatus = settingStatus;
    }

    /**
     * Toggles the "set-status" mode which determines whether the Set Appointment Status form is rendered
     */
    public void toggleSettingStatus() {
        setSettingStatus(!isSettingStatus());
    }

    /**
     * Set Up Appointment: POST /appointment/patient/{patientId}/procedure/{procedureId}
     *
     * @return true if the appointment was created
     */
    public boolean addNewAppointment(int patientId, int procedureId, Appointment theNewAppointment) {
        Response response = webTarget
                .register(auth)
                .path(appointmentPath(patientId, procedureId))
                .request()
                .post(Entity.json(theNewAppointment));
        return handleResponse(response);
    }

    /**
     * Assign Doctor: PUT /appointment/patient/{patientId}/procedure/{procedureId}/doctor/{doctorId}
     *
     * @return true if the doctor was assigned
     */
    public boolean assignDoctor(int patientId, int procedureId, int doctorId) {
        Response response = webTarget
                .register(auth)
                .path(appointmentPath(patientId, procedureId) + APPOINTMENT_DOCTOR_PATH + doctorId)
                .request()
                .put(Entity.json(""));
        return handleResponse(response);
    }

    /**
     * Set Appointment Status: read the appointment first so its year and quarter are kept,
     * then PUT it back with the new status.
     *
     * @return true if the status was updated
     */
    public boolean setAppointmentStatus(int patientId, int procedureId, String appointmentStatus) {
        Response response = webTarget
                .register(auth)
                .path(appointmentPath(patientId, procedureId))
                .request()
                .get();
        if (response.getStatus() != Status.OK.getStatusCode()) {
            return handleResponse(response);
        }
        Appointment existing = response.readEntity(Appointment.class);
        Appointment withUpdates = new Appointment();
        withUpdates.setYear(existing.getYear());
        withUpdates.setQuarter(existing.getQuarter());
        withUpdates.setAppointmentStatus(appointmentStatus);
        response = webTarget
                .register(auth)
                .path(appointmentPath(patientId, procedureId))
                .request()
                .put(Entity.json(withUpdates));
        return handleResponse(response);
    }

    public String refreshAppointmentForm() {
        loadAppointments();
        return MAIN_PAGE_REDIRECT;
    }

    protected String appointmentPath(int patientId, int procedureId) {
        return APPOINTMENT_RESOURCE_NAME + APPOINTMENT_PATIENT_PATH + patientId + APPOINTMENT_PROCEDURE_PATH + procedureId;
    }

    /**
     * On success refresh the list; otherwise show the REST error message (e.g. "Appointment not found") on the page.
     */
    protected boolean handleResponse(Response response) {
        if (response.getStatus() == Status.OK.getStatusCode()) {
            response.close();
            loadAppointments();
            return true;
        }
        String message = response.getStatusInfo().getReasonPhrase();
        try {
            Map<String, Object> error = response.readEntity(new GenericType<Map<String, Object>>(){});
            if (error != null && error.get("reason-phrase") != null) {
                message = error.get("reason-phrase").toString();
            }
        }
        catch (Exception e) {
            // body was not JSON; keep the HTTP reason phrase
        }
        facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, message, null));
        return false;
    }

}
