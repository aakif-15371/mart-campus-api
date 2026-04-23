package com.smartcampus.resource;

import com.smartcampus.model.Sensor;
import com.smartcampus.store.CampusDataStore;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final CampusDataStore dataStore = CampusDataStore.getInstance();

    @POST
    public Response createSensor(Sensor newSensor, @Context UriInfo uriInfo) {
        if (newSensor == null) {
            throw new javax.ws.rs.BadRequestException("Sensor body is required.");
        }

        if (newSensor.getId() == null || newSensor.getId().isBlank()) {
            newSensor.setId(UUID.randomUUID().toString());
        }

        if (newSensor.getType() == null || newSensor.getType().isBlank()) {
            throw new javax.ws.rs.BadRequestException("Sensor type is required.");
        }

        if (newSensor.getStatus() == null || newSensor.getStatus().isBlank()) {
            newSensor.setStatus("ACTIVE");
        }

        if (newSensor.getRoomId() == null || newSensor.getRoomId().isBlank()) {
            throw new javax.ws.rs.BadRequestException("roomId is required.");
        }

        dataStore.addSensor(newSensor);
        URI location = uriInfo.getAbsolutePathBuilder().path(newSensor.getId()).build();
        return Response.created(location).entity(newSensor).build();
    }

    @GET
    public Response getAllSensors(@QueryParam("type") String type) {
        List<Sensor> result = (type == null || type.isBlank())
                ? dataStore.getAllSensors()
                : dataStore.getSensorsByType(type);
        return Response.ok(result).build();
    }

    @GET
    @Path("/{sensorId}")
    public Response getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = dataStore.getSensorById(sensorId);
        if (sensor == null) {
            throw new NotFoundException("Sensor not found: " + sensorId);
        }
        return Response.ok(sensor).build();
    }

    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource(@PathParam("sensorId") String sensorId) {
        if (dataStore.getSensorById(sensorId) == null) {
            throw new NotFoundException("Sensor not found: " + sensorId);
        }
        return new SensorReadingResource(sensorId);
    }
}
