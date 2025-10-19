package flight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.DateTimeException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * FlightSearch class handles validation and initialization of flight search parameters
 * for the WorldWanderer website.
 * 
 * @author Student
 * @version 1.0
 */
public class FlightSearch {
    // Class attributes to store validated search parameters
    private String departureDate;
    private String departureAirportCode;
    private boolean emergencyRowSeating;
    private String returnDate;
    private String destinationAirportCode;
    private String seatingClass;
    private int adultPassengerCount;
    private int childPassengerCount;
    private int infantPassengerCount;
    
    // Constants for validation
    private static final int MIN_PASSENGERS = 1;
    private static final int MAX_PASSENGERS = 9;
    
    // Use STRICT date formatter to ensure dates like 29/02/2026 are properly rejected
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    
    private static final Set<String> VALID_SEATING_CLASSES = new HashSet<>(
        Arrays.asList("economy", "premium economy", "business", "first")
    );
    
    private static final Set<String> VALID_AIRPORT_CODES = new HashSet<>(
        Arrays.asList("syd", "mel", "lax", "cdg", "del", "pvg", "doh")
    );
    
    /**
     * Validates flight search parameters and initializes class attributes if valid.
     * 
     * @param departureDate The departure date in DD/MM/YYYY format
     * @param departureAirportCode The airport code for departure
     * @param emergencyRowSeating Whether emergency row seating is requested
     * @param returnDate The return date in DD/MM/YYYY format
     * @param destinationAirportCode The airport code for destination
     * @param seatingClass The class of seating (economy, premium economy, business, first)
     * @param adultPassengerCount Number of adult passengers (18+ years)
     * @param childPassengerCount Number of child passengers (2-11 years)
     * @param infantPassengerCount Number of infant passengers (<2 years)
     * @return true if all parameters are valid and attributes are initialized, false otherwise
     */
    public boolean runFlightSearch(String departureDate, String departureAirportCode, boolean emergencyRowSeating,
                                  String returnDate, String destinationAirportCode, String seatingClass,
                                  int adultPassengerCount, int childPassengerCount, int infantPassengerCount) {
        
        // Validate all conditions - any failure should return false immediately
        
        // Condition 1: Total passenger count must be between 1 and 9
        int totalPassengers = adultPassengerCount + childPassengerCount + infantPassengerCount;
        if (totalPassengers < MIN_PASSENGERS || totalPassengers > MAX_PASSENGERS) {
            return false;
        }
        
        // Condition 2: Children cannot be seated in emergency row or first class
        if (childPassengerCount > 0) {
            if (emergencyRowSeating || "first".equals(seatingClass)) {
                return false;
            }
        }
        
        // Condition 3: Infants cannot be seated in emergency row or business class
        if (infantPassengerCount > 0) {
            if (emergencyRowSeating || "business".equals(seatingClass)) {
                return false;
            }
        }
        
        // Condition 4: Up to 2 children per adult (children must be seated next to adults)
        if (childPassengerCount > adultPassengerCount * 2) {
            return false;
        }
        
        // Condition 5: One infant per adult (infants sit on adult's lap)
        if (infantPassengerCount > adultPassengerCount) {
            return false;
        }
        
        // Condition 6 & 7: Validate departure date format and ensure it's not in the past
        if (!isValidDate(departureDate) || isPastDate(departureDate)) {
            return false;
        }
        
        // Condition 7 & 8: Validate return date format and ensure it's not before departure
        if (!isValidDate(returnDate) || !isReturnAfterDeparture(departureDate, returnDate)) {
            return false;
        }
        
        // Condition 9: Validate seating class
        if (!VALID_SEATING_CLASSES.contains(seatingClass)) {
            return false;
        }
        
        // Condition 10: Emergency row only available in economy class
        if (emergencyRowSeating && !"economy".equals(seatingClass)) {
            return false;
        }
        
        // Condition 11: Validate airport codes and ensure departure != destination
        if (!VALID_AIRPORT_CODES.contains(departureAirportCode) || 
            !VALID_AIRPORT_CODES.contains(destinationAirportCode) ||
            departureAirportCode.equals(destinationAirportCode)) {
            return false;
        }
        
        // Initialize attributes only if ALL validations pass
        this.departureDate = departureDate;
        this.departureAirportCode = departureAirportCode;
        this.emergencyRowSeating = emergencyRowSeating;
        this.returnDate = returnDate;
        this.destinationAirportCode = destinationAirportCode;
        this.seatingClass = seatingClass;
        this.adultPassengerCount = adultPassengerCount;
        this.childPassengerCount = childPassengerCount;
        this.infantPassengerCount = infantPassengerCount;
        
        return true;
    }
    
    /**
     * Validates if the date string is in correct DD/MM/YYYY format and is a valid date.
     * Uses STRICT parsing to ensure dates like 29/02/2026 (non-leap year) are invalid.
     * 
     * @param dateStr The date string to validate
     * @return true if the date is valid, false otherwise
     */
    private boolean isValidDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return false;
        }
        
        // First check the format with regex (must be DD/MM/YYYY)
        if (!dateStr.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return false;
        }
        
        try {
            String[] parts = dateStr.split("/");
            int day = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int year = Integer.parseInt(parts[2]);
            
            // Basic range checks
            if (month < 1 || month > 12) {
                return false;
            }
            if (day < 1 || day > 31) {
                return false;
            }
            
            // Check days in month
            int[] daysInMonth = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
            
            // Check for leap year (February)
            if (month == 2 && isLeapYear(year)) {
                daysInMonth[1] = 29;
            }
            
            if (day > daysInMonth[month - 1]) {
                return false;
            }
            
            // If all checks pass, create the date to ensure it's valid
            LocalDate.of(year, month, day);
            return true;
            
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Helper method to check if a year is a leap year.
     * 
     * @param year The year to check
     * @return true if the year is a leap year, false otherwise
     */
    private boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }
    
    /**
     * Checks if the given date is in the past compared to current date.
     * 
     * @param dateStr The date string to check
     * @return true if the date is in the past, false otherwise
     */
    private boolean isPastDate(String dateStr) {
        if (!isValidDate(dateStr)) {
            return true; // Consider invalid dates as past
        }
        
        LocalDate date = LocalDate.parse(dateStr, DATE_FORMAT);
        LocalDate today = LocalDate.now();
        return date.isBefore(today);
    }
    
    /**
     * Validates that the return date is on or after the departure date.
     * 
     * @param departureDateStr The departure date string
     * @param returnDateStr The return date string
     * @return true if return date is valid (on or after departure), false otherwise
     */
    private boolean isReturnAfterDeparture(String departureDateStr, String returnDateStr) {
        if (!isValidDate(departureDateStr) || !isValidDate(returnDateStr)) {
            return false;
        }
        
        LocalDate departureDate = LocalDate.parse(departureDateStr, DATE_FORMAT);
        LocalDate returnDate = LocalDate.parse(returnDateStr, DATE_FORMAT);
        
        // Return date should be on or after departure date (same day return is allowed)
        return !returnDate.isBefore(departureDate);
    }
    
    // Getter methods for testing purposes - verify attributes are set correctly
    public String getDepartureDate() {
        return departureDate;
    }
    
    public String getDepartureAirportCode() {
        return departureAirportCode;
    }
    
    public boolean isEmergencyRowSeating() {
        return emergencyRowSeating;
    }
    
    public String getReturnDate() {
        return returnDate;
    }
    
    public String getDestinationAirportCode() {
        return destinationAirportCode;
    }
    
    public String getSeatingClass() {
        return seatingClass;
    }
    
    public int getAdultPassengerCount() {
        return adultPassengerCount;
    }
    
    public int getChildPassengerCount() {
        return childPassengerCount;
    }
    
    public int getInfantPassengerCount() {
        return infantPassengerCount;
    }
}