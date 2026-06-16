package restaurants;

import java.util.Objects;

 
 // Represents a basic Restaurant in the system.
 
public class Restaurant {

    protected String restaurantId;
    protected String name;
    protected String cuisineType;
    protected double rating;
    protected boolean isOpen;
    protected double baseDeliveryFee;

    /*
     * Constructs a new Restaurant.
     *  restaurantId    The unique ID of the restaurant
     *  name            Name of the restaurant
     *  cuisineType     Type of food served
     *  rating          Restaurant rating
     *  isOpen          Current availability
     *  baseDeliveryFee Base fee for deliveries
     */
    public Restaurant(String restaurantId, String name, String cuisineType,
                      double rating, boolean isOpen, double baseDeliveryFee) {
        this.restaurantId = restaurantId;
        this.name = name;
        this.cuisineType = cuisineType;
        this.rating = rating;
        this.isOpen = isOpen;
        this.baseDeliveryFee = baseDeliveryFee;
    }

    /**
     * Calculates the final price of an order. Can be overridden by subclasses.
     * * @param baseAmount The original order cost
     * @return The final price including fees
     */
    public double calculateFinalPrice(double baseAmount) {
        return baseAmount + this.baseDeliveryFee;
    }

    public String getRestaurantId()    { return restaurantId; }
    public String getName()            { return name; }
    public String getCuisineType()     { return cuisineType; }
    public double getRating()          { return rating; }
    public boolean isOpen()            { return isOpen; }
    public double getBaseDeliveryFee() { return baseDeliveryFee; }

    public void setOpen(boolean open)  { this.isOpen = open; }

    
     // Overrides equals to prevent duplicates in Collections based on restaurantId.
     
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Restaurant that = (Restaurant) obj;
        return restaurantId.equals(that.restaurantId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(restaurantId);
    }

    @Override
    public String toString() {
        return "Restaurant [" + restaurantId + "] " + name +
               " | Cuisine: " + cuisineType +
               " | Rating: " + rating +
               " | Open: " + isOpen +
               " | Base Fee: ₪" + baseDeliveryFee;
    }
}