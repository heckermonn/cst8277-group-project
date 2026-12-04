/********************************************************************************************************
 * File:  Appointment.java Course Materials CST 8277
 *
 * @author Teddy Yap
 * 
 */
package com.algonquincollege.cst8277.entity;

import java.io.Serializable;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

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
// Relations are LAZY, so JOIN FETCH them for the REST layer (see appendix on Fetch Strategy)
@NamedQuery(name = Appointment.ALL_APPOINTMENTS_QUERY_NAME,
    query = "SELECT DISTINCT a FROM Appointment a LEFT JOIN FETCH a.patient LEFT JOIN FETCH a.procedure LEFT JOIN FETCH a.doctor")
@NamedQuery(name = Appointment.QUERY_SPECIFIC_APPOINTMENT,
    query = "SELECT DISTINCT a FROM Appointment a LEFT JOIN FETCH a.patient LEFT JOIN FETCH a.procedure LEFT JOIN FETCH a.doctor WHERE a.patient.id = :param1 AND a.procedure.id = :param2")
@NamedQuery(name = Appointment.QUERY_APPOINTMENTS_BY_PATIENT,
    query = "SELECT DISTINCT a FROM Appointment a LEFT JOIN FETCH a.patient LEFT JOIN FETCH a.procedure LEFT JOIN FETCH a.doctor WHERE a.patient.id = :param1")
public class Appointment extends PojoBaseCompositeKey<AppointmentPK> implements Serializable {
	private static final long serialVersionUID = 1L;

	public static final String ALL_APPOINTMENTS_QUERY_NAME = "Appointment.findAll";
    public static final String QUERY_SPECIFIC_APPOINTMENT = "Appointment.findSpecificAppointment";
    public static final String QUERY_APPOINTMENTS_BY_PATIENT = "Appointment.findByPatient";

    // Hint - What annotation is used for a composite primary key type?
	@EmbeddedId
	protected AppointmentPK id;

	// @MapsId is used to map a part of composite key to an entity.
	@MapsId("patientId")
    // MERGE (not ALL): removing an appointment must never cascade a remove to its patient
    @ManyToOne(cascade = CascadeType.MERGE, optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "patient_id", referencedColumnName = "patient_id", nullable = false)
	@JsonIgnoreProperties({"appointments", "supportGroups"})
	protected Patient patient;

	@MapsId("procedureId")
	@ManyToOne(cascade = CascadeType.MERGE, optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "procedure_id", referencedColumnName = "procedure_id", nullable = false)
	@JsonIgnoreProperties("appointments")
	protected Procedure procedure;

	// Doctor is optional: an appointment can be set up first and have a doctor assigned later
	@ManyToOne(cascade = CascadeType.MERGE, optional = true, fetch = FetchType.LAZY)
	@JoinColumn(name = "doctor_id", referencedColumnName = "doctor_id", nullable = true)
	@JsonIgnoreProperties("appointments")
	protected Doctor doctor;

	@Basic(optional = false)
	@Column(name = "year", nullable = false)
	protected int year;

	@Basic(optional = false)
	@Column(name = "quarter", nullable = false, length = 6)
	protected String quarter;

	@Basic(optional = true)
	@Column(name = "appointment_status", nullable = true, length = 3)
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