/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.room;

import java.util.ArrayList;
import java.util.List;

class RoomArrayList {
    private final List<Room> rooms = new ArrayList<>();

    void putRoom(Room room){
        for(int i = 0; i < rooms.size(); i++){
            if(rooms.get(i).getId() == room.getId()){
                rooms.set(i, room);
                return;
            }
        }
        rooms.add(room);
    }

    void removeRoom(int id){
        rooms.removeIf(room -> room.getId() == id);
    }

    Room getRoom(int id){
        for(Room room : rooms){
            if(room.getId() == id){
                return room;
            }
        }
        return null;
    }

    List<Room> getRoomList(){
        return new ArrayList<>(rooms);
    }
}
