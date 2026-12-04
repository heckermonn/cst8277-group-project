/********************************************************************************************************
 * File:  SupportGroup.java Course Materials CST 8277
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
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonSubTypes.Type;

@SuppressWarnings("unused")

/**
 * The persistent class for the support_group database table.
 */
//TODO SG01 - Add the missing annotations.
//TODO SG02 - SupportGroup has subclasses ChronicCare and NonChronicCare.  Look at lecture slides for InheritanceType.
//TODO SG03 - Do we need a mapped super class?  If so, which one?
public class SupportGroup implements Serializable {
	private static final long serialVersionUID = 1L;
	
	public static final String ALL_SUPPORT_GROUPS_QUERY = "SupportGroup.findAll";

	// TODO SG04 - Add the missing annotations.
	protected String name;

	// TODO SG05 - Add the missing annotations.
	protected String description;

	// TODO SG06 - Add the missing annotations.
	protected boolean isChronicCare;

	// TODO SG07 - Add the M:N annotation.  What should be the cascade and fetch types?
	// TODO SG08 - Add other missing annotations.
	protected Set<Patient> patients = new HashSet<Patient>();
	
	// TODO SG09 - Add the missing annotations.
	protected boolean editable = false;

	public SupportGroup() {
		super();
	}

    public SupportGroup(boolean isChronicCare) {
        this();
        this.isChronicCare = isChronicCare;
    }

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
	
	public boolean getChronicCare() {
		return this.isChronicCare;
	}

	public void setChronicCare(boolean isChronicCare) {
		this.isChronicCare = isChronicCare;
	}

	public Set<Patient> getPatients() {
		return patients;
	}

	public void setPatients(Set<Patient> patients) {
		this.patients = patients;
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
		builder.append("SupportGroup[id = ").append(id).append(", name = ").append(name).append(", description = ")
				.append(description).append(", isChronicCare = ").append(isChronicCare)
				.append(", created = ").append(created).append(", updated = ").append(updated).append(", version = ").append(version).append("]");
		return builder.toString();
	}
	
}
