/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.food;

import java.math.BigDecimal;

class Food {
    private final String name;
    private final String mealType;
    private final BigDecimal defaultPrice;
    private final BigDecimal price;
    private final String priceChangeReason;
    private final boolean available;
    private final int id;

    Food(String name, String mealType, BigDecimal defaultPrice, BigDecimal price,
            String priceChangeReason, boolean available, int id){
        this.name = name;
        this.mealType = mealType;
        this.defaultPrice = defaultPrice;
        this.price = price;
        this.priceChangeReason = priceChangeReason;
        this.available = available;
        this.id = id;
    }

    String getName(){
        return name;
    }
    String getMealType(){
        return mealType;
    }
    BigDecimal getDefaultPrice(){
        return defaultPrice;
    }
    BigDecimal getPrice(){
        return price;
    }
    String getPriceChangeReason(){
        return priceChangeReason;
    }
    boolean isAvailable(){
        return available;
    }
    int getId(){
        return id;
    }
}
