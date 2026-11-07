/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package cse.hms.server.resource.user;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 3.
 */
class IdMaker {
    private int nextId;

    IdMaker(int nextId) {
        this.nextId = nextId;
    }

    IdMaker() {
        this.nextId = 0;
    }
    
    int getNextId(){
        return nextId++;
    }
    
    int showNextId(){
        return nextId;
    }
    
    boolean setNextId(int newNextId){
        if(nextId > newNextId){
            return false;
        }
        nextId = newNextId;
        return true;
    }
    
}
