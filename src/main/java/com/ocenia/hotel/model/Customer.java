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
    private int stayDuration; // days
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
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.stayDuration = stayDuration;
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
    public int getStayDuration() { return stayDuration; }
    public void setStayDuration(int stayDuration) { this.stayDuration = stayDuration; }
    public List<Service> getServices() { return services; }

    @Override
    public String toString() {
        return String.format("%s (%s) — Room %s", name, phone, roomNumber);
    }
}
