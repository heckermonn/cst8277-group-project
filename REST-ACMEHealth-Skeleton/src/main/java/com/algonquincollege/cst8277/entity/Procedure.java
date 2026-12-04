/********************************************************************************************************
 * File:  Procedure.java Course Materials CST 8277
 *
 * @author Teddy Yap
 * 
 */
package com.algonquincollege.cst8277.entity;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonIgnore;

@SuppressWarnings("unused")

/**
 * The persistent class for the procedure database table.
 */
//TODO PR01 - Add the missing annotations.
//TODO PR02 - Do we need a mapped super class?  If so, which one?
public class Procedure implements Serializable {
	private static final long serialVersionUID = 1L;
	
	public static final String ALL_PROCEDURES_QUERY = "Procedure.findAll";

	// TODO PR03 - Add missing annotations.
	protected String procedureCode;

	// TODO PR04 - Add missing annotations.
	protected String procedureTitle;

	// TODO PR05 - Add missing annotations.
	protected Integer durationMinutes;

	// TODO PR06 - Add missing annotations.
	protected Short teleHealth;
	
	// TODO PR07 - Add annotations for 1:M relation.  What should be the cascade and fetch types?
	// TODO PR08 - Add other missing annotations.
	protected Set<Appointment> appointments = new HashSet<>();
	
	// TODO PR09 - Add missing annotations.
	protected boolean editable = false;

	public Procedure() {
		super();
	}

	public String getProcedureCode() {
		return procedureCode;
	}

	public void setProcedureCode(String procedureCode) {
		this.procedureCode = procedureCode;
	}

	public String getProcedureTitle() {
		return procedureTitle;
	}

	public void setProcedureTitle(String procedureTitle) {
		this.procedureTitle = procedureTitle;
	}

	public Integer getDurationMinutes() {
		return durationMinutes;
	}

	public void setDurationMinutes(Integer durationMinutes) {
		this.durationMinutes = durationMinutes;
	}

	public Short getTeleHealth() {
		return teleHealth;
	}

	public void setTeleHealth(Short teleHealth) {
		this.teleHealth = teleHealth;
	}

	public Set<Appointment> getAppointments() {
		return appointments;
	}

	public void setAppointments(Set<Appointment> appointments) {
		this.appointments = appointments;
	}

	public boolean isEditable() {
		return editable;
	}

	public void setEditable(boolean editable) {
		this.editable = editable;
	}

	//Inherited hashCode/equals is sufficient for this Entity class

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Procedure[id = ").append(id).append(", procedureCode = ").append(procedureCode).append(", procedureTitle = ")
				.append(procedureTitle).append(", durationMinutes = ").append(durationMinutes).append(", teleHealth = ").append(teleHealth)
				.append(", created = ").append(created).append(", updated = ").append(updated).append(", version = ").append(version).append("]");
		return builder.toString();
	}
	
}
