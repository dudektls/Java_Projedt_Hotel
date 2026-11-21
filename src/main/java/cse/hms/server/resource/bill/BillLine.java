/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package cse.hms.server.resource.bills;

import java.math.BigDecimal;

public record BillLine(String description, BigDecimal unitPrice, int quantity){
    public BigDecimal amount(){
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}

