/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.room;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.util.ArrayList;
import java.util.List;

class RoomManager {
    private final RoomArrayList roomList = new RoomArrayList();
    private int nextId;

    RoomManager(int nextId){
        this.nextId = nextId;
    }

    int getNextId(){
        return nextId;
    }

    private ResultCode validate(RoomCreateRecord room){
        if(room == null){
            return ResultCode.INVALID_REQUEST;
        }
        if(room.defaultRate() == null || room.rate() == null){
            return ResultCode.INVALID_REQUEST;
        }
        if(room.roomNumber() <= 0 || room.defaultRate().signum() < 0 || room.rate().signum() < 0){
            return ResultCode.INVALID_RANGE;
        }
        if(room.rate().compareTo(room.defaultRate()) != 0
                && (room.rateChangeReason() == null || room.rateChangeReason().isBlank())){
            return ResultCode.INVALID_REQUEST;
        }
        return ResultCode.SUCCESS;
    }

    private Room makeRoom(RoomCreateRecord room, int id){
        return new Room(room.roomNumber(), room.defaultRate(), room.rate(),
                room.rateChangeReason(), room.occupied(), id);
    }

    private RoomRead makeRoomRead(Room room){
        return new RoomRead(room.getRoomNumber(), room.getDefaultRate(), room.getRate(),
                room.getRateChangeReason(), room.isOccupied(), room.getId());
    }

    private Room findRoomNumber(int roomNumber){
        for(Room room : roomList.getRoomList()){
            if(room.getRoomNumber() == roomNumber){
                return room;
            }
        }
        return null;
    }

    ResultCode createRoom(RoomCreateRecord room){
        ResultCode result = validate(room);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        if(findRoomNumber(room.roomNumber()) != null){
            return ResultCode.DUPLICATE;
        }
        int id = nextId;
        roomList.putRoom(makeRoom(room, id));
        nextId++;
        return ResultCode.SUCCESS;
    }

    ResultCode loadRoom(RoomRead room){
        if(room == null){
            return ResultCode.INVALID_REQUEST;
        }
        RoomCreateRecord values = new RoomCreateRecord(room.roomNumber(), room.defaultRate(),
                room.rate(), room.rateChangeReason(), room.occupied());
        ResultCode result = validate(values);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        if(room.id() < 0){
            return ResultCode.INVALID_RANGE;
        }
        if(roomList.getRoom(room.id()) != null || findRoomNumber(room.roomNumber()) != null){
            return ResultCode.DUPLICATE;
        }
        roomList.putRoom(makeRoom(values, room.id()));
        if(nextId <= room.id()){
            nextId = room.id() + 1;
        }
        return ResultCode.SUCCESS;
    }

    ResultRecord<RoomRead> readRoom(int id){
        Room room = roomList.getRoom(id);
        if(room == null){
            return new ResultRecord<>(ResultCode.NOT_FOUND);
        }
        return new ResultRecord<>(makeRoomRead(room));
    }

    ResultCode updateRoom(int id, RoomCreateRecord room){
        ResultCode result = validate(room);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        Room oldRoom = roomList.getRoom(id);
        if(oldRoom == null){
            return ResultCode.NOT_FOUND;
        }
        if(oldRoom.getDefaultRate().compareTo(room.defaultRate()) != 0
                && (room.rateChangeReason() == null || room.rateChangeReason().isBlank())){
            return ResultCode.INVALID_REQUEST;
        }
        Room otherRoom = findRoomNumber(room.roomNumber());
        if(otherRoom != null && otherRoom.getId() != id){
            return ResultCode.DUPLICATE;
        }
        roomList.putRoom(makeRoom(room, id));
        return ResultCode.SUCCESS;
    }

    ResultCode deleteRoom(int id){
        Room room = roomList.getRoom(id);
        if(room == null){
            return ResultCode.NOT_FOUND;
        }
        roomList.removeRoom(id);
        return ResultCode.SUCCESS;
    }

    ResultCode setOccupied(int id, boolean occupied){
        Room room = roomList.getRoom(id);
        if(room == null){
            return ResultCode.NOT_FOUND;
        }
        roomList.putRoom(new Room(room.getRoomNumber(), room.getDefaultRate(), room.getRate(),
                room.getRateChangeReason(), occupied, id));
        return ResultCode.SUCCESS;
    }

    ResultRecord<RoomRead> searchRoomNumber(int roomNumber){
        Room room = findRoomNumber(roomNumber);
        if(room == null){
            return new ResultRecord<>(ResultCode.NOT_FOUND);
        }
        return new ResultRecord<>(makeRoomRead(room));
    }

    ResultRecord<List<RoomRead>> availableRooms(){
        List<RoomRead> result = new ArrayList<>();
        for(Room room : roomList.getRoomList()){
            if(!room.isOccupied()){
                result.add(makeRoomRead(room));
            }
        }
        return new ResultRecord<>(result);
    }

    ResultRecord<List<RoomRead>> saveRooms(){
        List<RoomRead> result = new ArrayList<>();
        for(Room room : roomList.getRoomList()){
            result.add(makeRoomRead(room));
        }
        return new ResultRecord<>(result);
    }

    Class<RoomRead> type(){
        return RoomRead.class;
    }
}

