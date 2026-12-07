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

import com.algonquincollege.cst8277.rest.serializer.PatientMemberCountSerializer;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonSubTypes.Type;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@SuppressWarnings("unused")

/**
 * The persistent class for the support_group database table.
 */
@Entity(name = "SupportGroup")
@Table(name = "support_group")
@AttributeOverride(name = "id", column = @Column(name = "group_id"))
@NamedQuery(name = SupportGroup.ALL_SUPPORT_GROUPS_QUERY, query = "SELECT DISTINCT sg FROM SupportGroup sg LEFT JOIN FETCH sg.patients")
@NamedQuery(name = SupportGroup.SPECIFIC_SUPPORT_GROUP_QUERY, query = "SELECT DISTINCT sg FROM SupportGroup sg LEFT JOIN FETCH sg.patients WHERE sg.id = :param1")
@NamedQuery(name = SupportGroup.SUPPORT_GROUP_BY_NAME_QUERY, query = "SELECT sg FROM SupportGroup sg WHERE sg.name = :param1")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "chronic_care", discriminatorType = DiscriminatorType.INTEGER)
// Yes - PojoBase (id, version, created, updated)
public class SupportGroup extends PojoBase implements Serializable {
	private static final long serialVersionUID = 1L;
	
	public static final String ALL_SUPPORT_GROUPS_QUERY = "SupportGroup.findAll";
	public static final String SPECIFIC_SUPPORT_GROUP_QUERY = "SupportGroup.findById";
	public static final String SUPPORT_GROUP_BY_NAME_QUERY = "SupportGroup.findByName";

	@Basic(optional = false)
	@Column(name = "name", nullable = false, unique = true, length = 100)
	protected String name;

	@Basic(optional = false)
	@Column(name = "description", nullable = false, length = 100)
	protected String description;

	// Same column as the discriminator, so read-only here
	@Column(name = "chronic_care", nullable = false, insertable = false, updatable = false)
	protected boolean isChronicCare;

	@ManyToMany(mappedBy = "supportGroups", cascade = CascadeType.MERGE, fetch = FetchType.LAZY)
	protected Set<Patient> patients = new HashSet<Patient>();
	
	@Transient
	protected boolean editable = false;

	// Only used on the client side (JSF): holds the member count read back from the JSON
	@Transient
	protected int memberCount;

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

	// JSON only shows how many patients are members ("memberCount"), not the patients themselves
	@JsonProperty("memberCount")
	@JsonSerialize(using = PatientMemberCountSerializer.class)
	public Set<Patient> getPatients() {
		return patients;
	}

	@JsonIgnore
	public void setPatients(Set<Patient> patients) {
		this.patients = patients;
	}

	// Client side only (JSF reads the count back from the JSON); on the server use getPatients().size()
	@JsonIgnore
	public int getMemberCount() {
		return memberCount;
	}

	@JsonProperty("memberCount")
	public void setMemberCount(int memberCount) {
		this.memberCount = memberCount;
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
