/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.food;

import java.util.ArrayList;
import java.util.List;

class FoodArrayList {
    private final List<Food> foods = new ArrayList<>();

    void putFood(Food food){
        for(int i = 0; i < foods.size(); i++){
            if(foods.get(i).getId() == food.getId()){
                foods.set(i, food);
                return;
            }
        }
        foods.add(food);
    }

    void removeFood(int id){
        foods.removeIf(food -> food.getId() == id);
    }

    Food getFood(int id){
        for(Food food : foods){
            if(food.getId() == id){
                return food;
            }
        }
        return null;
    }

    List<Food> getFoodList(){
        return new ArrayList<>(foods);
    }
}
