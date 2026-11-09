/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package cse.hms.server.resource;

import cse.hms.server.ResultCode;
import java.util.List;

/**
 *
 * @author namgyumo
 */
public interface ResourceInterface<C, R, S> {
    ResultCode create(C resource);
    ResultCode load(S resource);
    R read(int id);
    ResultCode update(int id, C resource);
    ResultCode delete(int id);
    List<S> saves();
    Class<S> type();
}
