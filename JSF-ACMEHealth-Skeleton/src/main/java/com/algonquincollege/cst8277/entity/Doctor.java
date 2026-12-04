/********************************************************************************************************
 * File:  Doctor.java Course Materials CST 8277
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
 * The persistent class for the doctor database table.
 */
//TODO D01 - Add the missing annotations.
//TODO D02 - Do we need a mapped super class?  If so, which one?
public class Doctor implements Serializable {
	private static final long serialVersionUID = 1L;
	
	public static final String ALL_DOCTORS_QUERY = "Doctor.findAll";

	// TODO D03 - Add annotations.
	protected String firstName;

	// TODO D04 - Add annotations.
	protected String lastName;

	// TODO D05 - Add annotations.
	protected String credential;

	// TODO D06 - Add annotations for 1:M relation.  What should be the cascade and fetch types?
	// TODO D07 - Add other missing annotations.
	protected Set<Appointment> appointments = new HashSet<>();
	
	// TODO D08 - Add annotations.
	protected boolean editable = false;

	public Doctor() {
		super();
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
		builder.append("Doctor[id = ").append(id).append(", firstName = ").append(firstName).append(", lastName = ")
				.append(lastName).append(", credential = ").append(credential)
				.append(", created = ").append(created).append(", updated = ").append(updated).append(", version = ").append(version).append("]");
		return builder.toString();
	}
	
}
