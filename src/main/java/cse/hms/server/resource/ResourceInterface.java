/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package cse.hms.server.resource;

/**
 *
 * @author namgyumo
 */
interface ResourceInterface<T> {
    boolean create(T resource);
    T read(int id);
    boolean update(T resource);
    boolean delete(int id);
}
