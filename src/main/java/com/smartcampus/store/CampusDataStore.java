package com.smartcampus.store;

import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import com.smartcampus.model.errors.LinkedResourceNotFoundException;
import com.smartcampus.model.errors.RoomNotEmptyException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class CampusDataStore {

    private static final CampusDataStore INSTANCE = new CampusDataStore();

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final Map<String, Sensor> sensors = new ConcurrentHashMap<>();
    private final Map<String, List<SensorReading>> readings = new ConcurrentHashMap<>();

    private CampusDataStore() {
    }

    public static CampusDataStore getInstance() {
        return INSTANCE;
    }

    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms.values());
    }

    public Room getRoomById(String roomId) {
        return rooms.get(roomId);
    }

    public Room addRoom(Room room) {
        rooms.put(room.getId(), room);
        return room;
    }

    public boolean roomExists(String roomId) {
        return rooms.containsKey(roomId);
    }

    public boolean roomHasSensors(String roomId) {
    for (Sensor sensor : sensors.values()) {
        if (roomId.equals(sensor.getRoomId())) {
            return true;
        }
    }
    return false;
}

public void deleteRoom(String roomId) {
    Room room = getRoomById(roomId);

    if (room == null) {
        throw new javax.ws.rs.WebApplicationException(
                "Room not found: " + roomId,
                javax.ws.rs.core.Response.Status.NOT_FOUND
        );
    }

    if (roomHasSensors(roomId)) {
        throw new com.smartcampus.model.errors.RoomNotEmptyException(
                "Cannot delete room '" + roomId + "' because it still has sensors assigned."
        );
    }

    rooms.remove(roomId);
}

    public List<Sensor> getAllSensors() {
        return new ArrayList<>(sensors.values());
    }

    public List<Sensor> getSensorsByType(String type) {
        return sensors.values().stream()
                .filter(sensor -> sensor.getType() != null && sensor.getType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }

    public Sensor getSensorById(String sensorId) {
        return sensors.get(sensorId);
    }

    public Sensor addSensor(Sensor sensor) {
        if (!roomExists(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException("Cannot create sensor because room '" + sensor.getRoomId() + "' does not exist.");
        }

        sensors.put(sensor.getId(), sensor);
        Room room = rooms.get(sensor.getRoomId());
        room.getSensorIds().add(sensor.getId());
        return sensor;
    }

    public List<SensorReading> getReadingsForSensor(String sensorId) {
        readings.putIfAbsent(sensorId, new CopyOnWriteArrayList<>());
        return readings.get(sensorId);
    }

    public SensorReading addReading(String sensorId, SensorReading sensorReading) {
        readings.putIfAbsent(sensorId, new CopyOnWriteArrayList<>());
        readings.get(sensorId).add(sensorReading);

        Sensor sensor = sensors.get(sensorId);
        if (sensor != null) {
            sensor.setCurrentValue(sensorReading.getValue());
        }
        return sensorReading;
    }
}
