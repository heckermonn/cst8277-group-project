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
@Entity(name = "Doctor")
@Table(name = "doctor")
@AttributeOverride(name = "id", column = @Column(name = "doctor_id"))
@NamedQuery(name = Doctor.ALL_DOCTORS_QUERY, query = "SELECT DISTINCT d FROM Doctor d LEFT JOIN FETCH d.appointments")
// Yes - PojoBase (id, version, created, updated)
public class Doctor extends PojoBase implements Serializable {
	private static final long serialVersionUID = 1L;
	
	public static final String ALL_DOCTORS_QUERY = "Doctor.findAll";

	@Basic(optional = false)
	@Column(name = "first_name", nullable = false, length = 50)
	protected String firstName;

	@Basic(optional = false)
	@Column(name = "last_name", nullable = false, length = 50)
	protected String lastName;

	@Basic(optional = true)
	@Column(name = "credential", nullable = true, length = 45)
	protected String credential;

	@OneToMany(cascade = CascadeType.MERGE, fetch = FetchType.LAZY, mappedBy = "doctor")
	protected Set<Appointment> appointments = new HashSet<>();
	
	@Transient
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

	// Simplify JSON body, skip appointments (same as Patient.getAppointments)
	@JsonIgnore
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
