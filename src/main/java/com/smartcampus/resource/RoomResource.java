package com.smartcampus.resource;

import com.smartcampus.model.Room;
import com.smartcampus.store.CampusDataStore;

import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    private final CampusDataStore dataStore = CampusDataStore.getInstance();

    @GET
    public Response getAllRooms() {
        List<Room> rooms = dataStore.getAllRooms();
        return Response.ok(rooms).build();
    }

    @POST
    public Response createRoom(Room newRoom, @Context UriInfo uriInfo) {
        if (newRoom == null) {
            throw new javax.ws.rs.BadRequestException("Room body is required.");
        }

        if (newRoom.getId() == null || newRoom.getId().isBlank()) {
            newRoom.setId(UUID.randomUUID().toString());
        }

        if (newRoom.getName() == null || newRoom.getName().isBlank()) {
            throw new javax.ws.rs.BadRequestException("Room name is required.");
        }

        dataStore.addRoom(newRoom);
        URI location = uriInfo.getAbsolutePathBuilder().path(newRoom.getId()).build();
        return Response.created(location).entity(newRoom).build();
    }

    @GET
    @Path("/{roomId}")
    public Response getRoomById(@PathParam("roomId") String roomId) {
        Room room = dataStore.getRoomById(roomId);
        if (room == null) {
            throw new NotFoundException("Room not found: " + roomId);
        }
        return Response.ok(room).build();
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        if (!dataStore.roomExists(roomId)) {
            throw new NotFoundException("Room not found: " + roomId);
        }
        dataStore.deleteRoom(roomId);
        return Response.noContent().build();
    }
}
