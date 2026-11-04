/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package cse.hms.server.resource;

import cse.hms.server.ResultCode;

/**
 *
 * @author namgyumo
 */
interface ResourceInterface<C, R> {
    ResultCode create(C resource);
    ResultCode load(R resource);
    R read(int id);
    ResultCode update(int id, C resource);
    ResultCode delete(int id);
}
