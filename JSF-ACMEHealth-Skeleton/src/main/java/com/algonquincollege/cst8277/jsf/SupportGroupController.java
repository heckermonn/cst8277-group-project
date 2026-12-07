/********************************************************************************************************
 * File:  SupportGroupController.java Course Materials CST 8277
 *
 * @author Lu He
 */
package com.algonquincollege.cst8277.jsf;

import java.io.Serializable;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;
import org.glassfish.jersey.logging.LoggingFeature;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

import com.algonquincollege.cst8277.entity.Patient;
import com.algonquincollege.cst8277.rest.resource.MyObjectMapperProvider;
import com.algonquincollege.cst8277.utility.MyConstants;

// Backing bean for Support Group Management and Join Support Group pages.
// Calls the REST api as the logged-in user, same idea as PatientController / DoctorController.
// Groups are read as plain Maps so the JSF side doesn't depend on the ChronicCare/NonChronicCare
// classes. The REST side picks the subclass from the chronicCare flag.
@Named("supportGroupController")
@SessionScoped
public class SupportGroupController implements Serializable, MyConstants {
    private static final long serialVersionUID = 1L;

    @Inject protected LoginBean loginBean;
    @Inject protected PatientController patientController; // used to fill the patient dropdown

    protected List<Map<String, Object>> groups;
    protected Integer selectedId;          // null = creating a new group
    protected String name;
    protected String description;
    protected boolean chronicCare;
    protected Integer joinGroupId;
    protected Integer joinPatientId;
    protected String message;              // key from Bundle.properties, null = no message

    protected WebTarget webTarget;
    protected HttpAuthenticationFeature auth;

    private WebTarget target() {
        return webTarget.register(auth).path(SUPPORT_GROUP_RESOURCE_NAME);
    }

    @PostConstruct
    public void init() {
        URI uri = UriBuilder.fromUri(APPLICATION_CONTEXT_ROOT + APPLICATION_API_VERSION)
            .scheme(HTTP_SCHEMA).host(HOST).port(PORT).build();
        auth = HttpAuthenticationFeature.basic(loginBean.getUsername(), loginBean.getPassword());
        webTarget = ClientBuilder.newClient(
            new ClientConfig().register(MyObjectMapperProvider.class).register(new LoggingFeature())).target(uri);
        loadGroups();
    }

    public void loadGroups() {
        Response r = target().request().get();
        groups = r.readEntity(new GenericType<List<Map<String, Object>>>() {});
    }

    // reload the groups and clear the last message (used when a support group screen is opened / refreshed)
    public void refresh() {
        message = null;
        loadGroups();
    }

    public void save() {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("description", description);
        body.put("chronicCare", chronicCare);
        Response r;
        if (selectedId == null) {
            r = target().request().post(Entity.entity(body, MediaType.APPLICATION_JSON));
        } else {
            r = target().path(String.valueOf(selectedId)).request()
                .put(Entity.entity(body, MediaType.APPLICATION_JSON));
        }
        message = messageFor(r, "msgGroupExists");
        clearForm();
        loadGroups();
    }

    public void edit(Map<String, Object> g) {
        selectedId = ((Number) g.get("id")).intValue();
        name = (String) g.get("name");
        description = (String) g.get("description");
        chronicCare = Boolean.TRUE.equals(g.get("chronicCare"));
    }

    public void cancelEdit() {
        clearForm();
    }

    public void delete(Map<String, Object> g) {
        Response r = target().path(String.valueOf(g.get("id"))).request().delete();
        message = messageFor(r, null);
        loadGroups();
    }

    // join support group / group membership registration
    public void join() {
        Response r = target().path(joinGroupId + "/patient/" + joinPatientId)
            .request().post(Entity.entity("", MediaType.APPLICATION_JSON));
        message = messageFor(r, "msgAlreadyMember");
        loadGroups();
    }

    // Bundle.properties key for the response: null on success, conflictKey on 409, msgRequestFailed otherwise
    private static String messageFor(Response r, String conflictKey) {
        if (r.getStatusInfo().getFamily() == Response.Status.Family.SUCCESSFUL) {
            return null;
        }
        return (r.getStatus() == 409 && conflictKey != null) ? conflictKey : "msgRequestFailed";
    }

    private void clearForm() {
        selectedId = null; name = null; description = null; chronicCare = false;
    }

    public List<Patient> getPatients() { return patientController.getPatients(); }

    public List<Map<String, Object>> getGroups() { return groups; }
    public Integer getSelectedId() { return selectedId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isChronicCare() { return chronicCare; }
    public void setChronicCare(boolean chronicCare) { this.chronicCare = chronicCare; }
    public Integer getJoinGroupId() { return joinGroupId; }
    public void setJoinGroupId(Integer id) { this.joinGroupId = id; }
    public Integer getJoinPatientId() { return joinPatientId; }
    public void setJoinPatientId(Integer id) { this.joinPatientId = id; }
    public String getMessage() { return message; }
}
