/********************************************************************************************************
 * File:  SecurityUser.java Course Materials CST 8277
 *
 * @author Teddy Yap
 * @author Shariar (Shawn) Emami
 * 
 */
package com.algonquincollege.cst8277.entity;

import java.io.Serializable;
import java.security.Principal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import com.algonquincollege.cst8277.rest.serializer.SecurityRoleSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * User class used for (JSR-375) Jakarta EE Security authorization/authentication
 */
@Entity
@Table(name = "security_user")
// Roles and patient are LAZY, so fetch them here: the principal is used after the persistence context closes
@NamedQuery(name = SecurityUser.SECURITY_USER_BY_NAME,
    query = "SELECT DISTINCT u FROM SecurityUser u LEFT JOIN FETCH u.roles LEFT JOIN FETCH u.patient WHERE u.username = :param1")
@NamedQuery(name = SecurityUser.SECURITY_USER_BY_PATIENT_ID,
    query = "SELECT u FROM SecurityUser u WHERE u.patient.id = :param1")
public class SecurityUser implements Serializable, Principal {
  /** Explicit set serialVersionUID */
  private static final long serialVersionUID = 1L;
  
  public static final String SECURITY_USER_BY_NAME = "SecurityUser.userByName";
  public static final String SECURITY_USER_BY_PATIENT_ID = "SecurityUser.userByPatientId";

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "user_id", nullable = false)
  protected int id;
  
  @Basic(optional = false)
  @Column(name = "username", nullable = false, length = 100, unique = true)
  protected String username;
  
  @Basic(optional = false)
  @Column(name = "password_hash", nullable = false, length = 256)
  protected String pwHash;
  
  // 1:1 - a security user may be linked to (at most) one patient; admin has none
  @OneToOne(optional = true, fetch = FetchType.LAZY)
  @JoinColumn(name = "patient_id", referencedColumnName = "patient_id", nullable = true)
  protected Patient patient;
  
  // Owning side of the M:N with SecurityRole, through the user_has_role join table
  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "user_has_role",
      joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "user_id"),
      inverseJoinColumns = @JoinColumn(name = "role_id", referencedColumnName = "role_id"))
  protected Set<SecurityRole> roles = new HashSet<SecurityRole>();

  public SecurityUser() {
      super();
  }

  public int getId() {
      return id;
  }
  
  public void setId(int id) {
      this.id = id;
  }

  public String getUsername() {
      return username;
  }
  
  public void setUsername(String username) {
      this.username = username;
  }

  public String getPwHash() {
      return pwHash;
  }
  
  public void setPwHash(String pwHash) {
      this.pwHash = pwHash;
  }

  @JsonSerialize(using = SecurityRoleSerializer.class)
  public Set<SecurityRole> getRoles() {
      return roles;
  }
  
  public void setRoles(Set<SecurityRole> roles) {
      this.roles = roles;
  }

  public Patient getPatient() {
      return patient;
  }
  
  public void setPatient(Patient patient) {
      this.patient = patient;
  }

  // Principal
  @Override
  public String getName() {
      return getUsername();
  }

  @Override
  public int hashCode() {
      final int prime = 31;
      int result = super.hashCode();
      // Only include member variables that really contribute to an object's identity
      // i.e. if variables like version/updated/name/etc. change throughout an object's lifecycle,
      // they shouldn't be part of the hashCode calculation
      return prime * result + Objects.hash(getId());
  }

  @Override
  public boolean equals(Object obj) {
      if (this == obj) {
          return true;
      }
      if (obj == null) {
          return false;
      }
      if (obj instanceof SecurityUser otherSecurityUser) {
          // See comment (above) in hashCode():  Compare using only member variables that are
          // truly part of an object's identity
          return Objects.equals(this.getId(), otherSecurityUser.getId());
      }
      return false;
  }

  @Override
  public String toString() {
      StringBuilder builder = new StringBuilder();
      builder.append("SecurityUser [id = ").append(id).append(", username = ").append(username).append("]");
      return builder.toString();
  }
  
}
