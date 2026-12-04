/********************************************************************************************************
 * File:  PatientController.java
 * Course Materials CST 8277
 * 
 * @author (original) Mike Norman
 * @author Teddy Yap
 *
 */
package com.algonquincollege.cst8277.jsf;

import java.io.Serializable;
import java.net.URI;
import java.util.Iterator;
import java.util.List;
import java.util.ResourceBundle;

import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;
import org.glassfish.jersey.logging.LoggingFeature;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.ServletContext;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

import com.algonquincollege.cst8277.utility.MyConstants;
import com.algonquincollege.cst8277.entity.Patient;
import com.algonquincollege.cst8277.rest.resource.MyObjectMapperProvider;

@Named("patientController")
@SessionScoped
public class PatientController implements Serializable, MyConstants {
    /** explicit set serialVersionUID */
    private static final long serialVersionUID = 1L;

    @Inject
    protected FacesContext facesContext;
    @Inject
    protected ExternalContext externalContext;
    @Inject
    protected ServletContext sc;
    @Inject
    protected LoginBean loginBean;

    protected List<Patient> listOfPatients;
    protected List<String> listOfInsurancePlans;
    protected boolean adding;
    protected ResourceBundle bundle;
    
    static URI uri;
    static HttpAuthenticationFeature auth;
    protected Client client;
    protected WebTarget webTarget;

    public PatientController() {
    	super();
        //bundle = ResourceBundle.getBundle(BUNDLE_BASENAME, facesContext.getViewRoot().getLocale());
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
        
        loadPatients();
    }

    public List<Patient> getPatients() {
        return listOfPatients;
    }
    
    public void setPatients(List<Patient> listOfPatients) {
        this.listOfPatients = listOfPatients;
    }
    
    public void loadPatients() {
    	Response response = webTarget
                .register(auth)
                .path(PATIENT_RESOURCE_NAME)
                .request()
                .get();
        listOfPatients = response.readEntity(new GenericType<List<Patient>>(){});
    }

    public boolean isAdding() {
        return adding;
    }
    
    public void setAdding(boolean adding) {
        this.adding = adding;
    }
    
    /**
     * Toggles the "add-patient" mode which determines whether the addPatient form is rendered
     */
    public void toggleAdding() {
        setAdding(!isAdding());
    }

    public String editPatient(Patient patient) {
        patient.setEditable(true);
        return null; //current page
    }

    public String updatePatient(Patient patient) {
        Response response = webTarget
        		.register(auth)
                .path(PATIENT_RESOURCE_NAME + "/" + patient.getId())
                .request()
                .put(Entity.json(patient));
        Patient updatedPatient = response.readEntity(Patient.class);
        updatedPatient.setEditable(false);
        int idx = listOfPatients.indexOf(patient);
        listOfPatients.remove(idx);
        listOfPatients.add(idx, updatedPatient);
        return null; //current page
    }

    public String cancelUpdate(Patient patient) {
        patient.setEditable(false);
        return null; //current page
    }

    public String deletePatient(int patientId) {
        Response response = webTarget
        		.register(auth)
                .path(PATIENT_RESOURCE_NAME + "/" + patientId)
                .request()
                .get();
        Patient patientToBeDeleted = response.readEntity(Patient.class);
        if (patientToBeDeleted != null) {
        	response = webTarget     	
                    .register(auth)
                    .path(PATIENT_RESOURCE_NAME + "/" + patientToBeDeleted.getId())
                    .request()
                    .delete();
        	Patient deletedPatient = response.readEntity(Patient.class);
            listOfPatients.remove(deletedPatient);
        }
        return null; //current page
    }

    public String addNewPatient(Patient theNewPatient) {
        Response response = webTarget
                .register(auth)
                .path(PATIENT_RESOURCE_NAME)
                .request()
                .post(Entity.json(theNewPatient));
        Patient newPatient = response.readEntity(Patient.class);
        listOfPatients.add(newPatient);
        return null; //current page
    }

    public String refreshPatientForm() {
        Iterator<FacesMessage> facesMessageIterator = facesContext.getMessages();
        while (facesMessageIterator.hasNext()) {
            facesMessageIterator.remove();
        }
        loadPatients();
        return MAIN_PAGE_REDIRECT;
    }
    
	public List<String> getInsurancePlans() {
    	Response response = webTarget
                .register(auth)
                .path(PATIENT_RESOURCE_NAME + INSURANCE_PLAN_RESOURCE_PATH)
                .request()
                .get();
        listOfInsurancePlans = response.readEntity(new GenericType<List<String>>(){});
        return listOfInsurancePlans;
	}
	
}