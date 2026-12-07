/********************************************************************************************************
 * File:  MyConstants.java
 * Course Materials CST 8277
 * 
 * @author Mike Norman
 * @author Teddy Yap
 * 
 */
package com.algonquincollege.cst8277.utility;

import static jakarta.faces.application.ProjectStage.Development;
/**
 * <p>
 * This class holds various constants used by this App's artifacts (Resources, Servlets, etc.)
 * <p>
 * The key idea here is that often an annotation contains String-based parameters that <b><u>must be an exact match</u></b> <br/>
 * to a string used elsewhere. Use of this type of 'Contants' Interface class prevents errors such as:
<blockquote><pre>
{@literal @}GET
{@literal @}Path("{<b><u>emailID</u></b>}/project")  //accidently capitalized <b><u>ID</u></b>, instead of camel-case <b><u>Id</u></b>
public List<Project> getProjects({@literal @}PathParam("<b><u>emailId</u></b>") String emailId) ...  // path parameter does not match Annotation
</pre></blockquote>
 *
 * @author mwnorman
 */
public interface MyConstants {
    
    // constants on interfaces are 'public static final' by default, but I leave it this way in case I move them to a class
    public static final String ADMIN_ROLE = "ADMIN_ROLE";
    public static final String USER_ROLE = "USER_ROLE";
    public static final String SLASH = "/";
    public static final String DEVELOPMENT_STAGE = Development.name();

    // REST constants
    public static final String APPLICATION_API_VERSION = "/api/v1";
    public static final String REST_APPLICATION_PATH = SLASH + "api" + SLASH + "v1";

    public static final String APPLICATION_CONTEXT_ROOT = SLASH + "REST-ACMEHealth-Skeleton";
    public static final String RESOURCE_PATH_ID_ELEMENT =  "id";
    public static final String RESOURCE_PATH_ID_PATH =  "/{" + RESOURCE_PATH_ID_ELEMENT + "}";
    public static final String CREDENTIAL_RESOURCE_NAME = "credential";
    public static final String PATIENT_RESOURCE_NAME =  "patient";
    public static final String INSURANCE_PLAN_RESOURCE_PATH = SLASH + "insuranceplan";
    
    //TODO MC01 - Add your own constants here.

    // Appointment resource constants
    public static final String APPOINTMENT_RESOURCE_NAME = "appointment";
    public static final String PATIENT_ID_ELEMENT = "patientId";
    public static final String PROCEDURE_ID_ELEMENT = "procedureId";
    public static final String DOCTOR_ID_ELEMENT = "doctorId";
    public static final String APPOINTMENT_BY_PATIENT_PATH = "/patient/{" + PATIENT_ID_ELEMENT + "}";
    public static final String APPOINTMENT_PATH = APPOINTMENT_BY_PATIENT_PATH + "/procedure/{" + PROCEDURE_ID_ELEMENT + "}";
    public static final String APPOINTMENT_DOCTOR_PATH = APPOINTMENT_PATH + "/doctor/{" + DOCTOR_ID_ELEMENT + "}";
    public static final String QUARTER_RESOURCE_PATH = SLASH + "quarter";
    public static final String APPOINTMENT_STATUS_RESOURCE_PATH = SLASH + "status";

    // Support group resource constants (Part C)
    public static final String SUPPORT_GROUP_RESOURCE_NAME = "supportgroup";
    public static final String SUPPORT_GROUP_ID_ELEMENT = "groupId";
    public static final String SUPPORT_GROUP_MEMBERSHIP_PATH =
        "/{" + SUPPORT_GROUP_ID_ELEMENT + "}/patient/{" + PATIENT_ID_ELEMENT + "}";

    // Doctor and Procedure resource constants (Part B)
    public static final String DOCTOR_RESOURCE_NAME = "doctor";
    public static final String PROCEDURE_RESOURCE_NAME = "procedure";
    public static final String DOCTOR_CREDENTIAL_PATH = SLASH + CREDENTIAL_RESOURCE_NAME;

    
    
    public static final String ACCESS_REQUIRES_AUTHENTICATION =
            "Access requires authentication";
    public static final String ACCESS_TO_THE_SPECIFIED_RESOURCE_HAS_BEEN_FORBIDDEN =
            "Access to the specified resource has been forbidden";
    
    // Eclipse MicroProfile Config - externalise configuration:  default in META-INF/microprofile-config.properties
    public static final String DEFAULT_ADMIN_USER_PROPNAME = "default-admin-user";
    public static final String DEFAULT_ADMIN_USER = "admin";
    public static final String DEFAULT_ADMIN_USER_PASSWORD_PROPNAME = "default-admin-user-password";
    public static final String DEFAULT_ADMIN_USER_PASSWORD = "admin";
    public static final String DEFAULT_USER = "cst8277";
    public static final String DEFAULT_USER_PASSWORD = "8277";
    public static final String DEFAULT_USER_PREFIX = "user";

    // The nickname of this hash algorithm is 'PBandJ' (Peanut-Butter-And-Jam, like the sandwich!)
    // I would like to use the constants from org.glassfish.soteria.identitystores.hash.Pbkdf2PasswordHashImpl
    // but they are not visible, so type in them all over again :-( Hope there are no typos!
    public static final String PROPERTY_ALGORITHM  = "Pbkdf2PasswordHash.Algorithm";
    public static final String DEFAULT_PROPERTY_ALGORITHM  = "PBKDF2WithHmacSHA256";
    public static final String PROPERTY_ITERATIONS = "Pbkdf2PasswordHash.Iterations";
    public static final String DEFAULT_PROPERTY_ITERATIONS = "2048";
    public static final String PROPERTY_SALT_SIZE = "Pbkdf2PasswordHash.SaltSizeBytes";
    public static final String DEFAULT_SALT_SIZE = "32";
    public static final String PROPERTY_KEY_SIZE = "Pbkdf2PasswordHash.KeySizeBytes";
    public static final String DEFAULT_KEY_SIZE = "32";

    // JPA constants
    public static final String PU_NAME = "acmehealth-PU";
    public static final String PARAM1 = "param1";

}