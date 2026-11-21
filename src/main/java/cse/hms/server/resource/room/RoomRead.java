/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package cse.hms.server.resource.room;

import java.math.BigDecimal;

public record RoomRead(
    int roomNumber,
    BigDecimal defaultRate,
    BigDecimal rate,
    String rateChangeReason,
    boolean occupied,
    int id
) {}

