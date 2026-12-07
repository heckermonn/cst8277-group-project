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
import jakarta.persistence.NoResultException;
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
import com.algonquincollege.cst8277.entity.ChronicCare;
import com.algonquincollege.cst8277.entity.Doctor;
import com.algonquincollege.cst8277.entity.NonChronicCare;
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
    private static final String READ_ALL_QUARTERS = "SELECT name FROM quarter";
    private static final String READ_ALL_APPOINTMENT_STATUSES = "SELECT status FROM appointment_status";
    private static final String UPDATE_SUPPORT_GROUP_CHRONIC_CARE = "UPDATE support_group SET chronic_care = ? WHERE group_id = ?";
    private static final String READ_ALL_CREDENTIALS = "SELECT name FROM credential";
    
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
        TypedQuery<SecurityRole> findRole = em.createNamedQuery(SecurityRole.SECURITY_ROLE_BY_NAME, SecurityRole.class);
        findRole.setParameter(PARAM1, USER_ROLE);
        SecurityRole userRole = findRole.getSingleResult();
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
            // Find the SecurityUser linked to this patient so the security_user row is not left dangling
            TypedQuery<SecurityUser> findUser = em.createNamedQuery(SecurityUser.SECURITY_USER_BY_PATIENT_ID, SecurityUser.class);
            findUser.setParameter(PARAM1, id);
            SecurityUser sUser = null;
            try {
                sUser = findUser.getSingleResult();
            } catch (NoResultException e) {
                LOG.debug("no SecurityUser linked to patient {}", id);
            }
            if (sUser != null) {
                em.remove(sUser);
            }
            // appointment.patient_id is a FK with no cascade on the DB, so remove the patient's appointments first
            for (Appointment appointment : getAppointmentsForPatient(id)) {
                em.remove(em.merge(appointment));
            }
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

    // ---------------------------------------------------------------------------------------------
    // Doctor and Procedure (Part B)
    // ---------------------------------------------------------------------------------------------

	@SuppressWarnings("unchecked")
	public List<String> getAllCredentials() {
		List<String> credentials = new ArrayList<>();
		try {
			credentials = (List<String>) em.createNativeQuery(READ_ALL_CREDENTIALS).getResultList();
		}
		catch (Exception e) {
		}
		return credentials;
	}

	// ----- Doctor -----

	public List<Doctor> getAllDoctors() {
		return em.createNamedQuery(Doctor.ALL_DOCTORS_QUERY, Doctor.class).getResultList();
	}

	public Doctor getDoctorById(int id) {
		return em.find(Doctor.class, id);
	}

	@Transactional
	public Doctor persistDoctor(Doctor newDoctor) {
		em.persist(newDoctor);
		return newDoctor;
	}

	/**
	 * To update a doctor
	 * 
	 * @param id - id of entity to update
	 * @param doctorWithUpdates - entity with updated information
	 * @return the updated doctor, or null if it does not exist
	 */
	@Transactional
	public Doctor updateDoctorById(int id, Doctor doctorWithUpdates) {
		Doctor doctor = getDoctorById(id);
		if (doctor == null) {
			return null;
		}
		doctor.setFirstName(doctorWithUpdates.getFirstName());
		doctor.setLastName(doctorWithUpdates.getLastName());
		doctor.setCredential(doctorWithUpdates.getCredential());
		em.flush();
		return doctor;
	}

	/**
	 * To delete a doctor by id
	 * 
	 * @param id - doctor id to delete
	 * @return the deleted doctor, or null if it does not exist
	 */
	@Transactional
	public Doctor deleteDoctorById(int id) {
		Doctor doctor = getDoctorById(id);
		if (doctor == null) {
			return null;
		}
		em.refresh(doctor);
		// appointment.doctor_id is a nullable FK: keep the appointments, but unlink them from this doctor first
		for (Appointment appointment : new ArrayList<>(doctor.getAppointments())) {
			appointment.setDoctor(null);
		}
		doctor.getAppointments().clear();
		em.flush();
		em.remove(doctor);
		return doctor;
	}

	// ----- Procedure -----

	public List<Procedure> getAllProcedures() {
		return em.createNamedQuery(Procedure.ALL_PROCEDURES_QUERY, Procedure.class).getResultList();
	}

	public Procedure getProcedureById(int id) {
		return em.find(Procedure.class, id);
	}

	@Transactional
	public Procedure persistProcedure(Procedure newProcedure) {
		em.persist(newProcedure);
		return newProcedure;
	}

	/**
	 * To update a procedure
	 * 
	 * @param id - id of entity to update
	 * @param procedureWithUpdates - entity with updated information
	 * @return the updated procedure, or null if it does not exist
	 */
	@Transactional
	public Procedure updateProcedureById(int id, Procedure procedureWithUpdates) {
		Procedure procedure = getProcedureById(id);
		if (procedure == null) {
			return null;
		}
		procedure.setProcedureCode(procedureWithUpdates.getProcedureCode());
		procedure.setProcedureTitle(procedureWithUpdates.getProcedureTitle());
		procedure.setDurationMinutes(procedureWithUpdates.getDurationMinutes());
		procedure.setTeleHealth(procedureWithUpdates.getTeleHealth());
		em.flush();
		return procedure;
	}

	/**
	 * To delete a procedure by id
	 * 
	 * @param id - procedure id to delete
	 * @return the deleted procedure, or null if it does not exist
	 */
	@Transactional
	public Procedure deleteProcedureById(int id) {
		Procedure procedure = getProcedureById(id);
		if (procedure == null) {
			return null;
		}
		em.refresh(procedure);
		// procedure_id is part of the appointment's key, so the appointments for this procedure must be removed first
		for (Appointment appointment : new ArrayList<>(procedure.getAppointments())) {
			appointment.getPatient().getAppointments().remove(appointment);
			if (appointment.getDoctor() != null) {
				appointment.getDoctor().getAppointments().remove(appointment);
			}
			em.remove(appointment);
		}
		procedure.getAppointments().clear();
		em.flush();
		em.remove(procedure);
		return procedure;
	}

    // ---------------------------------------------------------------------------------------------
    // Appointment
    // ---------------------------------------------------------------------------------------------

    /**
     * @return valid quarter names from the quarter lookup table (Q1..Q4)
     */
    @SuppressWarnings("unchecked")
    public List<String> getAllQuarters() {
        return (List<String>) em.createNativeQuery(READ_ALL_QUARTERS).getResultList();
    }

    /**
     * @return valid status codes from the appointment_status lookup table (SCH, CMP, ...)
     */
    @SuppressWarnings("unchecked")
    public List<String> getAllAppointmentStatuses() {
        return (List<String>) em.createNativeQuery(READ_ALL_APPOINTMENT_STATUSES).getResultList();
    }

    public List<Appointment> getAllAppointments() {
        return em.createNamedQuery(Appointment.ALL_APPOINTMENTS_QUERY_NAME, Appointment.class).getResultList();
    }

    public List<Appointment> getAppointmentsForPatient(int patientId) {
        TypedQuery<Appointment> query = em.createNamedQuery(Appointment.QUERY_APPOINTMENTS_BY_PATIENT, Appointment.class);
        query.setParameter(PARAM1, patientId);
        return query.getResultList();
    }

    /**
     * @return the appointment for this patient and procedure, or null if there is none
     */
    public Appointment getAppointment(int patientId, int procedureId) {
        TypedQuery<Appointment> query = em.createNamedQuery(Appointment.QUERY_SPECIFIC_APPOINTMENT, Appointment.class);
        query.setParameter(PARAM1, patientId);
        query.setParameter("param2", procedureId);
        try {
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    /**
     * Set up a new appointment relating a patient to a procedure (and optionally a doctor).
     *
     * @param newAppointment - holds year, quarter, appointmentStatus and optionally doctor (by id)
     * @return the persisted appointment, or null if the patient, procedure or doctor does not exist.
     *         Callers should check getAppointment() first: a duplicate key would fail on commit.
     */
    @Transactional
    public Appointment persistAppointment(int patientId, int procedureId, Appointment newAppointment) {
        Patient patient = em.find(Patient.class, patientId);
        Procedure procedure = em.find(Procedure.class, procedureId);
        if (patient == null || procedure == null) {
            return null;
        }
        Doctor doctor = null;
        if (newAppointment.getDoctor() != null) {
            doctor = em.find(Doctor.class, newAppointment.getDoctor().getId());
            if (doctor == null) {
                return null;
            }
        }
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setProcedure(procedure);
        appointment.setDoctor(doctor);
        appointment.setYear(newAppointment.getYear());
        appointment.setQuarter(newAppointment.getQuarter());
        appointment.setAppointmentStatus(newAppointment.getAppointmentStatus());
        em.persist(appointment);
        // keep both sides of the bi-directional relationships in sync
        patient.getAppointments().add(appointment);
        procedure.getAppointments().add(appointment);
        if (doctor != null) {
            doctor.getAppointments().add(appointment);
        }
        return appointment;
    }

    /**
     * Update the year, quarter and status of an existing appointment.
     *
     * @return the updated appointment, or null if it does not exist
     */
    @Transactional
    public Appointment updateAppointment(int patientId, int procedureId, Appointment appointmentWithUpdates) {
        // fetch-join query (not em.find) so patient/procedure/doctor are initialized for JSON after the transaction
        Appointment appointment = getAppointment(patientId, procedureId);
        if (appointment == null) {
            return null;
        }
        appointment.setYear(appointmentWithUpdates.getYear());
        appointment.setQuarter(appointmentWithUpdates.getQuarter());
        appointment.setAppointmentStatus(appointmentWithUpdates.getAppointmentStatus());
        em.flush();
        return appointment;
    }

    /**
     * Assign (or re-assign) a doctor to an existing appointment.
     *
     * @return the updated appointment, or null if the appointment or doctor does not exist
     */
    @Transactional
    public Appointment assignDoctorToAppointment(int patientId, int procedureId, int doctorId) {
        Appointment appointment = getAppointment(patientId, procedureId);
        Doctor doctor = em.find(Doctor.class, doctorId);
        if (appointment == null || doctor == null) {
            return null;
        }
        Doctor previousDoctor = appointment.getDoctor();
        if (previousDoctor != null) {
            previousDoctor.getAppointments().remove(appointment);
        }
        appointment.setDoctor(doctor);
        doctor.getAppointments().add(appointment);
        em.flush();
        return appointment;
    }

    /**
     * @return the deleted appointment, or null if it does not exist
     */
    @Transactional
    public Appointment deleteAppointment(int patientId, int procedureId) {
        Appointment appointment = getAppointment(patientId, procedureId);
        if (appointment == null) {
            return null;
        }
        Appointment managed = em.merge(appointment);
        managed.getPatient().getAppointments().remove(managed);
        managed.getProcedure().getAppointments().remove(managed);
        if (managed.getDoctor() != null) {
            managed.getDoctor().getAppointments().remove(managed);
        }
        em.remove(managed);
        return appointment;
    }

    // ---------------------------------------------------------------------------------------------
    // Support group (Part C)
    // ---------------------------------------------------------------------------------------------

    /**
     * @return all support groups; patients are fetch-joined so the member count can be written to JSON
     */
    public List<SupportGroup> getAllSupportGroups() {
        return em.createNamedQuery(SupportGroup.ALL_SUPPORT_GROUPS_QUERY, SupportGroup.class).getResultList();
    }

    /**
     * @return the support group (with its patients fetch-joined), or null if it does not exist
     */
    public SupportGroup getSupportGroupById(int id) {
        TypedQuery<SupportGroup> query = em.createNamedQuery(SupportGroup.SPECIFIC_SUPPORT_GROUP_QUERY, SupportGroup.class);
        query.setParameter(PARAM1, id);
        List<SupportGroup> result = query.getResultList();
        return result.isEmpty() ? null : result.get(0);
    }

    /**
     * @return the support group with this name, or null if there is none (name is UNIQUE in the db)
     */
    public SupportGroup getSupportGroupByName(String name) {
        TypedQuery<SupportGroup> query = em.createNamedQuery(SupportGroup.SUPPORT_GROUP_BY_NAME_QUERY, SupportGroup.class);
        query.setParameter(PARAM1, name);
        List<SupportGroup> result = query.getResultList();
        return result.isEmpty() ? null : result.get(0);
    }

    /**
     * Create a support group.  chronic_care is the SINGLE_TABLE discriminator column, so the subclass
     * (ChronicCare or NonChronicCare) is chosen from the chronicCare flag in the request.
     */
    @Transactional
    public SupportGroup persistSupportGroup(SupportGroup newGroup) {
        SupportGroup group = newGroup.getChronicCare() ? new ChronicCare() : new NonChronicCare();
        group.setName(newGroup.getName());
        group.setDescription(newGroup.getDescription());
        em.persist(group);
        return group;
    }

    /**
     * Update name, description and chronicCare of a support group.
     *
     * @return the updated support group, or null if it does not exist
     */
    @Transactional
    public SupportGroup updateSupportGroupById(int id, SupportGroup groupWithUpdates) {
        SupportGroup group = getSupportGroupById(id);
        if (group == null) {
            return null;
        }
        group.setName(groupWithUpdates.getName());
        group.setDescription(groupWithUpdates.getDescription());
        em.flush();
        if (group.getChronicCare() != groupWithUpdates.getChronicCare()) {
            // chronic_care is the discriminator (read-only through JPA), so changing it switches the subclass:
            // update the column with SQL, then reload the group as its new type
            em.createNativeQuery(UPDATE_SUPPORT_GROUP_CHRONIC_CARE)
                .setParameter(1, groupWithUpdates.getChronicCare())
                .setParameter(2, id)
                .executeUpdate();
            em.clear();
            group = getSupportGroupById(id);
        }
        return group;
    }

    /**
     * Join support group: add a patient to a support group.
     * Patient owns the support_group_membership join table, so the group is added to the patient's set
     * (adding the patient to group.getPatients() alone would not write anything to the db).
     *
     * @return the support group, or null if the group or the patient does not exist
     */
    @Transactional
    public SupportGroup addPatientToSupportGroup(int groupId, int patientId) {
        SupportGroup group = getSupportGroupById(groupId);
        Patient patient = em.find(Patient.class, patientId);
        if (group == null || patient == null) {
            return null;
        }
        patient.getSupportGroups().add(group);
        group.getPatients().add(patient);
        return group;
    }

    /**
     * Delete a support group.  Its membership rows are removed first through the owning side (Patient),
     * otherwise the support_group_membership foreign key would block the delete.
     *
     * @return the deleted support group, or null if it does not exist
     */
    @Transactional
    public SupportGroup deleteSupportGroupById(int id) {
        SupportGroup group = getSupportGroupById(id);
        if (group != null) {
            for (Patient patient : group.getPatients()) {
                patient.getSupportGroups().remove(group);
            }
            em.remove(group);
        }
        return group;
    }
	
}