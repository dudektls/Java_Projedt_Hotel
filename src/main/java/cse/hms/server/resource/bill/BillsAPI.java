/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.bills;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import cse.hms.server.resource.ResourceInterface;
import java.util.List;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 10.
 */
public class BillsAPI implements ResourceInterface<BillCreateRecord, BillRead, BillRead> {
    private final BillsManager billsManager;

    public BillsAPI(int nextId){
        billsManager = new BillsManager(nextId);
    }

    public BillsAPI(){
        this(0);
    }

    public ResultCode create(BillCreateRecord bill){
        if(bill == null){
            return ResultCode.INVALID_REQUEST;
        }
        return billsManager.create(bill);
    }

    public ResultCode load(BillRead bill){
        if(bill == null){
            return ResultCode.INVALID_REQUEST;
        }
        return billsManager.load(bill);
    }

    public ResultRecord<BillRead> read(int id){
        return billsManager.read(id);
    }

    public ResultCode update(int id, BillCreateRecord bill){
        if(bill == null){
            return ResultCode.INVALID_REQUEST;
        }
        return billsManager.update(id, bill);
    }

    public ResultCode delete(int id){
        return billsManager.delete(id);
    }

    public ResultRecord<List<BillRead>> searchByReservationId(int reservationId){
        return billsManager.searchByReservationId(reservationId);
    }

    public ResultRecord<List<BillRead>> searchByRoomId(int roomId){
        return billsManager.searchByRoomId(roomId);
    }

    public ResultRecord<List<BillRead>> saves(){
        return billsManager.saves();
    }

    public Class<BillRead> type(){
        return billsManager.type();
    }

    public int getNextId(){
        return billsManager.getNextId();
    }
}
