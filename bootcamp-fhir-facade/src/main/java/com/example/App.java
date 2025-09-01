package com.example;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;


public class App 
{
    public static void main( String[] args ) throws Exception
    {
        Server server = new Server(8081);

        FhirServlet fhirServlet = new FhirServlet();

        ServletContextHandler handler = new ServletContextHandler();
        handler.addServlet(new ServletHolder(fhirServlet), "/*");
        server.setHandler(handler);
        server.start();
        server.join();
    }
}
