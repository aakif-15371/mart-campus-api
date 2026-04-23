package com.smartcampus.resource;

import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import com.smartcampus.model.errors.SensorUnavailableException;
import com.smartcampus.store.CampusDataStore;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final String sensorId;
    private final CampusDataStore dataStore = CampusDataStore.getInstance();

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    @GET
    public Response getAllReadings() {
        List<SensorReading> history = dataStore.getReadingsForSensor(sensorId);
        return Response.ok(history).build();
    }

    @POST
    public Response addReading(SensorReading newReading, @Context UriInfo uriInfo) {
        if (newReading == null) {
            throw new javax.ws.rs.BadRequestException("Reading body is required.");
        }

        Sensor sensor = dataStore.getSensorById(sensorId);
        if (sensor != null && sensor.getStatus() != null && sensor.getStatus().equalsIgnoreCase("MAINTENANCE")) {
            throw new SensorUnavailableException("Sensor '" + sensorId + "' is in MAINTENANCE mode and cannot accept new readings.");
        }

        if (newReading.getId() == null || newReading.getId().isBlank()) {
            newReading.setId(UUID.randomUUID().toString());
        }

        if (newReading.getTimestamp() == 0L) {
            newReading.setTimestamp(System.currentTimeMillis());
        }

        dataStore.addReading(sensorId, newReading);
        URI location = uriInfo.getAbsolutePathBuilder().path(newReading.getId()).build();
        return Response.created(location).entity(newReading).build();
    }
}
