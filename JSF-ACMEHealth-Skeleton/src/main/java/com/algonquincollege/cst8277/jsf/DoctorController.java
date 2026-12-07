/********************************************************************************************************
 * File:  DoctorController.java
 * Course Materials CST 8277
 *
 * Session-scoped controller for the Doctor Management screen.  Calls the REST resource /doctor (Part B).
 */
package com.algonquincollege.cst8277.jsf;

import java.io.Serializable;
import java.net.URI;
import java.util.Iterator;
import java.util.List;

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
import jakarta.ws.rs.core.UriBuilder;

import com.algonquincollege.cst8277.entity.Doctor;
import com.algonquincollege.cst8277.rest.resource.MyObjectMapperProvider;
import com.algonquincollege.cst8277.utility.MyConstants;

@Named("doctorController")
@SessionScoped
public class DoctorController implements Serializable, MyConstants {
    /** explicit set serialVersionUID */
    private static final long serialVersionUID = 1L;

    @Inject
    protected FacesContext facesContext;
    @Inject
    protected LoginBean loginBean;

    protected List<Doctor> listOfDoctors;
    protected boolean adding;

    static URI uri;
    static HttpAuthenticationFeature auth;
    protected Client client;
    protected WebTarget webTarget;

    public DoctorController() {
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

        loadDoctors();
    }

    public List<Doctor> getDoctors() {
        return listOfDoctors;
    }

    public void setDoctors(List<Doctor> listOfDoctors) {
        this.listOfDoctors = listOfDoctors;
    }

    public void loadDoctors() {
        Response response = webTarget
                .register(auth)
                .path(DOCTOR_RESOURCE_NAME)
                .request()
                .get();
        listOfDoctors = response.readEntity(new GenericType<List<Doctor>>(){});
    }

    public boolean isAdding() {
        return adding;
    }

    public void setAdding(boolean adding) {
        this.adding = adding;
    }

    /**
     * Toggles the "add-doctor" mode which determines whether the addDoctor form is rendered
     */
    public void toggleAdding() {
        setAdding(!isAdding());
    }

    public String editDoctor(Doctor doctor) {
        doctor.setEditable(true);
        return null; //current page
    }

    public String updateDoctor(Doctor doctor) {
        Response response = webTarget
                .register(auth)
                .path(DOCTOR_RESOURCE_NAME + "/" + doctor.getId())
                .request()
                .put(Entity.json(doctor));
        if (response.getStatus() == Response.Status.OK.getStatusCode()) {
            Doctor updatedDoctor = response.readEntity(Doctor.class);
            updatedDoctor.setEditable(false);
            int idx = listOfDoctors.indexOf(doctor);
            listOfDoctors.remove(idx);
            listOfDoctors.add(idx, updatedDoctor);
        } else {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Doctor could not be updated (HTTP " + response.getStatus() + ")", null));
        }
        return null; //current page
    }

    public String cancelUpdate(Doctor doctor) {
        doctor.setEditable(false);
        return null; //current page
    }

    public String deleteDoctor(int doctorId) {
        Response response = webTarget
                .register(auth)
                .path(DOCTOR_RESOURCE_NAME + "/" + doctorId)
                .request()
                .delete();
        if (response.getStatus() == Response.Status.OK.getStatusCode()) {
            listOfDoctors.removeIf(item -> item.getId() == doctorId);
        } else {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Doctor could not be deleted (HTTP " + response.getStatus() + ")", null));
        }
        return null; //current page
    }

    public String addNewDoctor(Doctor theNewDoctor) {
        Response response = webTarget
                .register(auth)
                .path(DOCTOR_RESOURCE_NAME)
                .request()
                .post(Entity.json(theNewDoctor));
        if (response.getStatus() == Response.Status.OK.getStatusCode()) {
            listOfDoctors.add(response.readEntity(Doctor.class));
        } else {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Doctor could not be added (HTTP " + response.getStatus() + ")", null));
        }
        return null; //current page
    }

    public String refreshDoctorForm() {
        Iterator<FacesMessage> facesMessageIterator = facesContext.getMessages();
        while (facesMessageIterator.hasNext()) {
            facesMessageIterator.next();
            facesMessageIterator.remove();
        }
        loadDoctors();
        return MAIN_PAGE_REDIRECT;
    }

}