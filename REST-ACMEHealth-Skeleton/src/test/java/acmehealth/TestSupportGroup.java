/********************************************************************************************************
 * File:  TestSupportGroup.java
 * Course Materials CST 8277
 *
 * @author Lu He
 */
package acmehealth;

import static com.algonquincollege.cst8277.utility.MyConstants.APPLICATION_API_VERSION;
import static com.algonquincollege.cst8277.utility.MyConstants.APPLICATION_CONTEXT_ROOT;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_ADMIN_USER;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_ADMIN_USER_PASSWORD;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_USER;
import static com.algonquincollege.cst8277.utility.MyConstants.DEFAULT_USER_PASSWORD;
import static com.algonquincollege.cst8277.utility.MyConstants.SUPPORT_GROUP_RESOURCE_NAME;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

import java.lang.invoke.MethodHandles;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

import com.algonquincollege.cst8277.entity.SupportGroup;

/**
 * Support group tests: roles, full CRUD lifecycle, Join Support Group (membership) and the member count JSON.
 * The lifecycle tests run in order (create -> update -> join -> delete) and share the created group's id.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
public class TestSupportGroup {
    private static final Class<?> _thisClaz = MethodHandles.lookup().lookupClass();
    private static final Logger logger = LogManager.getLogger(_thisClaz);

    static final String HTTP_SCHEMA = "http";
    static final String HOST = "localhost";
    static final int PORT = 8080;

    // seed data: group 1 'Diabetes Management Circle' is chronic care; patient 1 exists
    static final int SEED_GROUP_ID = 1;
    static final String SEED_GROUP_NAME = "Diabetes Management Circle";
    static final int PATIENT_ID = 1;
    static final int MISSING_ID = 9999;

    // unique per run, so the tests can be re-run without redeploying (name is UNIQUE in the db)
    static final String TEST_GROUP_NAME = "JUnit Group " + System.currentTimeMillis();

    // Test fixture(s)
    static URI uri;
    static HttpAuthenticationFeature adminAuth;
    static HttpAuthenticationFeature userAuth;
    static int createdGroupId;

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

    private static Map<String, Object> group(String name, String description, boolean chronicCare) {
        Map<String, Object> group = new HashMap<>();
        group.put("name", name);
        group.put("description", description);
        group.put("chronicCare", chronicCare);
        return group;
    }

    private static final GenericType<Map<String, Object>> JSON_OBJECT = new GenericType<Map<String, Object>>() {};

    /** ADMIN_ROLE can list support groups: 200, at least the 2 seeded groups */
    @Test
    public void test01_get_all_support_groups_with_adminrole() {
        Response response = webTarget.register(adminAuth).path(SUPPORT_GROUP_RESOURCE_NAME).request().get();
        assertThat(response.getStatus(), is(200));
        List<Map<String, Object>> groups = response.readEntity(new GenericType<List<Map<String, Object>>>() {});
        assertThat(groups, hasSize(greaterThanOrEqualTo(2)));
    }

    /** "Any user can retrieve the list of support groups": USER_ROLE gets 200 too */
    @Test
    public void test02_get_all_support_groups_with_userrole() {
        Response response = webTarget.register(userAuth).path(SUPPORT_GROUP_RESOURCE_NAME).request().get();
        assertThat(response.getStatus(), is(200));
        assertThat(response.getMediaType().isCompatible(MediaType.APPLICATION_JSON_TYPE), is(true));
    }

    /** JSON shows the member count (a number), not the list of patient members */
    @Test
    public void test03_support_group_json_has_member_count_not_patients() {
        Response response = webTarget.register(adminAuth).path(SUPPORT_GROUP_RESOURCE_NAME).request().get();
        List<Map<String, Object>> groups = response.readEntity(new GenericType<List<Map<String, Object>>>() {});
        assertThat(groups, everyItem(hasKey("memberCount")));
        assertThat(groups, everyItem(not(hasKey("patients"))));
        assertThat(groups.get(0).get("memberCount"), is(instanceOf(Number.class)));
    }

    /** USER_ROLE can read one support group; seed group 1 is chronic care */
    @Test
    public void test04_get_support_group_by_id_with_userrole() {
        Response response = webTarget.register(userAuth).path(SUPPORT_GROUP_RESOURCE_NAME).path("" + SEED_GROUP_ID)
            .request().get();
        assertThat(response.getStatus(), is(200));
        Map<String, Object> group = response.readEntity(JSON_OBJECT);
        assertThat(group.get("name"), is(SEED_GROUP_NAME));
        assertThat(group.get("chronicCare"), is(true));
    }

    /** Negative: a support group id that does not exist gives 404 */
    @Test
    public void test05_get_support_group_not_found() {
        Response response = webTarget.register(adminAuth).path(SUPPORT_GROUP_RESOURCE_NAME).path("" + MISSING_ID)
            .request().get();
        assertThat(response.getStatus(), is(404));
    }

    /** Negative: USER_ROLE cannot create a support group (403) */
    @Test
    public void test06_create_support_group_with_userrole_is_forbidden() {
        Response response = webTarget.register(userAuth).path(SUPPORT_GROUP_RESOURCE_NAME).request()
            .post(Entity.json(group(TEST_GROUP_NAME + " (user)", "Should not be created", false)));
        assertThat(response.getStatus(), is(403));
    }

    /** Negative: a support group without a name is rejected with 400 (not a 500 from the db) */
    @Test
    public void test07_create_support_group_without_name_is_bad_request() {
        Map<String, Object> noName = group(null, "Missing name", false);
        Response response = webTarget.register(adminAuth).path(SUPPORT_GROUP_RESOURCE_NAME).request()
            .post(Entity.json(noName));
        assertThat(response.getStatus(), is(400));
    }

    /** ADMIN_ROLE creates a (non chronic care) support group: 201, new id, no members yet */
    @Test
    public void test08_create_support_group_with_adminrole() {
        Response response = webTarget.register(adminAuth).path(SUPPORT_GROUP_RESOURCE_NAME).request()
            .post(Entity.json(group(TEST_GROUP_NAME, "Created by JUnit", false)));
        assertThat(response.getStatus(), is(201));
        Map<String, Object> created = response.readEntity(JSON_OBJECT);
        createdGroupId = ((Number) created.get("id")).intValue();
        assertThat(createdGroupId, is(greaterThan(0)));
        assertThat(created.get("chronicCare"), is(false));
        assertThat(((Number) created.get("memberCount")).intValue(), is(0));
    }

    /** Negative: a second support group with the same name gives 409 Conflict */
    @Test
    public void test09_create_duplicate_support_group_is_conflict() {
        Response response = webTarget.register(adminAuth).path(SUPPORT_GROUP_RESOURCE_NAME).request()
            .post(Entity.json(group(TEST_GROUP_NAME, "Duplicate name", false)));
        assertThat(response.getStatus(), is(409));
    }

    /** ADMIN_ROLE updates the description and switches the group to chronic care; a fresh GET shows both */
    @Test
    public void test10_update_support_group_with_adminrole() {
        Response response = webTarget.register(adminAuth).path(SUPPORT_GROUP_RESOURCE_NAME).path("" + createdGroupId)
            .request().put(Entity.json(group(TEST_GROUP_NAME, "Updated by JUnit", true)));
        assertThat(response.getStatus(), is(200));

        Map<String, Object> reread = webTarget.register(adminAuth).path(SUPPORT_GROUP_RESOURCE_NAME)
            .path("" + createdGroupId).request().get(JSON_OBJECT);
        assertThat(reread.get("description"), is("Updated by JUnit"));
        assertThat(reread.get("chronicCare"), is(true));
    }

    /** Join Support Group: ADMIN_ROLE adds patient 1; the member count goes to 1 (also read back as an entity) */
    @Test
    public void test11_join_support_group_with_adminrole() {
        Response response = webTarget.register(adminAuth).path(SUPPORT_GROUP_RESOURCE_NAME)
            .path(createdGroupId + "/patient/" + PATIENT_ID).request().put(Entity.json(""));
        assertThat(response.getStatus(), is(200));
        SupportGroup joined = response.readEntity(SupportGroup.class);
        assertThat(joined.getId(), is(createdGroupId));
        assertThat(joined.getMemberCount(), is(1));

        // a fresh GET proves the membership row was written to support_group_membership
        Map<String, Object> reread = webTarget.register(adminAuth).path(SUPPORT_GROUP_RESOURCE_NAME)
            .path("" + createdGroupId).request().get(JSON_OBJECT);
        assertThat(((Number) reread.get("memberCount")).intValue(), is(1));
    }

    /** Negative: joining the same group twice gives 409 Conflict */
    @Test
    public void test12_join_support_group_twice_is_conflict() {
        Response response = webTarget.register(adminAuth).path(SUPPORT_GROUP_RESOURCE_NAME)
            .path(createdGroupId + "/patient/" + PATIENT_ID).request().put(Entity.json(""));
        assertThat(response.getStatus(), is(409));
    }

    /** Negative: joining with a patient that does not exist gives 404 */
    @Test
    public void test13_join_support_group_unknown_patient_not_found() {
        Response response = webTarget.register(adminAuth).path(SUPPORT_GROUP_RESOURCE_NAME)
            .path(createdGroupId + "/patient/" + MISSING_ID).request().put(Entity.json(""));
        assertThat(response.getStatus(), is(404));
    }

    /** Negative: USER_ROLE cannot add a member to a support group (403) */
    @Test
    public void test14_join_support_group_with_userrole_is_forbidden() {
        Response response = webTarget.register(userAuth).path(SUPPORT_GROUP_RESOURCE_NAME)
            .path(SEED_GROUP_ID + "/patient/" + PATIENT_ID).request().put(Entity.json(""));
        assertThat(response.getStatus(), is(403));
    }

    /** Negative: USER_ROLE cannot delete a support group (403) */
    @Test
    public void test15_delete_support_group_with_userrole_is_forbidden() {
        Response response = webTarget.register(userAuth).path(SUPPORT_GROUP_RESOURCE_NAME).path("" + SEED_GROUP_ID)
            .request().delete();
        assertThat(response.getStatus(), is(403));
    }

    /** ADMIN_ROLE deletes the group (it still has a member, so membership rows must be removed); then GET is 404 */
    @Test
    public void test16_delete_support_group_with_member_then_get_returns_404() {
        Response response = webTarget.register(adminAuth).path(SUPPORT_GROUP_RESOURCE_NAME).path("" + createdGroupId)
            .request().delete();
        assertThat(response.getStatus(), is(200));

        Response getAfterDelete = webTarget.register(adminAuth).path(SUPPORT_GROUP_RESOURCE_NAME)
            .path("" + createdGroupId).request().get();
        assertThat(getAfterDelete.getStatus(), is(404));
    }

    /** Negative: no credentials at all gives 401 */
    @Test
    public void test17_get_support_groups_without_credentials_is_unauthorized() {
        Response response = webTarget.path(SUPPORT_GROUP_RESOURCE_NAME).request().get();
        assertThat(response.getStatus(), is(401));
    }
}
