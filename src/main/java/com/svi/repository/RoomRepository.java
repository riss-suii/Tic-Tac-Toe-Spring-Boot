package com.svi.repository;

import com.svi.model.Room;
import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    Optional<Room> findByKey(String key);

    List<Room> findAll();

    void save(Room room);

    boolean delete(String key);
}
