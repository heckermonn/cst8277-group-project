/********************************************************************************************************
 * File:  ProcedureController.java
 * Course Materials CST 8277
 *
 * Session-scoped controller for the Procedure Management screen.  Calls the REST resource /procedure (Part B).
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

import com.algonquincollege.cst8277.entity.Procedure;
import com.algonquincollege.cst8277.rest.resource.MyObjectMapperProvider;
import com.algonquincollege.cst8277.utility.MyConstants;

@Named("procedureController")
@SessionScoped
public class ProcedureController implements Serializable, MyConstants {
    /** explicit set serialVersionUID */
    private static final long serialVersionUID = 1L;

    @Inject
    protected FacesContext facesContext;
    @Inject
    protected LoginBean loginBean;

    protected List<Procedure> listOfProcedures;
    protected boolean adding;

    static URI uri;
    static HttpAuthenticationFeature auth;
    protected Client client;
    protected WebTarget webTarget;

    public ProcedureController() {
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

        loadProcedures();
    }

    public List<Procedure> getProcedures() {
        return listOfProcedures;
    }

    public void setProcedures(List<Procedure> listOfProcedures) {
        this.listOfProcedures = listOfProcedures;
    }

    public void loadProcedures() {
        Response response = webTarget
                .register(auth)
                .path(PROCEDURE_RESOURCE_NAME)
                .request()
                .get();
        listOfProcedures = response.readEntity(new GenericType<List<Procedure>>(){});
    }

    public boolean isAdding() {
        return adding;
    }

    public void setAdding(boolean adding) {
        this.adding = adding;
    }

    /**
     * Toggles the "add-procedure" mode which determines whether the addProcedure form is rendered
     */
    public void toggleAdding() {
        setAdding(!isAdding());
    }

    public String editProcedure(Procedure procedure) {
        procedure.setEditable(true);
        return null; //current page
    }

    public String updateProcedure(Procedure procedure) {
        Response response = webTarget
                .register(auth)
                .path(PROCEDURE_RESOURCE_NAME + "/" + procedure.getId())
                .request()
                .put(Entity.json(procedure));
        if (response.getStatus() == Response.Status.OK.getStatusCode()) {
            Procedure updatedProcedure = response.readEntity(Procedure.class);
            updatedProcedure.setEditable(false);
            int idx = listOfProcedures.indexOf(procedure);
            listOfProcedures.remove(idx);
            listOfProcedures.add(idx, updatedProcedure);
        } else {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Procedure could not be updated (HTTP " + response.getStatus() + ")", null));
        }
        return null; //current page
    }

    public String cancelUpdate(Procedure procedure) {
        procedure.setEditable(false);
        return null; //current page
    }

    public String deleteProcedure(int procedureId) {
        Response response = webTarget
                .register(auth)
                .path(PROCEDURE_RESOURCE_NAME + "/" + procedureId)
                .request()
                .delete();
        if (response.getStatus() == Response.Status.OK.getStatusCode()) {
            listOfProcedures.removeIf(item -> item.getId() == procedureId);
        } else {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Procedure could not be deleted (HTTP " + response.getStatus() + ")", null));
        }
        return null; //current page
    }

    public String addNewProcedure(Procedure theNewProcedure) {
        Response response = webTarget
                .register(auth)
                .path(PROCEDURE_RESOURCE_NAME)
                .request()
                .post(Entity.json(theNewProcedure));
        if (response.getStatus() == Response.Status.OK.getStatusCode()) {
            listOfProcedures.add(response.readEntity(Procedure.class));
        } else {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Procedure could not be added (HTTP " + response.getStatus() + ")", null));
        }
        return null; //current page
    }

    public String refreshProcedureForm() {
        Iterator<FacesMessage> facesMessageIterator = facesContext.getMessages();
        while (facesMessageIterator.hasNext()) {
            facesMessageIterator.next();
            facesMessageIterator.remove();
        }
        loadProcedures();
        return MAIN_PAGE_REDIRECT;
    }

}