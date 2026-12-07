/********************************************************************************************************
 * File:  MainController.java
 * Course Materials CST 8277
 * 
 * @author Teddy Yap
 *
 */
package com.algonquincollege.cst8277.jsf;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.algonquincollege.cst8277.utility.MyConstants;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("mainController")
@SessionScoped
public class MainController implements Serializable, MyConstants {
    /** explicit set serialVersionUID */
    private static final long serialVersionUID = 1L;

    public static final String NONE = "None";
    public static final String PATIENT_MANAGEMENT = "Patient Management";
    public static final String MEDICAL_PROCEDURE_MANAGEMENT = "Medical Procedure Management";
    public static final String DOCTOR_MANAGEMENT = "Doctor Management";
    public static final String SUPPORT_GROUP_MANAGEMENT = "Support Group Management";
    public static final String SET_UP_APPOINTMENT = "Set Up Appointment";
    public static final String ASSIGN_DOCTOR = "Assign Doctor";
    public static final String SET_APPOINTMENT_STATUS = "Set Appointment Status";
    public static final String JOIN_SUPPORT_GROUP = "Join Support Group";
    
    @Inject
    protected PatientController patientController;

    @Inject
    protected DoctorController doctorController;

    @Inject
    protected ProcedureController procedureController;

    //TODO Add your own controllers here

    @Inject
    protected AppointmentController appointmentController;

    @Inject
    protected SupportGroupController supportGroupController;
    
    protected String optionChosen = "None";
    protected List<String> options = Stream.of(NONE, PATIENT_MANAGEMENT, MEDICAL_PROCEDURE_MANAGEMENT, DOCTOR_MANAGEMENT, SUPPORT_GROUP_MANAGEMENT, SET_UP_APPOINTMENT, ASSIGN_DOCTOR, SET_APPOINTMENT_STATUS, JOIN_SUPPORT_GROUP).collect(Collectors.toList());
    
    public MainController() {
    	super();
    }
    
    public String getOptionChosen() {
    	return optionChosen;
    }
    
    public void setOptionChosen(String option) {
    	optionChosen = option;
    }
    
    public List<String> getOptions() {
    	return options;
    }
    
    public String submitForm() {
    	return null; //current page
    }
    
    public void loadData() {
    	switch (optionChosen) {
    		case PATIENT_MANAGEMENT: patientController.loadPatients();
    		break;
    		case DOCTOR_MANAGEMENT: doctorController.loadDoctors();
    		break;
    		case MEDICAL_PROCEDURE_MANAGEMENT: procedureController.loadProcedures();
    		break;
    		//TODO Add your own cases here
    		case SET_UP_APPOINTMENT:
    		case ASSIGN_DOCTOR:
    		case SET_APPOINTMENT_STATUS: appointmentController.loadAppointments();
    		break;
    		case SUPPORT_GROUP_MANAGEMENT: supportGroupController.refresh();
    		break;
    		case JOIN_SUPPORT_GROUP: patientController.loadPatients();
    		supportGroupController.refresh();
    		break;
    	}
    }
    
}