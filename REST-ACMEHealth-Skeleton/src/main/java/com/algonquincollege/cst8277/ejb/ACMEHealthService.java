/********************************************************************************************************
 * File:  ACMEHealthService.java Course Materials CST 8277
 *
 * @author Teddy Yap
 * @author Shariar (Shawn) Emami
 * 
 */
package com.algonquincollege.cst8277.ejb;

import static com.algonquincollege.cst8277.entity.Patient.ALL_PATIENTS_QUERY_NAME;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_KEY_SIZE;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_PROPERTY_ALGORITHM;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_PROPERTY_ITERATIONS;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_SALT_SIZE;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_USER_PASSWORD;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_USER_PREFIX;
import static com.algonquincollege.cst8277.utility.MyConstants.PARAM1;
import static com.algonquincollege.cst8277.utility.MyConstants.PROPERTY_ALGORITHM;
import static com.algonquincollege.cst8277.utility.MyConstants.PROPERTY_ITERATIONS;
import static com.algonquincollege.cst8277.utility.MyConstants.PROPERTY_KEY_SIZE;
import static com.algonquincollege.cst8277.utility.MyConstants.PROPERTY_SALT_SIZE;
import static com.algonquincollege.cst8277.utility.MyConstants.PU_NAME;
import static com.algonquincollege.cst8277.utility.MyConstants.USER_ROLE;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.ejb.Singleton;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.algonquincollege.cst8277.entity.Appointment;
import com.algonquincollege.cst8277.entity.Doctor;
import com.algonquincollege.cst8277.entity.Patient;
import com.algonquincollege.cst8277.entity.Procedure;
import com.algonquincollege.cst8277.entity.SecurityRole;
import com.algonquincollege.cst8277.entity.SecurityUser;
import com.algonquincollege.cst8277.entity.SupportGroup;

@SuppressWarnings("unused")

/**
 * Singleton EJB Bean - ACMEHealthService
 */
@Singleton
public class ACMEHealthService implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private static final Logger LOG = LogManager.getLogger();
    
    private static final String READ_ALL_INSURANCE_PLANS = "SELECT name FROM insurance_plan";
    //TODO ACMEHS01 - Add your query constants here.
    
    @PersistenceContext(name = PU_NAME)
    protected EntityManager em;
    
    @Inject
    protected Pbkdf2PasswordHash pbAndjPasswordHash;

    public List<Patient> getAllPatients() {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Patient> cq = cb.createQuery(Patient.class);
        cq.select(cq.from(Patient.class));
        return em.createQuery(cq).getResultList();
    }

    public Patient getPatientById(int id) {
        return em.find(Patient.class, id);
    }

    @Transactional
    public Patient persistPatient(Patient newPatient) {
        em.persist(newPatient);
        return newPatient;
    }

    @Transactional
    public void buildUserForNewPatient(Patient newPatient) {
        SecurityUser userForNewPatient = new SecurityUser();
        userForNewPatient.setUsername(
            DEFAULT_USER_PREFIX + "_" + newPatient.getFirstName() + "." + newPatient.getLastName());
        Map<String, String> pbAndjProperties = new HashMap<>();
        pbAndjProperties.put(PROPERTY_ALGORITHM, DEFAULT_PROPERTY_ALGORITHM);
        pbAndjProperties.put(PROPERTY_ITERATIONS, DEFAULT_PROPERTY_ITERATIONS);
        pbAndjProperties.put(PROPERTY_SALT_SIZE, DEFAULT_SALT_SIZE);
        pbAndjProperties.put(PROPERTY_KEY_SIZE, DEFAULT_KEY_SIZE);
        pbAndjPasswordHash.initialize(pbAndjProperties);
        String pwHash = pbAndjPasswordHash.generate(DEFAULT_USER_PASSWORD.toCharArray());
        userForNewPatient.setPwHash(pwHash);
        userForNewPatient.setPatient(newPatient);
        SecurityRole userRole = /* TODO ACMEHS02 - Use NamedQuery on SecurityRole to find USER_ROLE */ null;
        userForNewPatient.getRoles().add(userRole);
        userRole.getUsers().add(userForNewPatient);
        em.persist(userForNewPatient);
    }

    /**
     * To update a patient
     * 
     * @param id - id of entity to update
     * @param patientWithUpdates - entity with updated information
     * @return Entity with updated information
     */
    @Transactional
    public Patient updatePatientById(int id, Patient patientWithUpdates) {
    	Patient patientToBeUpdated = getPatientById(id);
        if (patientToBeUpdated != null) {
            em.refresh(patientToBeUpdated);
            em.merge(patientWithUpdates);
            em.flush();
        }
        return patientWithUpdates;
    }

    /**
     * To delete a patient by id
     * 
     * @param id - patient id to delete
     */
    @Transactional
    public Patient deletePatientById(int id) {
        Patient patient = getPatientById(id);
        if (patient != null) {
            em.refresh(patient);
            /* TODO ACMEHS03 - Use NamedQuery on SecurityRole to find this related Patient
               so that when we remove it, the relationship from SECURITY_USER table
               is not dangling*/
            TypedQuery<SecurityUser> findUser = null;
            SecurityUser sUser = null;
            em.remove(sUser);
            em.remove(patient);
        }
        return patient;
    }
    
	@SuppressWarnings("unchecked")
    public List<String> getAllInsurancePlans() {
		List<String> insurancePlans = new ArrayList<>();
		try {
			insurancePlans = (List<String>) em.createNativeQuery(READ_ALL_INSURANCE_PLANS).getResultList();
		}
		catch (Exception e) {
		}
		return insurancePlans;
    }

	//TODO ACMEHS04 - Add the rest of your CRUD methods here.
	
	
	
}