package com.example;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.Observation;

import ca.uhn.fhir.rest.annotation.IdParam;
import ca.uhn.fhir.rest.annotation.Read;
import ca.uhn.fhir.rest.annotation.Search;
import ca.uhn.fhir.rest.server.IResourceProvider;
import ca.uhn.fhir.rest.server.exceptions.ResourceNotFoundException;

public class ObservationProvider implements IResourceProvider {
    private Connection connection;
    
    @Override
    public Class<? extends IBaseResource> getResourceType() {
        return Observation.class;
    }

    public ObservationProvider(Connection conn) {
        this.connection = conn;
    }

    private Observation convertBloodPressureToObservation(ResultSet result) throws SQLException {
        Observation observation = new Observation();
        observation.setId(result.getString("id") + "-bloodpressure");
        observation.setStatus(Observation.ObservationStatus.FINAL);
        observation.getCode().setText("Blood pressure panel with all children optional");
        observation.getCode().addCoding().setCode("85354-9").setDisplay("Blood pressure panel with all children optional");
        Observation.ObservationComponentComponent systolicComponent
        = new Observation.ObservationComponentComponent()
            .setCode(new org.hl7.fhir.r4.model.CodeableConcept()
                .addCoding(new org.hl7.fhir.r4.model.Coding()
                    .setCode("8480-6")
                    .setDisplay("Systolic blood pressure")
                    .setSystem("http://loinc.org")))
            .setValue(new org.hl7.fhir.r4.model.Quantity()
            .setValue(result.getDouble("systolic"))
            .setUnit("mmHg"));
        Observation.ObservationComponentComponent diastolicComponent
        = new Observation.ObservationComponentComponent()
            .setCode(new org.hl7.fhir.r4.model.CodeableConcept()
                .addCoding(new org.hl7.fhir.r4.model.Coding()
                    .setCode("8462-4")
                    .setDisplay("Diastolic blood pressure")
                    .setSystem("http://loinc.org")))
            .setValue(new org.hl7.fhir.r4.model.Quantity()
            .setValue(result.getDouble("diastolic"))
            .setUnit("mmHg"));
        observation.addComponent(systolicComponent);
        observation.addComponent(diastolicComponent);

        observation.getSubject().setReference("Patient/" + result.getString("patient_id"));

        return observation;
    }

    private Observation convertHeartRateToObservation(ResultSet result) throws SQLException {
        Observation observation = new Observation();
        observation.setId(result.getString("id") + "-heartrate");
        observation.setStatus(Observation.ObservationStatus.FINAL);
        observation.getCode().setText("Heart Rate")
            .addCoding().setCode("8867-4").setSystem("http://loinc.org").setDisplay("Heart rate");
        observation.getCode().addCoding().setCode("").setDisplay("Heart rate panel with all children optional");
        observation.setValue(new org.hl7.fhir.r4.model.Quantity()
            .setValue(result.getInt("rate"))
            .setUnit("/min"));

        observation.getSubject().setReference("Patient/" + result.getString("patient_id"));

        return observation;
    }

    @Search
    public List<Observation> getAllObservations() throws SQLException {
        Statement bloodPresuresStatement = connection.createStatement();
        Statement heartRateStatement = connection.createStatement();

        ResultSet bloodPressureResults = bloodPresuresStatement.executeQuery("SELECT * FROM blood_pressure;");
        ResultSet heartRateResults = heartRateStatement.executeQuery("SELECT * FROM heart_rate;");

        List<Observation> observations = new ArrayList<Observation>();
        while(bloodPressureResults.next()) {
            Observation bloodPressureResource = convertBloodPressureToObservation(bloodPressureResults);
            observations.add(bloodPressureResource);
        }

        while(heartRateResults.next()) {
            Observation heartRateResource = convertHeartRateToObservation(heartRateResults);
            observations.add(heartRateResource);
        }
        return observations;
    }

    @Read
    public Observation getObservation(@IdParam IdType id) throws SQLException {
        String[] parts = id.getIdPart().split("-");
        String prefix = parts[0];
        String suffix = parts[1];

        if (suffix.equals("bloodpressure")) {
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery("SELECT * FROM blood_pressure WHERE id = " + prefix + ";");
            if (result.next()) {
                return convertBloodPressureToObservation(result);
            }
        } else if (suffix.equals("heartrate")) {
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery("SELECT * FROM heart_rate WHERE id = " + prefix + ";");
            if (result.next()) {
                return convertHeartRateToObservation(result);
            }
        } 
        throw new ResourceNotFoundException(id);
    }
}
