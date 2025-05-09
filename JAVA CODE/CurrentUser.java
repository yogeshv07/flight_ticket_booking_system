package flight;

public class CurrentUser  {
    // Static variable to hold the current user's customer ID
    public static String customerID;

    // Method to set the current user's customer ID
    public static void setCustomerID(String id) {
        customerID = id;
    }

    // Method to get the current user's customer ID
    public static String getCustomerID() {
        return customerID;
    }

    // Optionally, you can add methods to clear the user data
    public static void clear() {
        customerID = null;
    }
}