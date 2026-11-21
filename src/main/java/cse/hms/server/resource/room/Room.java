/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.room;

import java.math.BigDecimal;

class Room {
    private final int roomNumber;
    private final BigDecimal defaultRate;
    private final BigDecimal rate;
    private final String rateChangeReason;
    private final boolean occupied;
    private final int id;

    Room(int roomNumber, BigDecimal defaultRate, BigDecimal rate,
            String rateChangeReason, boolean occupied, int id){
        this.roomNumber = roomNumber;
        this.defaultRate = defaultRate;
        this.rate = rate;
        this.rateChangeReason = rateChangeReason;
        this.occupied = occupied;
        this.id = id;
    }

    int getRoomNumber(){
        return roomNumber;
    }
    BigDecimal getDefaultRate(){
        return defaultRate;
    }
    BigDecimal getRate(){
        return rate;
    }
    String getRateChangeReason(){
        return rateChangeReason;
    }
    boolean isOccupied(){
        return occupied;
    }
    int getId(){
        return id;
    }
}
