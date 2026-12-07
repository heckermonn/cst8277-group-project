/********************************************************************************************************
 * File:  PatientMemberCountSerializer.java
 * Course Materials CST 8277
 *
 * @author Lu He
 */
package com.algonquincollege.cst8277.rest.serializer;

import java.io.IOException;
import java.io.Serializable;
import java.util.Set;

import com.algonquincollege.cst8277.entity.Patient;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

/**
 * Custom serializer for SupportGroup.patients: writes how many patients are in the group
 * (the member count) instead of the full list of patients.
 */
public class PatientMemberCountSerializer extends StdSerializer<Set<Patient>> implements Serializable {
    private static final long serialVersionUID = 1L;

    public PatientMemberCountSerializer() {
        this(null);
    }

    public PatientMemberCountSerializer(Class<Set<Patient>> t) {
        super(t);
    }

    @Override
    public void serialize(Set<Patient> patients, JsonGenerator generator, SerializerProvider provider)
        throws IOException {
        generator.writeNumber(patients == null ? 0 : patients.size());
    }
}
