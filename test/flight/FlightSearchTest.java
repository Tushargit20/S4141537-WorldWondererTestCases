package flight;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * JUnit test class for FlightSearch functionality.
 * Tests all 11 conditions with boundary value testing.
 * Each test validates both the return value and attribute initialization.
 * 
 * @author Student
 * @version 1.0
 */
public class FlightSearchTest {
    
    private FlightSearch flightSearch;
    private String validFutureDate;
    private String validReturnDate;
    
    /**
     * Setup method to initialize test objects before each test.
     * Creates valid default dates based on current date.
     */
    @BeforeEach
    public void setUp() {
        flightSearch = new FlightSearch();
        
        // Generate valid future dates dynamically to avoid date-related test failures
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate dayAfterTomorrow = LocalDate.now().plusDays(2);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        validFutureDate = tomorrow.format(formatter);
        validReturnDate = dayAfterTomorrow.format(formatter);
    }
    
    /**
     * Test Case 1: Total passenger count validation
     * Condition: Total passengers must be between 1 and 9
     */
    @Test
    @DisplayName("TC01: Total Passenger Count - Boundary Values")
    public void testTotalPassengerCount() {
        // Test Data 1: Minimum boundary - 1 (0 passengers - invalid)
        boolean result = flightSearch.runFlightSearch(
            validFutureDate, "syd", false,
            validReturnDate, "mel", "economy",
            0, 0, 0  // Total: 0 - below minimum
        );
        assertFalse(result, "Should reject 0 total passengers");
        assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized on failure");
        
        // Test Data 2: Maximum boundary + 1 (10 passengers - invalid)
        result = flightSearch.runFlightSearch(
            validFutureDate, "syd", false,
            validReturnDate, "mel", "economy",
            5, 3, 2  // Total: 10 - above maximum
        );
        assertFalse(result, "Should reject 10 total passengers");
        assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized on failure");
    }
    
    /**
     * Test Case 2: Children in emergency row or first class
     * Condition: Children cannot be in emergency row or first class
     */
    @Test
    @DisplayName("TC02: Children Seating Restrictions")
    public void testChildrenSeatingRestrictions() {
        // Test Data 1: Child in emergency row (invalid)
        boolean result = flightSearch.runFlightSearch(
            validFutureDate, "syd", true,  // Emergency row = true
            validReturnDate, "mel", "economy",
            1, 1, 0  // 1 adult, 1 child
        );
        assertFalse(result, "Should reject children in emergency row");
        assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized on failure");
        
        // Test Data 2: Child in first class (invalid)
        result = flightSearch.runFlightSearch(
            validFutureDate, "syd", false,
            validReturnDate, "mel", "first",  // First class
            1, 1, 0  // 1 adult, 1 child
        );
        assertFalse(result, "Should reject children in first class");
        assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized on failure");
    }
    
    /**
     * Test Case 3: Infants in emergency row or business class
     * Condition: Infants cannot be in emergency row or business class
     */
    @Test
    @DisplayName("TC03: Infant Seating Restrictions")
    public void testInfantSeatingRestrictions() {
        // Test Data 1: Infant in emergency row (invalid)
        boolean result = flightSearch.runFlightSearch(
            validFutureDate, "syd", true,  // Emergency row = true
            validReturnDate, "mel", "economy",
            1, 0, 1  // 1 adult, 1 infant
        );
        assertFalse(result, "Should reject infants in emergency row");
        assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized on failure");
        
        // Test Data 2: Infant in business class (invalid)
        result = flightSearch.runFlightSearch(
            validFutureDate, "syd", false,
            validReturnDate, "mel", "business",  // Business class
            1, 0, 1  // 1 adult, 1 infant
        );
        assertFalse(result, "Should reject infants in business class");
        assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized on failure");
    }
    
    /**
     * Test Case 4: Child-to-adult ratio
     * Condition: Maximum 2 children per adult
     */
    @Test
    @DisplayName("TC04: Child to Adult Ratio")
    public void testChildToAdultRatio() {
        // Test Data 1: Exactly 2 children per adult (valid boundary)
        boolean result = flightSearch.runFlightSearch(
            validFutureDate, "syd", false,
            validReturnDate, "mel", "economy",
            2, 4, 0  // 2 adults, 4 children (ratio exactly 2:1)
        );
        assertTrue(result, "Should accept 2 children per adult");
        assertEquals(2, flightSearch.getAdultPassengerCount(), "Adult count should be initialized");
        assertEquals(4, flightSearch.getChildPassengerCount(), "Child count should be initialized");
        
        // Reset for next test
        setUp();
        
        // Test Data 2: More than 2 children per adult (invalid)
        result = flightSearch.runFlightSearch(
            validFutureDate, "syd", false,
            validReturnDate, "mel", "economy",
            1, 3, 0  // 1 adult, 3 children (ratio 3:1 - exceeds limit)
        );
        assertFalse(result, "Should reject more than 2 children per adult");
        assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized on failure");
    }
    
    /**
     * Test Case 5: Infant-to-adult ratio
     * Condition: Maximum 1 infant per adult
     */
    @Test
    @DisplayName("TC05: Infant to Adult Ratio")
    public void testInfantToAdultRatio() {
        // Test Data 1: Exactly 1 infant per adult (valid boundary)
        boolean result = flightSearch.runFlightSearch(
            validFutureDate, "syd", false,
            validReturnDate, "mel", "economy",
            2, 0, 2  // 2 adults, 2 infants (ratio exactly 1:1)
        );
        assertTrue(result, "Should accept 1 infant per adult");
        assertEquals(2, flightSearch.getAdultPassengerCount(), "Adult count should be initialized");
        assertEquals(2, flightSearch.getInfantPassengerCount(), "Infant count should be initialized");
        
        // Reset for next test
        setUp();
        
        // Test Data 2: More than 1 infant per adult (invalid)
        result = flightSearch.runFlightSearch(
            validFutureDate, "syd", false,
            validReturnDate, "mel", "economy",
            1, 0, 2  // 1 adult, 2 infants (ratio 2:1 - exceeds limit)
        );
        assertFalse(result, "Should reject more than 1 infant per adult");
        assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized on failure");
    }
    
    /**
     * Test Case 6: Departure date validation
     * Condition: Date must not be in the past
     */
    @Test
    @DisplayName("TC06: Departure Date Not in Past")
    public void testDepartureDateNotInPast() {
        // Test Data 1: Yesterday's date (invalid - in the past)
        LocalDate yesterday = LocalDate.now().minusDays(1);
        String pastDate = yesterday.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        
        boolean result = flightSearch.runFlightSearch(
            pastDate, "syd", false,  // Past departure date
            validReturnDate, "mel", "economy",
            1, 0, 0
        );
        assertFalse(result, "Should reject past departure date");
        assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized on failure");
        
        // Test Data 2: Today's date (valid boundary - acceptable)
        String todayDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String futureReturn = LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        
        result = flightSearch.runFlightSearch(
            todayDate, "syd", false,  // Today as departure
            futureReturn, "mel", "economy",
            1, 0, 0
        );
        assertTrue(result, "Should accept today as departure date");
        assertEquals(todayDate, flightSearch.getDepartureDate(), "Today's date should be initialized");
    }
    
    /**
     * Test Case 7: Date format validation
     * Condition: Dates must be in DD/MM/YYYY format and valid
     */
    @Test
    @DisplayName("TC07: Date Format Validation")
    public void testDateFormatValidation() {
        // Test Data 1: Invalid day (32nd day doesn't exist in any month)
        boolean result = flightSearch.runFlightSearch(
            "32/01/2026", "syd", false,  // Invalid - day 32 doesn't exist
            validReturnDate, "mel", "economy",
            1, 0, 0
        );
        assertFalse(result, "Should reject invalid day (32)");
        assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized on failure");
        
        // Test Data 2: Invalid date (31st April - April only has 30 days)
        result = flightSearch.runFlightSearch(
            "31/04/2026", "syd", false,  // Invalid - April has only 30 days
            "01/05/2026", "mel", "economy",
            1, 0, 0
        );
        assertFalse(result, "Should reject 31st April (April has only 30 days)");
        assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized on failure");
    }
    
    /**
     * Test Case 8: Return date validation
     * Condition: Return date cannot be before departure date
     */
    @Test
    @DisplayName("TC08: Return Date After Departure")
    public void testReturnDateAfterDeparture() {
        // Test Data 1: Same day return (valid boundary - acceptable)
        boolean result = flightSearch.runFlightSearch(
            validFutureDate, "syd", false,
            validFutureDate, "mel", "economy",  // Same day return
            1, 0, 0
        );
        assertTrue(result, "Should accept same-day return");
        assertEquals(validFutureDate, flightSearch.getReturnDate(), "Same-day return should be initialized");
        
        // Reset for next test
        setUp();
        
        // Test Data 2: Return before departure (invalid)
        LocalDate futureDate = LocalDate.now().plusDays(5);
        LocalDate earlierDate = LocalDate.now().plusDays(3);
        String futureDateStr = futureDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String earlierDateStr = earlierDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        
        result = flightSearch.runFlightSearch(
            futureDateStr, "syd", false,  // Later departure
            earlierDateStr, "mel", "economy",  // Earlier return - invalid
            1, 0, 0
        );
        assertFalse(result, "Should reject return date before departure");
        assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized on failure");
    }
    
    /**
     * Test Case 9: Seating class validation
     * Condition: Must be valid seating class
     */
    @Test
    @DisplayName("TC09: Valid Seating Classes")
    public void testValidSeatingClasses() {
        // Test Data 1: Valid seating class - "premium economy"
        boolean result = flightSearch.runFlightSearch(
            validFutureDate, "syd", false,
            validReturnDate, "mel", "premium economy",
            1, 0, 0
        );
        assertTrue(result, "Should accept 'premium economy' class");
        assertEquals("premium economy", flightSearch.getSeatingClass(), "Seating class should be initialized");
        
        // Reset for next test
        setUp();
        
        // Test Data 2: Invalid seating class - "executive"
        result = flightSearch.runFlightSearch(
            validFutureDate, "syd", false,
            validReturnDate, "mel", "executive",  // Invalid class name
            1, 0, 0
        );
        assertFalse(result, "Should reject invalid seating class 'executive'");
        assertNull(flightSearch.getSeatingClass(), "Attributes should not be initialized on failure");
    }
    
    /**
     * Test Case 10: Emergency row only in economy
     * Condition: Emergency row seating only available in economy class
     */
    @Test
    @DisplayName("TC10: Emergency Row Only in Economy")
    public void testEmergencyRowOnlyInEconomy() {
        // Test Data 1: Emergency row in economy (valid)
        boolean result = flightSearch.runFlightSearch(
            validFutureDate, "syd", true,  // Emergency row requested
            validReturnDate, "mel", "economy",  // Economy class
            1, 0, 0
        );
        assertTrue(result, "Should accept emergency row in economy class");
        assertTrue(flightSearch.isEmergencyRowSeating(), "Emergency row should be set");
        assertEquals("economy", flightSearch.getSeatingClass(), "Economy class should be set");
        
        // Reset for next test
        setUp();
        
        // Test Data 2: Emergency row in business class (invalid)
        result = flightSearch.runFlightSearch(
            validFutureDate, "syd", true,  // Emergency row requested
            validReturnDate, "mel", "business",  // Business class - invalid combo
            1, 0, 0
        );
        assertFalse(result, "Should reject emergency row in non-economy class");
        assertNull(flightSearch.getSeatingClass(), "Attributes should not be initialized on failure");
    }
    
    /**
     * Test Case 11: Airport code validation
     * Condition: Valid airports and different departure/destination
     */
    @Test
    @DisplayName("TC11: Airport Code Validation")
    public void testAirportCodeValidation() {
        // Test Data 1: Invalid airport code - "jfk" not in list
        boolean result = flightSearch.runFlightSearch(
            validFutureDate, "jfk", false,  // Invalid airport code
            validReturnDate, "mel", "economy",
            1, 0, 0
        );
        assertFalse(result, "Should reject invalid airport code 'jfk'");
        assertNull(flightSearch.getDepartureAirportCode(), "Attributes should not be initialized on failure");
        
        // Test Data 2: Same departure and destination (invalid)
        result = flightSearch.runFlightSearch(
            validFutureDate, "syd", false,
            validReturnDate, "syd", "economy",  // Same as departure
            1, 0, 0
        );
        assertFalse(result, "Should reject same departure and destination airport");
        assertNull(flightSearch.getDepartureAirportCode(), "Attributes should not be initialized on failure");
    }
    
    /**
     * Test Case 12: All valid inputs
     * Condition: Test with multiple combinations of valid inputs
     */
    @Test
    @DisplayName("TC12: All Valid Inputs - Multiple Combinations")
    public void testAllValidInputs() {
        // Test Data 1: Economy class with mixed passengers
        boolean result = flightSearch.runFlightSearch(
            validFutureDate, "syd", false,
            validReturnDate, "lax", "economy",
            2, 3, 1  // 2 adults, 3 children (within ratio), 1 infant (within ratio)
        );
        assertTrue(result, "Should accept all valid inputs - combination 1");
        assertEquals(validFutureDate, flightSearch.getDepartureDate());
        assertEquals("syd", flightSearch.getDepartureAirportCode());
        assertFalse(flightSearch.isEmergencyRowSeating());
        assertEquals(validReturnDate, flightSearch.getReturnDate());
        assertEquals("lax", flightSearch.getDestinationAirportCode());
        assertEquals("economy", flightSearch.getSeatingClass());
        assertEquals(2, flightSearch.getAdultPassengerCount());
        assertEquals(3, flightSearch.getChildPassengerCount());
        assertEquals(1, flightSearch.getInfantPassengerCount());
        
        // Reset for next test
        setUp();
        
        // Test Data 2: Business class with adults only
        result = flightSearch.runFlightSearch(
            validFutureDate, "mel", false,
            validReturnDate, "cdg", "business",
            3, 0, 0  // 3 adults only (no restrictions)
        );
        assertTrue(result, "Should accept all valid inputs - combination 2");
        assertEquals("mel", flightSearch.getDepartureAirportCode());
        assertEquals("cdg", flightSearch.getDestinationAirportCode());
        assertEquals("business", flightSearch.getSeatingClass());
        assertEquals(3, flightSearch.getAdultPassengerCount());
        assertEquals(0, flightSearch.getChildPassengerCount());
        assertEquals(0, flightSearch.getInfantPassengerCount());
        
        // Reset for next test
        setUp();
        
        // Test Data 3: Premium economy with children
        result = flightSearch.runFlightSearch(
            validFutureDate, "del", false,
            validReturnDate, "pvg", "premium economy",
            2, 2, 0  // 2 adults, 2 children (ratio 1:1, within limit)
        );
        assertTrue(result, "Should accept all valid inputs - combination 3");
        assertEquals("del", flightSearch.getDepartureAirportCode());
        assertEquals("pvg", flightSearch.getDestinationAirportCode());
        assertEquals("premium economy", flightSearch.getSeatingClass());
        assertEquals(2, flightSearch.getAdultPassengerCount());
        assertEquals(2, flightSearch.getChildPassengerCount());
        
        // Reset for next test
        setUp();
        
        // Test Data 4: First class with adults only
        result = flightSearch.runFlightSearch(
            validFutureDate, "doh", false,
            validReturnDate, "syd", "first",
            2, 0, 0  // 2 adults in first class (no children/infants)
        );
        assertTrue(result, "Should accept all valid inputs - combination 4");
        assertEquals("doh", flightSearch.getDepartureAirportCode());
        assertEquals("syd", flightSearch.getDestinationAirportCode());
        assertEquals("first", flightSearch.getSeatingClass());
        assertEquals(2, flightSearch.getAdultPassengerCount());
        assertEquals(0, flightSearch.getChildPassengerCount());
        assertEquals(0, flightSearch.getInfantPassengerCount());
    }
}