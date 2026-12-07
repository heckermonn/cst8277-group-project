/********************************************************************************************************
 * File:  TestAppointmentAndSecurity.java
 * Course Materials CST 8277
 *
 * @author Louis Tran
 *
 * JUnit tests for the security (authentication + roles) and the Appointment REST resource.
 *
 * Note:  the REST-ACMEHealth application must be deployed and running on the server first.
 *        Test data used:  patient 1 (linked to the 'cst8277' USER_ROLE user), patient 2 (not linked),
 *        procedures 1..3 and doctors 1..3 from acmehealth-data.sql.
 */
package acmehealth;

import static com.algonquincollege.cst8277.utility.MyConstants.APPLICATION_API_VERSION;
import static com.algonquincollege.cst8277.utility.MyConstants.APPLICATION_CONTEXT_ROOT;
import static com.algonquincollege.cst8277.utility.MyConstants.APPOINTMENT_RESOURCE_NAME;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_ADMIN_USER;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_ADMIN_USER_PASSWORD;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_USER;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_USER_PASSWORD;
import static org.hamcrest.CoreMatchers.everyItem;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.collection.IsCollectionWithSize.hasSize;

import java.lang.invoke.MethodHandles;
import java.net.URI;
import java.util.List;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;
import org.glassfish.jersey.logging.LoggingFeature;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import com.algonquincollege.cst8277.entity.Appointment;
import com.algonquincollege.cst8277.entity.Doctor;

@TestMethodOrder(MethodOrderer.MethodName.class) // the appointment lifecycle tests run in order (create -> update -> delete)
public class TestAppointmentAndSecurity {
    private static final Class<?> _thisClaz = MethodHandles.lookup().lookupClass();
    private static final Logger logger = LogManager.getLogger(_thisClaz);

    static final String HTTP_SCHEMA = "http";
    static final String HOST = "localhost";
    static final int PORT = 8080;

    // patient 1 belongs to the 'cst8277' user; patient 2 belongs to nobody
    static final int OWN_PATIENT_ID = 1;
    static final int OTHER_PATIENT_ID = 2;
    static final int PROCEDURE_1 = 1;
    static final int PROCEDURE_3 = 3;
    static final int MISSING_ID = 999;

    // Test fixture(s)
    static URI uri;
    static HttpAuthenticationFeature adminAuth;
    static HttpAuthenticationFeature userAuth;
    static HttpAuthenticationFeature badPasswordAuth;

    @BeforeAll
    public static void oneTimeSetUp() throws Exception {
        logger.debug("oneTimeSetUp");
        uri = UriBuilder
            .fromUri(APPLICATION_CONTEXT_ROOT + APPLICATION_API_VERSION)
            .scheme(HTTP_SCHEMA)
            .host(HOST)
            .port(PORT)
            .build();
        adminAuth = HttpAuthenticationFeature.basic(DEFAULT_ADMIN_USER, DEFAULT_ADMIN_USER_PASSWORD);
        userAuth = HttpAuthenticationFeature.basic(DEFAULT_USER, DEFAULT_USER_PASSWORD);
        badPasswordAuth = HttpAuthenticationFeature.basic(DEFAULT_ADMIN_USER, "wrong-password");

        // Remove appointments left over from an earlier, interrupted run so the tests can be re-run
        // without redeploying (the result is ignored: 404 just means there was nothing to clean up)
        Client client = ClientBuilder.newClient().register(MyObjectMapperProvider.class);
        WebTarget target = client.target(uri).register(adminAuth).path(APPOINTMENT_RESOURCE_NAME);
        target.path(appointmentPath(OWN_PATIENT_ID, PROCEDURE_1)).request().delete().close();
        target.path(appointmentPath(OTHER_PATIENT_ID, PROCEDURE_3)).request().delete().close();
        client.close();
    }

    protected WebTarget webTarget;
    @BeforeEach
    public void setUp() {
        Client client = ClientBuilder.newClient().register(MyObjectMapperProvider.class).register(new LoggingFeature());
        webTarget = client.target(uri);
    }

    /** @return "patient/{patientId}/procedure/{procedureId}" relative to the appointment resource */
    static String appointmentPath(int patientId, int procedureId) {
        return "patient/" + patientId + "/procedure/" + procedureId;
    }

    /** @return an appointment request body with the given values (no doctor) */
    static Appointment newAppointment(int year, String quarter, String status) {
        Appointment appointment = new Appointment();
        appointment.setYear(year);
        appointment.setQuarter(quarter);
        appointment.setAppointmentStatus(status);
        return appointment;
    }

    // ---------------------------------------------------------------------------------------------
    // Authentication
    // ---------------------------------------------------------------------------------------------

    /**
     * Negative: a request with no credentials is rejected with 401 (Unauthorized).
     */
    @Test
    public void test01_get_appointments_without_credentials_is_unauthorized() {
        Response response = webTarget
            .path(APPOINTMENT_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(401));
    }

    /**
     * Negative: a known username with the wrong password is rejected with 401, i.e. the custom
     * identity store really checks the PBKDF2 password hash stored in the database.
     */
    @Test
    public void test02_get_appointments_with_wrong_password_is_unauthorized() {
        Response response = webTarget
            .register(badPasswordAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(401));
    }

    // ---------------------------------------------------------------------------------------------
    // Create (Set Up Appointment)
    // ---------------------------------------------------------------------------------------------

    /**
     * ADMIN_ROLE can set up a new appointment relating patient 1 to procedure 1. The response holds the
     * composite key, the related patient and procedure, and no doctor yet.
     */
    @Test
    public void test03_add_appointment_with_adminrole() {
        Response response = webTarget
            .register(adminAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(OWN_PATIENT_ID, PROCEDURE_1))
            .request()
            .post(Entity.json(newAppointment(2026, "Q1", "SCH")));
        assertThat(response.getStatus(), is(200));
        Appointment appointment = response.readEntity(Appointment.class);
        assertThat(appointment.getId().getPatientId(), is(OWN_PATIENT_ID));
        assertThat(appointment.getId().getProcedureId(), is(PROCEDURE_1));
        assertThat(appointment.getPatient().getFirstName(), is("John"));
        assertThat(appointment.getProcedure(), is(notNullValue()));
        assertThat(appointment.getDoctor(), is(nullValue()));
        assertThat(appointment.getQuarter(), is("Q1"));
        assertThat(appointment.getAppointmentStatus(), is("SCH"));
    }

    /**
     * Negative: a patient can only have one appointment per procedure (composite key), so creating
     * the same appointment again returns 409 (Conflict).
     */
    @Test
    public void test04_add_duplicate_appointment_is_conflict() {
        Response response = webTarget
            .register(adminAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(OWN_PATIENT_ID, PROCEDURE_1))
            .request()
            .post(Entity.json(newAppointment(2026, "Q1", "SCH")));
        assertThat(response.getStatus(), is(409));
    }

    /**
     * ADMIN_ROLE can set up an appointment for patient 2 and procedure 3 with a doctor assigned
     * immediately (doctor 1 is passed in the request body by id).
     */
    @Test
    public void test05_add_appointment_with_doctor_with_adminrole() {
        Appointment request = newAppointment(2026, "Q2", "CNF");
        Doctor doctor = new Doctor();
        doctor.setId(1);
        request.setDoctor(doctor);
        Response response = webTarget
            .register(adminAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(OTHER_PATIENT_ID, PROCEDURE_3))
            .request()
            .post(Entity.json(request));
        assertThat(response.getStatus(), is(200));
        Appointment appointment = response.readEntity(Appointment.class);
        assertThat(appointment.getDoctor(), is(notNullValue()));
        assertThat(appointment.getDoctor().getId(), is(1));
        assertThat(appointment.getDoctor().getLastName(), is("Xavier"));
    }

    /**
     * Negative: only ADMIN_ROLE can associate a procedure to a patient, so a USER_ROLE user trying to
     * set up an appointment (even for their own patient) gets 403 (Forbidden).
     */
    @Test
    public void test06_add_appointment_with_userrole_is_forbidden() {
        Response response = webTarget
            .register(userAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(OWN_PATIENT_ID, PROCEDURE_3))
            .request()
            .post(Entity.json(newAppointment(2026, "Q1", "SCH")));
        assertThat(response.getStatus(), is(403));
    }

    /**
     * Negative: the quarter must be one of the values in the quarter table (Q1..Q4); anything else is
     * rejected with 400 (Bad Request) before it reaches the database.
     */
    @Test
    public void test07_add_appointment_with_invalid_quarter_is_bad_request() {
        Response response = webTarget
            .register(adminAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(OWN_PATIENT_ID, PROCEDURE_3))
            .request()
            .post(Entity.json(newAppointment(2026, "Q9", "SCH")));
        assertThat(response.getStatus(), is(400));
    }

    /**
     * Negative: the status must be one of the codes in the appointment_status table; an unknown code is
     * rejected with 400 (Bad Request).
     */
    @Test
    public void test08_add_appointment_with_invalid_status_is_bad_request() {
        Response response = webTarget
            .register(adminAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(OWN_PATIENT_ID, PROCEDURE_3))
            .request()
            .post(Entity.json(newAppointment(2026, "Q1", "BAD")));
        assertThat(response.getStatus(), is(400));
    }

    /**
     * Negative: an appointment cannot be set up for a patient that does not exist: 404 (Not Found).
     */
    @Test
    public void test09_add_appointment_for_missing_patient_is_not_found() {
        Response response = webTarget
            .register(adminAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(MISSING_ID, PROCEDURE_1))
            .request()
            .post(Entity.json(newAppointment(2026, "Q1", "SCH")));
        assertThat(response.getStatus(), is(404));
    }

    // ---------------------------------------------------------------------------------------------
    // Read
    // ---------------------------------------------------------------------------------------------

    /**
     * ADMIN_ROLE gets every appointment (at least the two created above), as JSON and not XML.
     */
    @Test
    public void test10_get_all_appointments_with_adminrole() {
        Response response = webTarget
            .register(adminAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
        assertThat(response.getMediaType(), is(not(MediaType.APPLICATION_XML_TYPE)));
        List<Appointment> appointments = response.readEntity(new GenericType<List<Appointment>>(){});
        assertThat(appointments, hasSize(greaterThanOrEqualTo(2)));
    }

    /**
     * A USER_ROLE user calling the same endpoint only gets their own appointments: every appointment
     * returned belongs to patient 1, so patient 2's appointment is not visible.
     */
    @Test
    public void test11_get_all_appointments_with_userrole_returns_only_own() {
        Response response = webTarget
            .register(userAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
        List<Appointment> appointments = response.readEntity(new GenericType<List<Appointment>>(){});
        assertThat(appointments, hasSize(1));
        assertThat(appointments, everyItem(hasProperty("patient", hasProperty("id", is(OWN_PATIENT_ID)))));
    }

    /**
     * A USER_ROLE user can read one of their own appointments by its composite key.
     */
    @Test
    public void test12_get_own_appointment_with_userrole() {
        Response response = webTarget
            .register(userAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(OWN_PATIENT_ID, PROCEDURE_1))
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
        Appointment appointment = response.readEntity(Appointment.class);
        assertThat(appointment.getPatient().getId(), is(OWN_PATIENT_ID));
    }

    /**
     * Negative: a USER_ROLE user cannot read the appointments of a patient that is not linked to their
     * SecurityUser: 403 (Forbidden).
     */
    @Test
    public void test13_get_other_patient_appointments_with_userrole_is_forbidden() {
        Response response = webTarget
            .register(userAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path("patient/" + OTHER_PATIENT_ID)
            .request()
            .get();
        assertThat(response.getStatus(), is(403));
    }

    // ---------------------------------------------------------------------------------------------
    // Update (Assign Doctor, Set Appointment Status)
    // ---------------------------------------------------------------------------------------------

    /**
     * ADMIN_ROLE can assign doctor 2 to the appointment created in test03.
     */
    @Test
    public void test14_assign_doctor_with_adminrole() {
        Response response = webTarget
            .register(adminAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(OWN_PATIENT_ID, PROCEDURE_1))
            .path("doctor/2")
            .request()
            .put(Entity.json(""));
        assertThat(response.getStatus(), is(200));
        Appointment appointment = response.readEntity(Appointment.class);
        assertThat(appointment.getDoctor().getId(), is(2));
        assertThat(appointment.getDoctor().getLastName(), is("Strange"));
    }

    /**
     * Negative: a doctor that does not exist cannot be assigned: 404 (Not Found).
     */
    @Test
    public void test15_assign_missing_doctor_is_not_found() {
        Response response = webTarget
            .register(adminAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(OWN_PATIENT_ID, PROCEDURE_1))
            .path("doctor/" + MISSING_ID)
            .request()
            .put(Entity.json(""));
        assertThat(response.getStatus(), is(404));
    }

    /**
     * ADMIN_ROLE can set the appointment status to completed (CMP). The update is persisted, so the
     * entity version goes up (optimistic locking via @Version).
     */
    @Test
    public void test16_set_appointment_status_with_adminrole() {
        Response response = webTarget
            .register(adminAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(OWN_PATIENT_ID, PROCEDURE_1))
            .request()
            .put(Entity.json(newAppointment(2026, "Q1", "CMP")));
        assertThat(response.getStatus(), is(200));
        Appointment appointment = response.readEntity(Appointment.class);
        assertThat(appointment.getAppointmentStatus(), is("CMP"));
        assertThat(appointment.getVersion(), is(greaterThan(1)));
    }

    // ---------------------------------------------------------------------------------------------
    // Delete
    // ---------------------------------------------------------------------------------------------

    /**
     * Negative: only ADMIN_ROLE can delete any entity, so a USER_ROLE user deleting even their own
     * appointment gets 403 (Forbidden).
     */
    @Test
    public void test17_delete_appointment_with_userrole_is_forbidden() {
        Response response = webTarget
            .register(userAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(OWN_PATIENT_ID, PROCEDURE_1))
            .request()
            .delete();
        assertThat(response.getStatus(), is(403));
    }

    /**
     * ADMIN_ROLE can delete the appointment created in test05; reading it afterwards returns 404.
     */
    @Test
    public void test18_delete_appointment_with_adminrole() {
        Response response = webTarget
            .register(adminAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(OTHER_PATIENT_ID, PROCEDURE_3))
            .request()
            .delete();
        assertThat(response.getStatus(), is(200));

        Response afterDelete = webTarget
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(OTHER_PATIENT_ID, PROCEDURE_3))
            .request()
            .get();
        assertThat(afterDelete.getStatus(), is(404));
    }

    /**
     * Clean-up as a test: ADMIN_ROLE deletes the appointment created in test03, leaving the database
     * as it was before the test run.
     */
    @Test
    public void test19_delete_remaining_appointment_with_adminrole() {
        Response response = webTarget
            .register(adminAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path(appointmentPath(OWN_PATIENT_ID, PROCEDURE_1))
            .request()
            .delete();
        assertThat(response.getStatus(), is(200));
    }

    // ---------------------------------------------------------------------------------------------
    // Lookups
    // ---------------------------------------------------------------------------------------------

    /**
     * Any logged-in user can read the valid quarters (used by the front-end dropdown): Q1..Q4 in order.
     */
    @Test
    public void test20_get_quarters_with_userrole() {
        Response response = webTarget
            .register(userAuth)
            .path(APPOINTMENT_RESOURCE_NAME)
            .path("quarter")
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
        List<String> quarters = response.readEntity(new GenericType<List<String>>(){});
        assertThat(quarters, contains("Q1", "Q2", "Q3", "Q4"));
    }
}
