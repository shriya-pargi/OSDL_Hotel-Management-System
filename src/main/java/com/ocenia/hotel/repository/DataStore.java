package com.ocenia.hotel.repository;

import com.ocenia.hotel.model.*;
import com.ocenia.hotel.util.Logger;

import java.io.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Central in-memory data store with serialization-based persistence.
 * Singleton pattern.
 */
public class DataStore {
    private static DataStore instance;

    private List<Room> rooms = new CopyOnWriteArrayList<>();
    private List<Customer> customers = new CopyOnWriteArrayList<>();
    private List<Booking> bookings = new CopyOnWriteArrayList<>();
    private List<Bill> bills = new CopyOnWriteArrayList<>();
    private double totalRevenue = 0.0;

    // Waiting queue for room requests
    private Queue<String> waitingQueue = new LinkedList<>();

    private static final String DATA_DIR = "data/";
    private static final String ROOMS_FILE = DATA_DIR + "rooms.dat";
    private static final String CUSTOMERS_FILE = DATA_DIR + "customers.dat";
    private static final String BOOKINGS_FILE = DATA_DIR + "bookings.dat";
    private static final String BILLS_FILE = DATA_DIR + "bills.dat";
    private static final String REVENUE_FILE = DATA_DIR + "revenue.dat";

    private DataStore() {}

    public static synchronized DataStore getInstance() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    @SuppressWarnings("unchecked")
    public void load() {
        new File(DATA_DIR).mkdirs();
        rooms = loadList(ROOMS_FILE, new CopyOnWriteArrayList<>());
        customers = loadList(CUSTOMERS_FILE, new CopyOnWriteArrayList<>());
        bookings = loadList(BOOKINGS_FILE, new CopyOnWriteArrayList<>());
        bills = loadList(BILLS_FILE, new CopyOnWriteArrayList<>());

        // Load revenue
        File rev = new File(REVENUE_FILE);
        if (rev.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(rev))) {
                totalRevenue = (double) ois.readObject();
            } catch (Exception e) {
                totalRevenue = 0.0;
            }
        }

        // Seed default rooms if empty
        if (rooms.isEmpty()) seedDefaultRooms();
        // 🔥 FIX: Reconstruct room occupancy from existing customers
        for (Customer c : customers) {
            Optional<Room> roomOpt = findRoom(c.getRoomNumber());
            if (roomOpt.isPresent()) {
                Room room = roomOpt.get();
                room.setStatus(Room.RoomStatus.OCCUPIED);
                room.setCurrentCustomerId(c.getId());
            }
        }
        Logger.log("DATA", "Data loaded. Rooms: " + rooms.size()
                + ", Customers: " + customers.size());
    }

    public synchronized void save() {
        new File(DATA_DIR).mkdirs();
        saveList(ROOMS_FILE, rooms);
        saveList(CUSTOMERS_FILE, customers);
        saveList(BOOKINGS_FILE, bookings);
        saveList(BILLS_FILE, bills);

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(REVENUE_FILE))) {
            oos.writeObject(totalRevenue);
        } catch (IOException e) {
            Logger.log("ERROR", "Failed to save revenue: " + e.getMessage());
        }
        Logger.log("DATA", "Data saved to disk.");
    }

    @SuppressWarnings("unchecked")
    private <T> List<T> loadList(String path, List<T> def) {
        File f = new File(path);
        if (!f.exists()) return def;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (List<T>) ois.readObject();
        } catch (Exception e) {
            Logger.log("ERROR", "Failed to load " + path + ": " + e.getMessage());
            return def;
        }
    }

    private <T> void saveList(String path, List<T> list) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(new ArrayList<>(list));
        } catch (IOException e) {
            Logger.log("ERROR", "Failed to save " + path + ": " + e.getMessage());
        }
    }

    private void seedDefaultRooms() {
        rooms.add(new StandardRoom("101", 2500));
        rooms.add(new StandardRoom("102", 2500));
        rooms.add(new StandardRoom("103", 2500));
        rooms.add(new DeluxeRoom("201", 4500));
        rooms.add(new DeluxeRoom("202", 4500));
        rooms.add(new DeluxeRoom("203", 4500));
        rooms.add(new SuiteRoom("301", 8000));
        rooms.add(new SuiteRoom("302", 8000));
        Logger.log("DATA", "Default rooms seeded.");
    }

    // CRUD helpers
    public List<Room> getRooms() { return rooms; }
    public List<Customer> getCustomers() { return customers; }
    public List<Booking> getBookings() { return bookings; }
    public List<Bill> getBills() { return bills; }
    public Queue<String> getWaitingQueue() { return waitingQueue; }

    public double getTotalRevenue() { return totalRevenue; }
    public void addRevenue(double amount) { totalRevenue += amount; }

    public Optional<Room> findRoom(String roomNumber) {
        return rooms.stream().filter(r -> r.getRoomNumber().equals(roomNumber)).findFirst();
    }

    public Optional<Customer> findCustomer(String id) {
        return customers.stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    public Optional<Customer> findCustomerByRoom(String roomNumber) {
        return customers.stream().filter(c -> roomNumber.equals(c.getRoomNumber())).findFirst();
    }

    public void addRoom(Room room) { rooms.add(room); }
    public void removeRoom(String roomNumber) { rooms.removeIf(r -> r.getRoomNumber().equals(roomNumber)); }
    public void addCustomer(Customer customer) { customers.add(customer); }
    public void addBooking(Booking booking) { bookings.add(booking); }
    public void addBill(Bill bill) { bills.add(bill); }

    public void removeCustomer(String id) {
        customers.removeIf(c -> c.getId().equals(id));
    }
}
