/********************************************************************************************************
 * File:  TestDoctorProcedure.java
 * Course Materials CST 8277
 *
 * JUnit tests for the Doctor and Procedure REST resources (Part B of the group project).
 * They call the deployed application (Payara must be running) through the Jersey Client API.
 */
package acmehealth;

import static com.algonquincollege.cst8277.utility.MyConstants.APPLICATION_API_VERSION;
import static com.algonquincollege.cst8277.utility.MyConstants.APPLICATION_CONTEXT_ROOT;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_ADMIN_USER;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_ADMIN_USER_PASSWORD;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_USER;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_USER_PASSWORD;
import static com.algonquincollege.cst8277.utility.MyConstants.DOCTOR_RESOURCE_NAME;
import static com.algonquincollege.cst8277.utility.MyConstants.PROCEDURE_RESOURCE_NAME;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.collection.IsEmptyCollection.empty;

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

import com.algonquincollege.cst8277.entity.Doctor;
import com.algonquincollege.cst8277.entity.Procedure;

@TestMethodOrder(MethodOrderer.MethodName.class)
public class TestDoctorProcedure {
    private static final Class<?> _thisClaz = MethodHandles.lookup().lookupClass();
    private static final Logger logger = LogManager.getLogger(_thisClaz);

    static final String HTTP_SCHEMA = "http";
    static final String HOST = "localhost";
    static final int PORT = 8080;

    // Test fixture(s)
    static URI uri;
    static HttpAuthenticationFeature adminAuth;
    static HttpAuthenticationFeature userAuth;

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
    }

    protected WebTarget webTarget;

    @BeforeEach
    public void setUp() {
        Client client = ClientBuilder.newClient().register(MyObjectMapperProvider.class).register(new LoggingFeature());
        webTarget = client.target(uri);
    }

    // Helper: a fresh target, so the credentials registered by a helper do not leak into the test's own webTarget
    private WebTarget newTarget() {
        return ClientBuilder.newClient().register(MyObjectMapperProvider.class).target(uri);
    }

    // Helper: ADMIN creates a doctor and returns it (as sent back by the server)
    private Doctor createDoctor(String firstName, String lastName, String credential) {
        String json = "{\"firstName\":\"" + firstName + "\",\"lastName\":\"" + lastName
            + "\",\"credential\":\"" + credential + "\"}";
        Response response = newTarget()
            .register(adminAuth)
            .path(DOCTOR_RESOURCE_NAME)
            .request()
            .post(Entity.entity(json, MediaType.APPLICATION_JSON));
        assertThat(response.getStatus(), is(200));
        return response.readEntity(Doctor.class);
    }

    // Helper: ADMIN creates a procedure and returns it (as sent back by the server)
    private Procedure createProcedure(String code, String title, int minutes, int teleHealth) {
        String json = "{\"procedureCode\":\"" + code + "\",\"procedureTitle\":\"" + title
            + "\",\"durationMinutes\":" + minutes + ",\"teleHealth\":" + teleHealth + "}";
        Response response = newTarget()
            .register(adminAuth)
            .path(PROCEDURE_RESOURCE_NAME)
            .request()
            .post(Entity.entity(json, MediaType.APPLICATION_JSON));
        assertThat(response.getStatus(), is(200));
        return response.readEntity(Procedure.class);
    }

    // GET /doctor as ADMIN_ROLE returns 200 and a non-empty list
    @Test
    public void test01_get_all_doctors_with_adminrole() {
        Response response = newTarget()
            .register(adminAuth)
            .path(DOCTOR_RESOURCE_NAME)
            .request()
            .get();
        assertThat(response.getStatus(), is(200));
        List<Doctor> doctors = response.readEntity(new GenericType<List<Doctor>>(){});
        assertThat(doctors, is(not(empty())));
    }

    // POST /doctor as ADMIN_ROLE creates a doctor: the response has a generated id and the sent values
    @Test
    public void test02_create_doctor_with_adminrole() {
        Doctor doctor = createDoctor("Test", "Create", "MD");
        assertThat(doctor.getId(), is(greaterThan(0)));
        assertThat(doctor.getFirstName(), is("Test"));
        assertThat(doctor.getLastName(), is("Create"));
        assertThat(doctor.getCredential(), is("MD"));
    }

    // PUT /doctor/{id} as ADMIN_ROLE changes the stored values (checked by reading the doctor back)
    @Test
    public void test03_update_doctor_with_adminrole() {
        Doctor doctor = createDoctor("Test", "Update", "MD");
        String json = "{\"firstName\":\"Changed\",\"lastName\":\"Name\",\"credential\":\"DO\"}";
        Response putResponse = webTarget
            .register(adminAuth)
            .path(DOCTOR_RESOURCE_NAME + "/" + doctor.getId())
            .request()
            .put(Entity.entity(json, MediaType.APPLICATION_JSON));
        assertThat(putResponse.getStatus(), is(200));

        Response getResponse = webTarget
            .register(adminAuth)
            .path(DOCTOR_RESOURCE_NAME + "/" + doctor.getId())
            .request()
            .get();
        assertThat(getResponse.getStatus(), is(200));
        Doctor updated = getResponse.readEntity(Doctor.class);
        assertThat(updated.getFirstName(), is("Changed"));
        assertThat(updated.getLastName(), is("Name"));
        assertThat(updated.getCredential(), is("DO"));
    }

    // DELETE /doctor/{id} as ADMIN_ROLE returns 200, then GET of the same id returns 404
    @Test
    public void test04_delete_doctor_then_get_returns_404() {
        Doctor doctor = createDoctor("Test", "Delete", "MD");
        Response deleteResponse = webTarget
            .register(adminAuth)
            .path(DOCTOR_RESOURCE_NAME + "/" + doctor.getId())
            .request()
            .delete();
        assertThat(deleteResponse.getStatus(), is(200));

        Response getResponse = webTarget
            .register(adminAuth)
            .path(DOCTOR_RESOURCE_NAME + "/" + doctor.getId())
            .request()
            .get();
        assertThat(getResponse.getStatus(), is(404));
    }

    // POST, PUT then DELETE of a procedure as ADMIN_ROLE (full CRUD cycle)
    @Test
    public void test05_procedure_crud_with_adminrole() {
        Procedure procedure = createProcedure("TST01", "Test Procedure", 30, 1);
        assertThat(procedure.getId(), is(greaterThan(0)));
        assertThat(procedure.getProcedureTitle(), is("Test Procedure"));
        assertThat(procedure.getDurationMinutes(), is(30));

        String json = "{\"procedureCode\":\"TST01\",\"procedureTitle\":\"Test Procedure Updated\","
            + "\"durationMinutes\":45,\"teleHealth\":0}";
        Response putResponse = webTarget
            .register(adminAuth)
            .path(PROCEDURE_RESOURCE_NAME + "/" + procedure.getId())
            .request()
            .put(Entity.entity(json, MediaType.APPLICATION_JSON));
        assertThat(putResponse.getStatus(), is(200));
        Procedure updated = putResponse.readEntity(Procedure.class);
        assertThat(updated.getProcedureTitle(), is("Test Procedure Updated"));
        assertThat(updated.getDurationMinutes(), is(45));

        Response deleteResponse = webTarget
            .register(adminAuth)
            .path(PROCEDURE_RESOURCE_NAME + "/" + procedure.getId())
            .request()
            .delete();
        assertThat(deleteResponse.getStatus(), is(200));

        Response getResponse = webTarget
            .register(adminAuth)
            .path(PROCEDURE_RESOURCE_NAME + "/" + procedure.getId())
            .request()
            .get();
        assertThat(getResponse.getStatus(), is(404));
    }

    // GET /doctor and GET /procedure as USER_ROLE are allowed (200)
    @Test
    public void test06_get_doctors_and_procedures_with_userrole() {
        Response doctorsResponse = webTarget
            .register(userAuth)
            .path(DOCTOR_RESOURCE_NAME)
            .request()
            .get();
        assertThat(doctorsResponse.getStatus(), is(200));

        Response proceduresResponse = webTarget
            .register(userAuth)
            .path(PROCEDURE_RESOURCE_NAME)
            .request()
            .get();
        assertThat(proceduresResponse.getStatus(), is(200));
    }

    // POST, PUT and DELETE of a doctor as USER_ROLE are forbidden (403)
    @Test
    public void test07_change_doctor_with_userrole_is_forbidden() {
        Doctor doctor = createDoctor("Test", "Forbidden", "MD");
        String json = "{\"firstName\":\"Blocked\",\"lastName\":\"User\",\"credential\":\"MD\"}";

        Response postResponse = webTarget
            .register(userAuth)
            .path(DOCTOR_RESOURCE_NAME)
            .request()
            .post(Entity.entity(json, MediaType.APPLICATION_JSON));
        assertThat(postResponse.getStatus(), is(403));

        Response putResponse = webTarget
            .register(userAuth)
            .path(DOCTOR_RESOURCE_NAME + "/" + doctor.getId())
            .request()
            .put(Entity.entity(json, MediaType.APPLICATION_JSON));
        assertThat(putResponse.getStatus(), is(403));

        Response deleteResponse = webTarget
            .register(userAuth)
            .path(DOCTOR_RESOURCE_NAME + "/" + doctor.getId())
            .request()
            .delete();
        assertThat(deleteResponse.getStatus(), is(403));
    }

    // DELETE of a procedure as USER_ROLE is forbidden (403)
    @Test
    public void test08_delete_procedure_with_userrole_is_forbidden() {
        Response response = webTarget
            .register(userAuth)
            .path(PROCEDURE_RESOURCE_NAME + "/1")
            .request()
            .delete();
        assertThat(response.getStatus(), is(403));
    }

    // GET of ids that do not exist returns 404 for both resources
    @Test
    public void test09_get_unknown_doctor_and_procedure_return_404() {
        Response doctorResponse = webTarget
            .register(adminAuth)
            .path(DOCTOR_RESOURCE_NAME + "/999999")
            .request()
            .get();
        assertThat(doctorResponse.getStatus(), is(404));

        Response procedureResponse = webTarget
            .register(adminAuth)
            .path(PROCEDURE_RESOURCE_NAME + "/999999")
            .request()
            .get();
        assertThat(procedureResponse.getStatus(), is(404));
    }

}