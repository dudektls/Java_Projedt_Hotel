/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.room;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.resource.ResourceInterface;
import java.util.List;

/**
 *
 * @author namgyumo
 * @since 2026. 10. 16.
 */
public class RoomAPI implements ResourceInterface<RoomCreateRecord, RoomRead, RoomRead>{
    private final RoomManager roomManager;

    public RoomAPI(int nextId){
        roomManager = new RoomManager(nextId);
    }

    public RoomAPI(){
        this(0);
    }

    public ResultCode create(RoomCreateRecord room){
        if(room == null){
            return ResultCode.INVALID_REQUEST;
        }
        return roomManager.createRoom(room);
    }

    public ResultCode load(RoomRead room){
        if(room == null){
            return ResultCode.INVALID_REQUEST;
        }
        return roomManager.loadRoom(room);
    }

    public ResultRecord<RoomRead> read(int id){
        return roomManager.readRoom(id);
    }

    public ResultCode update(int id, RoomCreateRecord room){
        if(room == null){
            return ResultCode.INVALID_REQUEST;
        }
        return roomManager.updateRoom(id, room);
    }

    public ResultCode delete(int id){
        return roomManager.deleteRoom(id);
    }

    public ResultCode setOccupied(int id, boolean occupied){
        return roomManager.setOccupied(id, occupied);
    }

    public ResultRecord<RoomRead> searchRoomNumber(int roomNumber){
        return roomManager.searchRoomNumber(roomNumber);
    }

    public ResultRecord<List<RoomRead>> availableRooms(){
        return roomManager.availableRooms();
    }

    public ResultRecord<List<RoomRead>> saves(){
        return roomManager.saveRooms();
    }

    public Class<RoomRead> type(){
        return RoomRead.class;
    }

    public int getNextId(){
        return roomManager.getNextId();
    }

}
