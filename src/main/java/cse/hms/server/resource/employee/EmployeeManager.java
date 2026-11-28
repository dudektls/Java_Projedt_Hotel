/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cse.hms.server.resource.employee;

import cse.hms.server.ResultCode;
import cse.hms.server.ResultRecord;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 *
 * @author namgyumo
 * @since 2026. 11. 3.
 */
class EmployeeManager {

    private static final int PASSWORD_KEY_LENGTH = 32;
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 32;
    private static final int ITERATIONS = 600_000;
    private static final String PASSWORD_FORMAT = "pbkdf2-sha256-hmac";
    private final EmployeeHashMap hashMap = new EmployeeHashMap();
    private final Map<String, Set<Integer>> lastNameToId = new HashMap<>();
    private final Map<String, Set<Integer>> nameToId = new HashMap<>();
    private final Map<String, Integer> loginIdToId = new HashMap<>();
    private final SecureRandom random = new SecureRandom();
    private final byte[] passwordKey;
    private int nextId;

    EmployeeManager(int nextId) {
        this(nextId, newPasswordKey());
    }

    EmployeeManager(int nextId, byte[] passwordKey) {
        if(passwordKey == null || passwordKey.length != PASSWORD_KEY_LENGTH){
            throw new IllegalArgumentException("Password key must be 32 bytes");
        }
        this.passwordKey = passwordKey.clone();
        this.nextId = nextId;
    }

    int getNextId(){
        return nextId;
    }

    private static byte[] newPasswordKey(){
        byte[] key = new byte[PASSWORD_KEY_LENGTH];
        new SecureRandom().nextBytes(key);
        return key;
    }
    
    private EmployeeRead makeEmployeeRead(Employee employee){
        EmployeeRead employeeRead = new EmployeeRead(employee.getLoginId(), employee.getLastName(), employee.getName(), employee.isRole(), employee.getId());
        return employeeRead;
    }

    private byte[] passwordToHash(String password, byte[] salt, int iterations){
        char[] chars = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(chars, salt, iterations, HASH_LENGTH * 8);
        Arrays.fill(chars, '\0');
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            try {
                Mac mac = Mac.getInstance("HmacSHA256");
                mac.init(new SecretKeySpec(passwordKey, "HmacSHA256"));
                return mac.doFinal(hash);
            } finally {
                Arrays.fill(hash, (byte) 0);
            }
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("비밀번호 해시 생성 실패", e);
        } finally {
            spec.clearPassword();
        }
    }

    private String passwordToHash(String password){
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        byte[] hash = passwordToHash(password, salt, ITERATIONS);
        String result = PASSWORD_FORMAT + "$" + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
        Arrays.fill(hash, (byte) 0);
        return result;
    }

    private String legacyPasswordToHash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("기존 비밀번호 해시 확인 실패", e);
        }
    }

    private boolean isLegacyPassword(String password){
        return password.matches("[0-9a-f]{64}");
    }

    private boolean isValidPassword(String password){
        if(isLegacyPassword(password)){
            return true;
        }
        String[] parts = password.split("\\$", -1);
        if(parts.length != 4 || !PASSWORD_FORMAT.equals(parts[0])){
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] hash = Base64.getDecoder().decode(parts[3]);
            return iterations >= ITERATIONS && iterations <= 2_000_000
                    && salt.length == SALT_LENGTH && hash.length == HASH_LENGTH;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private boolean matchesPassword(String lowPassword, String savedPassword){
        if(isLegacyPassword(savedPassword)){
            byte[] oldHash = savedPassword.getBytes(StandardCharsets.US_ASCII);
            byte[] currentHash = legacyPasswordToHash(lowPassword).getBytes(StandardCharsets.US_ASCII);
            return MessageDigest.isEqual(oldHash, currentHash);
        }
        if(!isValidPassword(savedPassword)){
            return false;
        }
        String[] parts = savedPassword.split("\\$", -1);
        byte[] salt = Base64.getDecoder().decode(parts[2]);
        byte[] savedHash = Base64.getDecoder().decode(parts[3]);
        byte[] hash = passwordToHash(lowPassword, salt, Integer.parseInt(parts[1]));
        boolean matches = MessageDigest.isEqual(savedHash, hash);
        Arrays.fill(hash, (byte) 0);
        return matches;
    }

    ResultCode create(EmployeeCreateRecord employee) {
        if (employee == null) {
            return ResultCode.INVALID_REQUEST;
        }
        return createEmployee(employee.lowPassword(), employee.loginId(),
                employee.lastName(), employee.name(), employee.role());
    }

    ResultCode load(EmployeeSaveRecord employee) {
        if (employee == null) {
            return ResultCode.INVALID_REQUEST;
        }
        return loadEmployee(employee.password(), employee.loginId(), employee.lastName(),
                employee.name(), employee.id(), employee.isManager());
    }

    ResultCode update(int id, EmployeeCreateRecord employee) {
        if (employee == null) {
            return ResultCode.INVALID_REQUEST;
        }
        return updateEmployee(employee.lowPassword(), employee.loginId(),
                employee.lastName(), employee.name(), id, employee.role());
    }

    Class<EmployeeSaveRecord> type() {
        return EmployeeSaveRecord.class;
    }

    ResultCode createEmployee(String lowPassword, String loginId, String lastName, String name, boolean role) {
        if (lowPassword == null || lowPassword.isBlank() || loginId == null || name == null) {
            return ResultCode.INVALID_REQUEST;
        }
        if (loginIdToId.containsKey(loginId)) {
            return ResultCode.DUPLICATE;
        }
        String password = passwordToHash(lowPassword);
        int id = nextId;
        Employee employee = new Employee(password, loginId, lastName, name, id, role);
        loginIdToId.put(loginId, id);
        lastNameToId.computeIfAbsent(lastName, key -> new HashSet<>()).add(id);
        nameToId.computeIfAbsent(name, key -> new HashSet<>()).add(id);
        hashMap.putEmployee(employee);
        nextId++;
        return ResultCode.SUCCESS;
    }

    ResultCode updateEmployee(String lowPassword, String loginId, String lastName, String name, int id, boolean role) {
        if (lowPassword == null || lowPassword.isBlank() || loginId == null || name == null) {
            return ResultCode.INVALID_REQUEST;
        }
        if (loginIdToId.containsKey(loginId) && (loginIdToId.get(loginId) != id)) {
            return ResultCode.DUPLICATE;
        }
        Employee oldEmployee = hashMap.getEmployee(id);
        if (oldEmployee == null) {
            return ResultCode.NOT_FOUND;
        }
        String password = passwordToHash(lowPassword);
        Employee employee = new Employee(password, loginId, lastName, name, id, role);
        loginIdToId.remove(oldEmployee.getLoginId());
        deleteLastNameToId(oldEmployee.getLastName(), oldEmployee.getId());
        deleteNameToId(oldEmployee.getName(), oldEmployee.getId());
        loginIdToId.put(loginId, id);
        lastNameToId.computeIfAbsent(lastName, key -> new HashSet<>()).add(id);
        nameToId.computeIfAbsent(name, key -> new HashSet<>()).add(id);
        hashMap.putEmployee(employee);
        return ResultCode.SUCCESS;
    }

    private void deleteLastNameToId(String lastName, int id){
        Set<Integer> ids = lastNameToId.get(lastName);
        if(ids != null){
            ids.remove(id);

            if(ids.isEmpty()){
                lastNameToId.remove(lastName);
            }
        }
    }

    private void deleteNameToId(String name, int id){
        Set<Integer> ids = nameToId.get(name);
        if(ids != null){
            ids.remove(id);
            if(ids.isEmpty()){
                nameToId.remove(name);
            }
        }
    }

    ResultCode deleteEmployee(int id) {
        Employee employee = hashMap.getEmployee(id);
        if (employee == null) {
            return ResultCode.NOT_FOUND;
        }
        loginIdToId.remove(employee.getLoginId());
        deleteLastNameToId(employee.getLastName(), employee.getId());
        deleteNameToId(employee.getName(), employee.getId());
        hashMap.removeEmployee(id);
        return ResultCode.SUCCESS;
    }

    ResultRecord<EmployeeRead> readEmployee(int id) {
        Employee employee = hashMap.getEmployee(id);
        if (employee == null) {
            ResultRecord result = new ResultRecord(ResultCode.NOT_FOUND);
            return result;
        }
        EmployeeRead readEmployee = makeEmployeeRead(employee);
        ResultRecord result = new ResultRecord(readEmployee);
        return result;
    }

    ResultRecord<EmployeeRead> login(String loginId, String lowPassword) {
        if (loginId == null || lowPassword == null || !(loginIdToId.containsKey(loginId))) {
            ResultRecord result = new ResultRecord(ResultCode.AUTHENTICATION_FAILED);
            return result;
        }
        int id = loginIdToId.get(loginId);
        Employee employee = hashMap.getEmployee(id);
        if (employee != null && matchesPassword(lowPassword, employee.getPassword())) {
            if(isLegacyPassword(employee.getPassword())){
                String password = passwordToHash(lowPassword);
                employee = new Employee(password, employee.getLoginId(), employee.getLastName(), employee.getName(), employee.getId(), employee.isRole());
                hashMap.putEmployee(employee);
            }
            EmployeeRead employeeRead = makeEmployeeRead(employee);
            ResultRecord result = new ResultRecord(employeeRead);
            return result;
        }
        ResultRecord result = new ResultRecord(ResultCode.AUTHENTICATION_FAILED);
        return result;
    }

    ResultCode loadEmployee(String password, String loginId, String lastName, String name, int id, boolean role) {
        if (password == null || !isValidPassword(password) || loginId == null || name == null) {
            return ResultCode.INVALID_REQUEST;
        }
        if (hashMap.getEmployee(id) != null || loginIdToId.containsKey(loginId)) {
            return ResultCode.DUPLICATE;
        }
        if (nextId <= id) {
            nextId = id + 1;
        }
        Employee employee = new Employee(password, loginId, lastName, name, id, role);
        loginIdToId.put(loginId, id);
        lastNameToId.computeIfAbsent(lastName, key -> new HashSet<>()).add(id);
        nameToId.computeIfAbsent(name, key -> new HashSet<>()).add(id);
        hashMap.putEmployee(employee);
        return ResultCode.SUCCESS;
    }

    ResultRecord<List<EmployeeSaveRecord>> saveEmployee() {
        List<EmployeeSaveRecord> employees = new ArrayList<>();
        for (Employee employee : hashMap.getEmployeeList()) {
            EmployeeSaveRecord employeeSave = new EmployeeSaveRecord(employee.getPassword(), employee.getLoginId(), employee.getLastName(), employee.getName(), employee.isRole(), employee.getId());
            employees.add(employeeSave);
        }
        ResultRecord result = new ResultRecord(employees, ResultCode.SUCCESS);
        return result;
    }

    boolean hasKeyedPasswords(){
        for(Employee employee : hashMap.getEmployeeList()){
            if(!isLegacyPassword(employee.getPassword())){
                return true;
            }
        }
        return false;
    }
    
    ResultRecord<List<EmployeeRead>> searchLastName(String lastName){
        if(lastName == null){
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
        List<EmployeeRead> employees = new ArrayList<>();
        Set<Integer> ids = lastNameToId.get(lastName);
        if(ids == null){
            return null;
        }
        for(int id : ids){
            Employee employee = hashMap.getEmployee(id);
            if(employee == null){
                continue;
            }
            EmployeeRead employeeRead = makeEmployeeRead(employee);
            if(employeeRead == null){
                continue;
            }
            employees.add(employeeRead);
        }
        ResultRecord result = new ResultRecord(employees, ResultCode.SUCCESS);
        return result;
    }

    ResultRecord<List<EmployeeRead>> searchName(String name){
        if(name == null){
            return new ResultRecord<>(ResultCode.INVALID_REQUEST);
        }
        Set<Integer> ids = nameToId.get(name);
        if(ids == null){
            return new ResultRecord<>(ResultCode.NOT_FOUND);
        }
        List<EmployeeRead> employees = new ArrayList<>();
        for(int id : ids){
            Employee employee = hashMap.getEmployee(id);
            if(employee == null){
                continue;
            }
            EmployeeRead employeeRead = makeEmployeeRead(employee);
            if(employeeRead != null){
                employees.add(employeeRead);
            }
        }
        return new ResultRecord<>(employees);
    }
}
