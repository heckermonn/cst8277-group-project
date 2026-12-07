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
@Entity(name = "Procedure")
@Table(name = "medical_procedure")
@AttributeOverride(name = "id", column = @Column(name = "procedure_id"))
@NamedQuery(name = Procedure.ALL_PROCEDURES_QUERY, query = "SELECT DISTINCT p FROM Procedure p LEFT JOIN FETCH p.appointments")
// Yes - PojoBase (id, version, created, updated)
public class Procedure extends PojoBase implements Serializable {
	private static final long serialVersionUID = 1L;
	
	public static final String ALL_PROCEDURES_QUERY = "Procedure.findAll";

	@Basic(optional = false)
	@Column(name = "procedure_code", nullable = false, length = 7)
	protected String procedureCode;

	@Basic(optional = false)
	@Column(name = "procedure_title", nullable = false, length = 100)
	protected String procedureTitle;

	@Basic(optional = false)
	@Column(name = "duration_minutes", nullable = false)
	protected Integer durationMinutes;

	@Basic(optional = false)
	@Column(name = "telehealth", nullable = false)
	protected Short teleHealth;
	
	@OneToMany(cascade = CascadeType.MERGE, fetch = FetchType.LAZY, mappedBy = "procedure")
	protected Set<Appointment> appointments = new HashSet<>();
	
	@Transient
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
		builder.append("Procedure[id = ").append(id).append(", procedureCode = ").append(procedureCode).append(", procedureTitle = ")
				.append(procedureTitle).append(", durationMinutes = ").append(durationMinutes).append(", teleHealth = ").append(teleHealth)
				.append(", created = ").append(created).append(", updated = ").append(updated).append(", version = ").append(version).append("]");
		return builder.toString();
	}
	
}
