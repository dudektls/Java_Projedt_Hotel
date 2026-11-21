/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.food;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.util.ArrayList;
import java.util.List;

class FoodManager {
    private final FoodArrayList foodList = new FoodArrayList();
    private int nextId;

    FoodManager(int nextId){
        this.nextId = nextId;
    }

    private Food findFood(String name, String mealType){
        for(Food food : foodList.getFoodList()){
            if(food.getName().strip().equalsIgnoreCase(name.strip())
                    && food.getMealType().strip().equalsIgnoreCase(mealType.strip())){
                return food;
            }
        }
        return null;
    }

    private ResultCode validateFood(FoodCreateRecord food){
        if(food.name() == null || food.name().isBlank() || food.mealType() == null
                || food.mealType().isBlank() || food.defaultPrice() == null || food.price() == null){
            return ResultCode.INVALID_REQUEST;
        }
        if(food.defaultPrice().signum() < 0 || food.price().signum() < 0){
            return ResultCode.INVALID_RANGE;
        }
        if(food.price().compareTo(food.defaultPrice()) != 0
                && (food.priceChangeReason() == null || food.priceChangeReason().isBlank())){
            return ResultCode.INVALID_REQUEST;
        }
        return ResultCode.SUCCESS;
    }

    private Food makeFood(FoodCreateRecord food, int id){
        return new Food(food.name(), food.mealType(), food.defaultPrice(), food.price(),
                food.priceChangeReason(), food.available(), id);
    }

    private FoodRead makeFoodRead(Food food){
        return new FoodRead(food.getName(), food.getMealType(), food.getDefaultPrice(),
                food.getPrice(), food.getPriceChangeReason(), food.isAvailable(), food.getId());
    }

    ResultCode create(FoodCreateRecord food){
        if(food == null){
            return ResultCode.INVALID_REQUEST;
        }
        ResultCode result = validateFood(food);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        if(findFood(food.name(), food.mealType()) != null){
            return ResultCode.DUPLICATE;
        }
        foodList.putFood(makeFood(food, nextId));
        nextId++;
        return ResultCode.SUCCESS;
    }

    ResultCode load(FoodRead food){
        if(food == null){
            return ResultCode.INVALID_REQUEST;
        }
        FoodCreateRecord values = new FoodCreateRecord(food.name(), food.mealType(),
                food.defaultPrice(), food.price(), food.priceChangeReason(), food.available());
        ResultCode result = validateFood(values);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        if(food.id() < 0){
            return ResultCode.INVALID_RANGE;
        }
        if(foodList.getFood(food.id()) != null
                || findFood(food.name(), food.mealType()) != null){
            return ResultCode.DUPLICATE;
        }
        foodList.putFood(makeFood(values, food.id()));
        if(nextId <= food.id()){
            nextId = food.id() + 1;
        }
        return ResultCode.SUCCESS;
    }

    ResultRecord<FoodRead> read(int id){
        Food food = foodList.getFood(id);
        if(food == null){
            return new ResultRecord<>(ResultCode.NOT_FOUND);
        }
        return new ResultRecord<>(makeFoodRead(food));
    }

    ResultCode update(int id, FoodCreateRecord food){
        if(food == null){
            return ResultCode.INVALID_REQUEST;
        }
        ResultCode result = validateFood(food);
        if(result != ResultCode.SUCCESS){
            return result;
        }
        Food oldFood = foodList.getFood(id);
        if(oldFood == null){
            return ResultCode.NOT_FOUND;
        }
        if(oldFood.getDefaultPrice().compareTo(food.defaultPrice()) != 0
                && (food.priceChangeReason() == null || food.priceChangeReason().isBlank())){
            return ResultCode.INVALID_REQUEST;
        }
        Food otherFood = findFood(food.name(), food.mealType());
        if(otherFood != null && otherFood.getId() != id){
            return ResultCode.DUPLICATE;
        }
        foodList.putFood(makeFood(food, id));
        return ResultCode.SUCCESS;
    }

    ResultCode delete(int id){
        Food food = foodList.getFood(id);
        if(food == null){
            return ResultCode.NOT_FOUND;
        }
        foodList.removeFood(id);
        return ResultCode.SUCCESS;
    }

    ResultRecord<List<FoodRead>> searchName(String name){
        if(name == null || name.isBlank()){
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
        List<FoodRead> result = new ArrayList<>();
        for(Food food : foodList.getFoodList()){
            if(food.getName().equalsIgnoreCase(name.strip())){
                result.add(makeFoodRead(food));
            }
        }
        if(result.isEmpty()){
            return new ResultRecord<>(ResultCode.NOT_FOUND);
        }
        return new ResultRecord<>(result);
    }

    ResultRecord<List<FoodRead>> saves(){
        List<FoodRead> result = new ArrayList<>();
        for(Food food : foodList.getFoodList()){
            result.add(makeFoodRead(food));
        }
        return new ResultRecord<>(result);
    }

    Class<FoodRead> type(){
        return FoodRead.class;
    }

    int getNextId(){
        return nextId;
    }
}

