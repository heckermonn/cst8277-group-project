/********************************************************************************************************
 * File:  NewDoctorView.java
 * Course Materials CST 8277
 *
 * View-scoped bean that holds the values typed in the "Add New Doctor" form.
 */
package com.algonquincollege.cst8277.jsf;

import java.io.Serializable;

import com.algonquincollege.cst8277.entity.Doctor;

import jakarta.faces.annotation.ManagedProperty;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("newDoctor")
@ViewScoped
public class NewDoctorView implements Serializable {
    /** explicit set serialVersionUID */
    private static final long serialVersionUID = 1L;

    protected String firstName;
    protected String lastName;
    protected String credential;

    @Inject
    @ManagedProperty("#{doctorController}")
    protected DoctorController doctorController;

    public NewDoctorView() {
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getCredential() {
        return credential;
    }

    public void setCredential(String credential) {
        this.credential = credential;
    }

    public void addDoctor() {
        Doctor theNewDoctor = new Doctor();
        theNewDoctor.setFirstName(getFirstName());
        theNewDoctor.setLastName(getLastName());
        theNewDoctor.setCredential(getCredential());

        doctorController.addNewDoctor(theNewDoctor);

        //clean up
        doctorController.toggleAdding();
        setFirstName(null);
        setLastName(null);
        setCredential(null);
    }

}