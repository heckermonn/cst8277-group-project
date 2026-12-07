/********************************************************************************************************
 * File:  AppointmentView.java
 * Course Materials CST 8277
 *
 * @author Louis Tran
 *
 */
package com.algonquincollege.cst8277.jsf;

import java.io.Serializable;

import com.algonquincollege.cst8277.entity.Appointment;

import jakarta.faces.annotation.ManagedProperty;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * Form fields for the Set Up Appointment, Assign Doctor and Set Appointment Status screens.
 */
@Named("appointmentView")
@ViewScoped
public class AppointmentView implements Serializable {
    /** explicit set serialVersionUID */
    private static final long serialVersionUID = 1L;

    protected int patientId;
    protected int procedureId;
    protected int year;
    protected String quarter;
    protected int doctorId;
    protected String appointmentStatus;

    @Inject
    @ManagedProperty("#{appointmentController}")
    protected AppointmentController appointmentController;

    public AppointmentView() {
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public int getProcedureId() {
        return procedureId;
    }

    public void setProcedureId(int procedureId) {
        this.procedureId = procedureId;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getQuarter() {
        return quarter;
    }

    public void setQuarter(String quarter) {
        this.quarter = quarter;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public String getAppointmentStatus() {
        return appointmentStatus;
    }

    public void setAppointmentStatus(String appointmentStatus) {
        this.appointmentStatus = appointmentStatus;
    }

    public void addAppointment() {
        Appointment theNewAppointment = new Appointment();
        theNewAppointment.setYear(getYear());
        theNewAppointment.setQuarter(getQuarter());
        if (appointmentController.addNewAppointment(getPatientId(), getProcedureId(), theNewAppointment)) {
            appointmentController.toggleAdding();
            clear();
        }
    }

    public void assignDoctor() {
        if (appointmentController.assignDoctor(getPatientId(), getProcedureId(), getDoctorId())) {
            appointmentController.toggleAssigning();
            clear();
        }
    }

    public void setStatus() {
        if (appointmentController.setAppointmentStatus(getPatientId(), getProcedureId(), getAppointmentStatus())) {
            appointmentController.toggleSettingStatus();
            clear();
        }
    }

    protected void clear() {
        setPatientId(0);
        setProcedureId(0);
        setYear(0);
        setQuarter(null);
        setDoctorId(0);
        setAppointmentStatus(null);
    }

}
