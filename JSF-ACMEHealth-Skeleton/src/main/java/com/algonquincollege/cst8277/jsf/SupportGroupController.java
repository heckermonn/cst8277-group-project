/********************************************************************************************************
 * File:  SupportGroupController.java Course Materials CST 8277
 *
 * @author Lu He
 */
package com.algonquincollege.cst8277.jsf;

import java.io.Serializable;
import java.net.URI;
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

import com.algonquincollege.cst8277.entity.Patient;
import com.algonquincollege.cst8277.entity.SupportGroup;
import com.algonquincollege.cst8277.rest.resource.MyObjectMapperProvider;
import com.algonquincollege.cst8277.utility.MyConstants;

/**
 * Backing bean for the Support Group Management and Join Support Group sections of main.xhtml.
 * Calls the REST API as the logged-in user (same pattern as PatientController and DoctorController).
 */
@Named("supportGroupController")
@SessionScoped
public class SupportGroupController implements Serializable, MyConstants {
    private static final long serialVersionUID = 1L;

    @Inject
    protected FacesContext facesContext;
    @Inject
    protected LoginBean loginBean;
    @Inject
    protected PatientController patientController; // fills the patient dropdown for Join Support Group

    protected List<SupportGroup> groups;
    protected SupportGroup selected = new SupportGroup(); // the group being added or edited
    protected Integer joinGroupId;
    protected Integer joinPatientId;

    static URI uri;
    static HttpAuthenticationFeature auth;
    protected Client client;
    protected WebTarget webTarget;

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
        loadGroups();
    }

    public void loadGroups() {
        Response response = webTarget.register(auth).path(SUPPORT_GROUP_RESOURCE_NAME).request().get();
        groups = response.readEntity(new GenericType<List<SupportGroup>>() {});
    }

    /**
     * Support Group Management: POST a new group (id 0) or PUT the edited one.
     */
    public String save() {
        Response response;
        if (selected.getId() == 0) {
            response = webTarget.register(auth).path(SUPPORT_GROUP_RESOURCE_NAME).request()
                .post(Entity.json(selected));
        } else {
            response = webTarget.register(auth).path(SUPPORT_GROUP_RESOURCE_NAME + SLASH + selected.getId()).request()
                .put(Entity.json(selected));
        }
        if (isSuccess(response)) {
            selected = new SupportGroup();
        } else {
            error("Support group could not be saved", response);
        }
        loadGroups();
        return null; //current page
    }

    public String edit(SupportGroup group) {
        this.selected = group;
        return null; //current page
    }

    public String cancelEdit() {
        this.selected = new SupportGroup();
        return null; //current page
    }

    public String delete(SupportGroup group) {
        Response response = webTarget.register(auth).path(SUPPORT_GROUP_RESOURCE_NAME + SLASH + group.getId()).request()
            .delete();
        if (!isSuccess(response)) {
            error("Support group could not be deleted", response);
        }
        loadGroups();
        return null; //current page
    }

    /**
     * Join Support Group: create a new support group membership.
     */
    public String join() {
        if (joinGroupId == null || joinPatientId == null) {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Select a support group and a patient", null));
            return null;
        }
        Response response = webTarget.register(auth)
            .path(SUPPORT_GROUP_RESOURCE_NAME + SLASH + joinGroupId + "/patient/" + joinPatientId).request()
            .put(Entity.json(""));
        if (!isSuccess(response)) {
            error("Patient could not join the support group", response);
        }
        loadGroups();
        return null; //current page
    }

    private static boolean isSuccess(Response response) {
        return response.getStatusInfo().getFamily() == Response.Status.Family.SUCCESSFUL;
    }

    private void error(String message, Response response) {
        facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
            message + " (HTTP " + response.getStatus() + ")", null));
    }

    public List<Patient> getPatients() {
        return patientController.getPatients();
    }

    public List<SupportGroup> getGroups() {
        return groups;
    }

    public SupportGroup getSelected() {
        return selected;
    }

    public void setSelected(SupportGroup selected) {
        this.selected = selected;
    }

    public Integer getJoinGroupId() {
        return joinGroupId;
    }

    public void setJoinGroupId(Integer joinGroupId) {
        this.joinGroupId = joinGroupId;
    }

    public Integer getJoinPatientId() {
        return joinPatientId;
    }

    public void setJoinPatientId(Integer joinPatientId) {
        this.joinPatientId = joinPatientId;
    }
}
