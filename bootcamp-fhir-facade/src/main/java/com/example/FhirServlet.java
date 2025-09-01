package com.example;


import java.sql.Connection;
import java.sql.DriverManager;

import ca.uhn.fhir.rest.server.RestfulServer;
import ca.uhn.fhir.rest.server.interceptor.ResponseHighlighterInterceptor;
import jakarta.servlet.ServletException;


public class FhirServlet extends RestfulServer {
    @Override
    protected void initialize() throws ServletException {
        setFhirContext(getFhirContext());
        String jdbUrl = "jdbc:postgresql://localhost:5432/postgres";
        String username = "postgres";
        String password = "postgres";

        try {
            Class.forName("org.postgresql.Driver");
            Connection connection = DriverManager.getConnection(jdbUrl, username, password);
            registerProvider(new PatientResourceProvider(connection));
            registerProvider(new ObservationProvider(connection));
            registerInterceptor(new ResponseHighlighterInterceptor());
        } catch (Exception e) {
            throw new ServletException(e);
        }
        

        // Connect to the database
    } 
}
