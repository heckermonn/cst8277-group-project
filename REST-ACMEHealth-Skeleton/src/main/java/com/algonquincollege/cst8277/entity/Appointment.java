/********************************************************************************************************
 * File:  Appointment.java Course Materials CST 8277
 *
 * @author Teddy Yap
 * 
 */
package com.algonquincollege.cst8277.entity;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;

@SuppressWarnings("unused")
/**
 * The persistent class for the appointment database table.
 */
@Entity
@Table(name = "appointment")
@Access(AccessType.FIELD)
@NamedQuery(name = Appointment.ALL_APPOINTMENTS_QUERY_NAME, query = "SELECT a FROM Appointment a")
@NamedQuery(name = Appointment.QUERY_SPECIFIC_APPOINTMENT, query = "SELECT a FROM Appointment a WHERE a.patient.id = :param1 AND a.procedure.id = :param2")
public class Appointment extends PojoBaseCompositeKey<AppointmentPK> implements Serializable {
	private static final long serialVersionUID = 1L;

	public static final String ALL_APPOINTMENTS_QUERY_NAME = "Appointment.findAll";
    public static final String QUERY_SPECIFIC_APPOINTMENT = "Appointment.findSpecificAppointment";

    // Hint - What annotation is used for a composite primary key type?
	@EmbeddedId
	protected AppointmentPK id;

	// @MapsId is used to map a part of composite key to an entity.
	@MapsId("patientId")
    @ManyToOne(cascade = CascadeType.ALL, optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "patient_id", referencedColumnName = "patient_id", nullable = false)
	protected Patient patient;

	//TODO A01 - Add missing annotations.  Similar to patient, this field is a part of the composite key of this entity.  What should be the cascade and fetch types?  Reference to a procedure is not optional.
	protected Procedure procedure;

	//TODO A02 - Add missing annotations.  What should be the cascade and fetch types?
	protected Doctor doctor;

	//TODO A03 - Add missing annotations.
	protected int year;

	//TODO A04 - Add missing annotations.
	protected String quarter;

	//TODO A05 - Add missing annotations.
	protected String appointmentStatus;

	public Appointment() {
		id = new AppointmentPK();
	}

	@Override
	public AppointmentPK getId() {
		return id;
	}

	@Override
	public void setId(AppointmentPK id) {
		this.id = id;
	}

	public Patient getPatient() {
		return patient;
	}

	public void setPatient(Patient patient) {
		id.setPatientId(patient.id);
		this.patient = patient;
	}

	public Procedure getProcedure() {
		return procedure;
	}

	public void setProcedure(Procedure procedure) {
		id.setProcedureId(procedure.id);
		this.procedure = procedure;
	}

	public Doctor getDoctor() {
		return doctor;
	}

	public void setDoctor(Doctor doctor) {
		this.doctor = doctor;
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

	public String getAppointmentStatus() {
		return appointmentStatus;
	}

	public void setAppointmentStatus(String appointmentStatus) {
		this.appointmentStatus = appointmentStatus;
	}

	//Inherited hashCode/equals is sufficient for this entity class

}