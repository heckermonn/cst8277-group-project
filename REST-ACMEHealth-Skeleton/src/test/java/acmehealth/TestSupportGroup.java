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
import static org.hamcrest.Matchers.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

// Support group tests. Standalone class (doesn't extend TestACMEHealthSystem, otherwise JUnit
// would re-run all of its tests too). Run the REST app on Payara first.
// Seed data: groups 1-2, patients 1-2. Group names get a per-run suffix and the join tests use the
// group created in test05, so the tests can be re-run without redeploying.
// Tests run in name order because test07 (join) has to happen before test08 (duplicate join).
@TestMethodOrder(MethodOrderer.MethodName.class)
public class TestSupportGroup {

    private static final String SG = SUPPORT_GROUP_RESOURCE_NAME;
    private static final String RUN = " " + System.currentTimeMillis(); // name is UNIQUE in the db
    private static final GenericType<Map<String, Object>> JSON_OBJECT = new GenericType<Map<String, Object>>() {};

    private static URI uri;
    private static HttpAuthenticationFeature adminAuth;
    private static HttpAuthenticationFeature userAuth;
    private static int createdGroupId; // set by test05, used by the join/update/delete tests

    // new client for every test: register() adds to the target's configuration, so a shared
    // target would end up sending the admin credentials in the user tests too
    private WebTarget webTarget;

    @BeforeAll
    public static void oneTimeSetUp() {
        uri = UriBuilder.fromUri(APPLICATION_CONTEXT_ROOT + APPLICATION_API_VERSION)
            .scheme("http").host("localhost").port(8080).build();
        adminAuth = HttpAuthenticationFeature.basic(DEFAULT_ADMIN_USER, DEFAULT_ADMIN_USER_PASSWORD);
        userAuth = HttpAuthenticationFeature.basic(DEFAULT_USER, DEFAULT_USER_PASSWORD);
    }

    @BeforeEach
    public void setUp() {
        webTarget = ClientBuilder.newClient().register(MyObjectMapperProvider.class).target(uri);
    }

    private static Map<String, Object> groupJson(String name, boolean chronic) {
        return Map.of("name", name, "description", "Test group", "chronicCare", chronic);
    }

    private String memberPath(int groupId, int patientId) {
        return groupId + "/patient/" + patientId;
    }

    // admin gets all support groups, seed data has 2 so expect at least 2
    @Test
    public void test01_get_all_support_groups_as_admin() {
        Response r = webTarget.register(adminAuth).path(SG).request().get();
        assertThat(r.getStatus(), is(200));
        List<Map<String, Object>> groups = r.readEntity(new GenericType<List<Map<String, Object>>>() {});
        assertThat(groups, hasSize(greaterThanOrEqualTo(2)));
    }

    // user role can list support groups too, expect 200
    @Test
    public void test02_get_all_support_groups_as_user() {
        Response r = webTarget.register(userAuth).path(SG).request().get();
        assertThat(r.getStatus(), is(200));
    }

    // json should have memberCount as a number and no patients list
    @Test
    public void test03_support_group_shows_member_count_not_patients() {
        Response r = webTarget.register(adminAuth).path(SG).path("1").request().get();
        assertThat(r.getStatus(), is(200));
        Map<String, Object> g = r.readEntity(JSON_OBJECT);
        assertThat(g.get("memberCount"), is(instanceOf(Number.class)));
        assertThat(g.containsKey("patients"), is(false));
    }

    // negative: id that doesn't exist should give 404
    @Test
    public void test04_get_support_group_not_found() {
        Response r = webTarget.register(adminAuth).path(SG).path("9999").request().get();
        assertThat(r.getStatus(), is(404));
    }

    // admin creates a support group, expect 201 and the same name back
    @Test
    public void test05_create_support_group_as_admin() {
        Response r = webTarget.register(adminAuth).path(SG).request()
            .post(Entity.entity(groupJson("Test Group Admin Create" + RUN, false), MediaType.APPLICATION_JSON));
        assertThat(r.getStatus(), is(201));
        Map<String, Object> g = r.readEntity(JSON_OBJECT);
        assertThat(g.get("name"), is("Test Group Admin Create" + RUN));
        assertThat(g.get("chronicCare"), is(false));
        createdGroupId = ((Number) g.get("id")).intValue();
    }

    // negative: user role creating a group should get 403
    @Test
    public void test06_create_support_group_as_user_forbidden() {
        Response r = webTarget.register(userAuth).path(SG).request()
            .post(Entity.entity(groupJson("Test Group User Create" + RUN, false), MediaType.APPLICATION_JSON));
        assertThat(r.getStatus(), is(403));
    }

    // admin adds patient 2 to the new group (join support group), expect 200 and memberCount of 1
    @Test
    public void test07_join_support_group_as_admin() {
        Response r = webTarget.register(adminAuth).path(SG).path(memberPath(createdGroupId, 2)).request()
            .post(Entity.entity("", MediaType.APPLICATION_JSON));
        assertThat(r.getStatus(), is(200));
        Map<String, Object> g = r.readEntity(JSON_OBJECT);
        assertThat(((Number) g.get("memberCount")).intValue(), is(1));
    }

    // negative: joining the same group again should give 409
    @Test
    public void test08_join_support_group_twice_conflict() {
        Response r = webTarget.register(adminAuth).path(SG).path(memberPath(createdGroupId, 2)).request()
            .post(Entity.entity("", MediaType.APPLICATION_JSON));
        assertThat(r.getStatus(), is(409));
    }

    // negative: user role adding a member should get 403
    @Test
    public void test09_join_support_group_as_user_forbidden() {
        Response r = webTarget.register(userAuth).path(SG).path(memberPath(2, 1)).request()
            .post(Entity.entity("", MediaType.APPLICATION_JSON));
        assertThat(r.getStatus(), is(403));
    }

    // negative: user role deleting a group should get 403
    @Test
    public void test10_delete_support_group_as_user_forbidden() {
        Response r = webTarget.register(userAuth).path(SG).path("1").request().delete();
        assertThat(r.getStatus(), is(403));
    }

    // admin creates a chronic care group then deletes it, expect 200, then 404 when fetched again
    @Test
    public void test11_create_then_delete_support_group_as_admin() {
        Response created = webTarget.register(adminAuth).path(SG).request()
            .post(Entity.entity(groupJson("Test Group To Delete" + RUN, true), MediaType.APPLICATION_JSON));
        assertThat(created.getStatus(), is(201));
        Map<String, Object> g = created.readEntity(JSON_OBJECT);
        assertThat(g.get("chronicCare"), is(true));
        String id = String.valueOf(((Number) g.get("id")).intValue());

        Response deleted = webTarget.register(adminAuth).path(SG).path(id).request().delete();
        assertThat(deleted.getStatus(), is(200));

        Response after = webTarget.register(adminAuth).path(SG).path(id).request().get();
        assertThat(after.getStatus(), is(404));
    }

    // the membership from test07 was saved to the db: a fresh GET still shows memberCount 1
    @Test
    public void test12_membership_is_persisted() {
        Map<String, Object> g = webTarget.register(adminAuth).path(SG).path("" + createdGroupId).request()
            .get(JSON_OBJECT);
        assertThat(((Number) g.get("memberCount")).intValue(), is(1));
    }

    // admin updates the description, expect 200 and the new description on a fresh GET
    @Test
    public void test13_update_support_group_as_admin() {
        Map<String, Object> body = Map.of("name", "Test Group Admin Create" + RUN,
            "description", "Updated by JUnit", "chronicCare", false);
        Response r = webTarget.register(adminAuth).path(SG).path("" + createdGroupId).request()
            .put(Entity.entity(body, MediaType.APPLICATION_JSON));
        assertThat(r.getStatus(), is(200));

        Map<String, Object> g = webTarget.register(adminAuth).path(SG).path("" + createdGroupId).request()
            .get(JSON_OBJECT);
        assertThat(g.get("description"), is("Updated by JUnit"));
    }

    // negative: creating a second group with an existing name should give 409
    @Test
    public void test14_create_duplicate_name_conflict() {
        Response r = webTarget.register(adminAuth).path(SG).request()
            .post(Entity.entity(groupJson("Test Group Admin Create" + RUN, false), MediaType.APPLICATION_JSON));
        assertThat(r.getStatus(), is(409));
    }

    // negative: a group without a description should give 400 (not a 500 from the NOT NULL column)
    @Test
    public void test15_create_without_description_bad_request() {
        Map<String, Object> body = Map.of("name", "Test Group No Description" + RUN, "chronicCare", false);
        Response r = webTarget.register(adminAuth).path(SG).request()
            .post(Entity.entity(body, MediaType.APPLICATION_JSON));
        assertThat(r.getStatus(), is(400));
    }

    // negative: joining with a patient that doesn't exist should give 404
    @Test
    public void test16_join_support_group_unknown_patient_not_found() {
        Response r = webTarget.register(adminAuth).path(SG).path(memberPath(createdGroupId, 9999)).request()
            .post(Entity.entity("", MediaType.APPLICATION_JSON));
        assertThat(r.getStatus(), is(404));
    }

    // admin deletes the group that still has a member (membership rows removed first), then 404
    @Test
    public void test17_delete_support_group_with_member_as_admin() {
        Response deleted = webTarget.register(adminAuth).path(SG).path("" + createdGroupId).request().delete();
        assertThat(deleted.getStatus(), is(200));

        Response after = webTarget.register(adminAuth).path(SG).path("" + createdGroupId).request().get();
        assertThat(after.getStatus(), is(404));
    }

    // negative: no credentials at all should give 401
    @Test
    public void test18_get_support_groups_without_credentials_unauthorized() {
        Response r = webTarget.path(SG).request().get();
        assertThat(r.getStatus(), is(401));
    }

    // cross-part: updating a patient (Part A) must not remove their support group memberships (Part C)
    @Test
    public void test19_update_patient_keeps_support_group_membership() {
        Response created = webTarget.register(adminAuth).path(SG).request()
            .post(Entity.entity(groupJson("Test Group Patient Update" + RUN, false), MediaType.APPLICATION_JSON));
        assertThat(created.getStatus(), is(201));
        String id = String.valueOf(((Number) created.readEntity(JSON_OBJECT).get("id")).intValue());
        Response joined = webTarget.register(adminAuth).path(SG).path(id + "/patient/1").request()
            .post(Entity.entity("", MediaType.APPLICATION_JSON));
        assertThat(joined.getStatus(), is(200));

        Map<String, Object> patient = webTarget.register(adminAuth).path("patient").path("1").request().get(JSON_OBJECT);
        Response updated = webTarget.register(adminAuth).path("patient").path("1").request()
            .put(Entity.entity(patient, MediaType.APPLICATION_JSON));
        assertThat(updated.getStatus(), is(200));

        Map<String, Object> g = webTarget.register(adminAuth).path(SG).path(id).request().get(JSON_OBJECT);
        assertThat(((Number) g.get("memberCount")).intValue(), is(1));
        webTarget.register(adminAuth).path(SG).path(id).request().delete().close();
    }
}
