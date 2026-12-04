/********************************************************************************************************
 * File:  NewPatientView.java
 * Course Materials CST 8277
 * 
 * @author Mike Norman
 * @author Teddy Yap
 * 
 */
package com.algonquincollege.cst8277.jsf;

import java.io.Serializable;

import com.algonquincollege.cst8277.entity.Patient;

import jakarta.faces.annotation.ManagedProperty;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("newPatient")
@ViewScoped
public class NewPatientView implements Serializable {
    /** explicit set serialVersionUID */
    private static final long serialVersionUID = 1L;

    protected String firstName;
    protected String lastName;
    protected String email;
    protected String phone;
    protected String insurancePlan;
    
    @Inject
    @ManagedProperty("#{patientController}")
    protected PatientController patientController;

    public NewPatientView() {
    }
    
    /**
     * @return  firstName
     */
    public String getFirstName() {
        return firstName;
    }
    
    /**
     * @param firstName  firstName to set
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * @return  lastName
     */
    public String getLastName() {
        return lastName;
    }
    
    /**
     * @param LastName  LastName to set
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    /**
     * @return  email
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * @param email  email to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @return  phone
     */
    public String getPhone() {
        return phone;
    }
    
    /**
     * @param phone  phone to set
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * @return  insurancePlan
     */
    public String getInsurancePlan() {
        return insurancePlan;
    }
    
    /**
     * @param insurancePlan  insurancePlan to set
     */
    public void setInsurancePlan(String insurancePlan) {
        this.insurancePlan = insurancePlan;
    }

    public void addPatient() {
        Patient theNewPatient = new Patient();
        theNewPatient.setFirstName(getFirstName());
        theNewPatient.setLastName(getLastName());
        theNewPatient.setEmail(getEmail());
        theNewPatient.setPhone(getPhone());
        theNewPatient.setInsurancePlan(getInsurancePlan());
        patientController.addNewPatient(theNewPatient);
        
        //clean up
        patientController.toggleAdding();
        setFirstName(null);
        setLastName(null);
        setEmail(null);
        setPhone(null);
        setInsurancePlan(null);
    }
    
}
