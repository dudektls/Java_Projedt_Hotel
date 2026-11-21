/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package cse.hms.server.resource.food;

import java.math.BigDecimal;

public record FoodCreateRecord(String name, String mealType, BigDecimal defaultPrice,
        BigDecimal price, String priceChangeReason, boolean available) {}

