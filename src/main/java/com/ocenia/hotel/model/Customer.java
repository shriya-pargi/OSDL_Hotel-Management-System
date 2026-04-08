package com.ocenia.hotel.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String phone;
    private String roomNumber;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private int stayDuration; // days
    private String idProof;   // Aadhar / Passport / Other
    private int age;
    private List<Service> services;

    public enum Service {
        FOOD(500, "Food"),
        LAUNDRY(200, "Laundry"),
        SPA(1500, "Spa");

        private final double cost;
        private final String label;

        Service(double cost, String label) {
            this.cost = cost;
            this.label = label;
        }

        public double getCost() { return cost; }
        public String getLabel() { return label; }
    }

    public Customer(String id, String name, String phone, String roomNumber,
                    LocalDate checkInDate, int stayDuration) {
        this(id, name, phone, roomNumber, checkInDate,
             checkInDate.plusDays(stayDuration), stayDuration, "Not Provided", 19);
    }

    public Customer(String id, String name, String phone, String roomNumber,
                    LocalDate checkInDate, LocalDate checkOutDate,
                    int stayDuration, String idProof, int age) {
        if (idProof == null || idProof.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Proof must not be empty.");
        }
        if (age <= 18) {
            throw new IllegalArgumentException("Customer age must be greater than 18.");
        }
        if (phone == null || !phone.matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone number must be exactly 10 digits.");
        }
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.stayDuration = stayDuration;
        this.idProof = idProof;
        this.age = age;
        this.services = new ArrayList<>();
    }

    public LocalDate getExpectedCheckOut() {
        return checkInDate.plusDays(stayDuration);
    }

    public boolean isOverdue() {
        return LocalDate.now().isAfter(getExpectedCheckOut());
    }

    public double getServiceTotal() {
        return services.stream().mapToDouble(Service::getCost).sum();
    }

    public void addService(Service service) {
        services.add(service);
    }

    // Getters & Setters
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }
    public int getStayDuration() { return stayDuration; }
    public void setStayDuration(int stayDuration) { this.stayDuration = stayDuration; }
    public String getIdProof() { return idProof; }
    public void setIdProof(String idProof) { this.idProof = idProof; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public List<Service> getServices() { return services; }

    @Override
    public String toString() {
        return String.format("%s (%s) — Room %s", name, phone, roomNumber);
    }
}
