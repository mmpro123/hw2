package system;

import users.*;
import restaurants.*;
import order.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;

// Central Database class for managing all the collections and data flows.
public class DeliveryDataBase {

    private Admin systemAdministrator;
    private ArrayList<RestAdmin> restAdmins;
    private ArrayList<Restaurant> restaurants;
    private ArrayList<Customer> customers;
    private ArrayList<Rider> riders;
    private ArrayList<Order> orders;
    
    // Keys are now Strings to perfectly match the customerId type.
    private HashMap<String, ArrayList<Order>> customerOrdersMap;
    private Hashtable<String, ArrayList<Restaurant>> customerRestaurantsMap;
    private HashMap<String, Double> customerPaymentsMap;

    // Initializes the database with empty collections and a default system administrator.
    public DeliveryDataBase() {
        this.systemAdministrator = new Admin("System Admin", "admin", "admin", "12345");
        this.restAdmins = new ArrayList<>();
        this.restaurants = new ArrayList<>();
        this.customers = new ArrayList<>();
        this.riders = new ArrayList<>();
        this.orders = new ArrayList<>();
        
        this.customerOrdersMap = new HashMap<>();
        this.customerRestaurantsMap = new Hashtable<>();
        this.customerPaymentsMap = new HashMap<>();
    }

    public Admin getSystemAdministrator() { return systemAdministrator; }

    // Adds an order to the respective HashMaps and updates the customer's total payments.
    public void addOrderToMaps(String customerId, Order order) {
        customerOrdersMap.putIfAbsent(customerId, new ArrayList<>());
        if (!customerOrdersMap.get(customerId).contains(order)) {
            customerOrdersMap.get(customerId).add(order);
        }
        
        customerRestaurantsMap.putIfAbsent(customerId, new ArrayList<>());
        if (!customerRestaurantsMap.get(customerId).contains(order.getRestaurant())) {
            customerRestaurantsMap.get(customerId).add(order.getRestaurant());
        }
        
        double currentTotal = customerPaymentsMap.getOrDefault(customerId, 0.0);
        customerPaymentsMap.put(customerId, currentTotal + order.getFinalPrice());
    }

    // Gets all active orders for a specific rider.
    public ArrayList<Order> getActiveOrdersForRider(String riderId) {
        ArrayList<Order> activeOrders = new ArrayList<>();
        for (Order o : orders) {
            if (o.getRiderId().equals(riderId) && 
               (o.getStatus().equals("On the way") || o.getStatus().equals("Sent"))) {
                activeOrders.add(o);
            }
        }
        return activeOrders;
    }

    // Retrieves all premium restaurants ordered from by a specific customer.
    public ArrayList<Restaurant> getPremiumRestaurantsForCustomer(Customer c) {
        ArrayList<Restaurant> premiumRests = new ArrayList<>();
        ArrayList<Restaurant> customerRests = customerRestaurantsMap.get(c.getCustomerId());
        
        if (customerRests != null) {
            for (Restaurant r : customerRests) {
                if (r instanceof PremiumRestaurant && !premiumRests.contains(r)) {
                    premiumRests.add(r);
                }
            }
        }
        return premiumRests;
    }

    // Returns the customer with the highest number of orders.
    public Customer getTopCustomer() {
        Customer topCustomer = null;
        int maxOrders = -1;
        for (Map.Entry<String, ArrayList<Order>> entry : customerOrdersMap.entrySet()) {
            if (entry.getValue().size() > maxOrders) {
                maxOrders = entry.getValue().size();
                topCustomer = getCustomer(entry.getKey());
            }
        }
        return topCustomer;
    }

    // Returns the rider with the most completed deliveries.
    public Rider getTopRider() {
        HashMap<String, Integer> riderDeliveries = new HashMap<>();
        for (Order o : orders) {
            if (o.getStatus().equals("Delivered") && !o.getRiderId().isEmpty()) {
                riderDeliveries.put(o.getRiderId(), riderDeliveries.getOrDefault(o.getRiderId(), 0) + 1);
            }
        }
        
        String topRiderId = null;
        int maxDeliveries = -1;
        for (Map.Entry<String, Integer> entry : riderDeliveries.entrySet()) {
            if (entry.getValue() > maxDeliveries) {
                maxDeliveries = entry.getValue();
                topRiderId = entry.getKey();
            }
        }
        return topRiderId != null ? getRider(topRiderId) : null;
    }

    // Retrieves open restaurants by their cuisine type.
    
    public ArrayList<Restaurant> getOpenRestaurantsByCuisine(String cuisine) {
        ArrayList<Restaurant> openList = new ArrayList<>();
        for (Restaurant r : restaurants) {
            if (r.isOpen() && r.getCuisineType().equalsIgnoreCase(cuisine)) {
                openList.add(r);
            }
        }
        return openList;
    }

    public boolean addCustomer(Customer c) {
        if (getCustomer(c.getCustomerId()) == null) { customers.add(c); return true; } return false;
    }

    public boolean addRestaurant(Restaurant r) {
        if (getRestaurant(r.getRestaurantId()) == null) { restaurants.add(r); return true; } return false;
    }

    public boolean addRestAdmin(RestAdmin ra) {
        if (getRestAdmin(ra.getAdminId()) == null) { restAdmins.add(ra); return true; } return false;
    }

    public boolean addRider(Rider r) {
        if (getRider(r.getId()) == null) { riders.add(r); return true; } return false;
    }

    public boolean addOrder(Order o) {
        if (getOrder(o.getOrderId()) == null) {
            orders.add(o);
            addOrderToMaps(o.getCustomerId(), o);
            return true;
        }
        return false;
    }

    public Customer getCustomer(String id) {
        for (Customer c : customers) { if (c.getCustomerId().equals(id)) return c; } return null;
    }

    public Restaurant getRestaurant(String id) {
        for (Restaurant r : restaurants) { if (r.getRestaurantId().equals(id)) return r; } return null;
    }

    public RestAdmin getRestAdmin(String id) {
        for (RestAdmin ra : restAdmins) { if (ra.getAdminId().equals(id)) return ra; } return null;
    }

    public Rider getRider(String id) {
        for (Rider r : riders) { if (r.getId().equals(id)) return r; } return null;
    }

    public Order getOrder(String id) {
        for (Order o : orders) { if (o.getOrderId().equals(id)) return o; } return null;
    }

    public RestAdmin loginRestAdmin(String user, String pass) {
        for (RestAdmin ra : restAdmins) {
            if (ra.getUsername().equals(user) && ra.getPassword().equals(pass)) return ra;
        }
        return null;
    }
    
    public ArrayList<Order> getOrders() { return orders; }
    public HashMap<String, ArrayList<Order>> getCustomerOrdersMap() { return customerOrdersMap; }
    public Hashtable<String, ArrayList<Restaurant>> getCustomerRestaurantsMap() { return customerRestaurantsMap; }
    public HashMap<String, Double> getCustomerPaymentsMap() { return customerPaymentsMap; }
}