# WorldWanderer Flight Search Validation System

## Project Overview
This project implements a flight search validation system for the WorldWanderer travel website. It validates flight search parameters against 11 specific business rules and ensures data integrity before processing flight searches.

**Course:** ISYS3413/ISYS3475/ISYS1118  
**Assignment:** Assignment 4 (Individual)  
**Weight:** 25%  

## Features
- Comprehensive validation of flight search parameters
- Passenger count and ratio validation
- Date format and temporal validation
- Seating class and emergency row restrictions
- Airport code validation
- Full unit test coverage with boundary value testing

## Project Structure
```
WorldWanderer/
├── src/
│   └── flight/
│       └── FlightSearch.java          # Main implementation
├── test/
│   └── flight/
│       └── FlightSearchTest.java      # JUnit 5 test cases
├── lib/                                # External libraries (if any)
├── .gitignore                          # Git ignore configuration
└── README.md                           # This file
```

## Requirements
- Java JDK 8 or higher (recommended: Java 11+)
- JUnit 5 for testing
- Eclipse IDE (or any Java IDE)
- Git for version control

## Installation

### 1. Clone the Repository
```bash
git clone https://github.com/Tushargit20/S4141537-WorldWondererTestCases.git
cd WorldWanderer
```

### 2. Import into Eclipse
1. Open Eclipse IDE
2. File → Import → Existing Projects into Workspace
3. Select the project directory
4. Click Finish

### 3. Configure JUnit 5
1. Right-click project → Properties
2. Java Build Path → Libraries → Classpath
3. Add Library → JUnit → JUnit 5 → Finish

## Running the Tests

### Eclipse IDE
1. Right-click on `FlightSearchTest.java`
2. Select "Run As" → "JUnit Test"
3. View results in JUnit view (should show 12/12 tests passing)

### Command Line
```bash
java -jar junit-platform-console-standalone-1.10.0.jar -cp bin -c flight.FlightSearchTest
```

## Validation Rules

The `runFlightSearch` method validates the following conditions:

1. **Passenger Count:** Total passengers must be between 1 and 9
2. **Children Restrictions:** No children in emergency rows or first class
3. **Infant Restrictions:** No infants in emergency rows or business class
4. **Child-Adult Ratio:** Maximum 2 children per adult
5. **Infant-Adult Ratio:** Maximum 1 infant per adult (lap seating)
6. **Departure Date:** Cannot be in the past
7. **Date Format:** Must be DD/MM/YYYY with strict validation
8. **Return Date:** Must be on or after departure date
9. **Seating Classes:** Must be one of: economy, premium economy, business, first
10. **Emergency Row:** Only available in economy class
11. **Airport Codes:** Valid airports only, departure ≠ destination
    - Valid codes: syd, mel, lax, cdg, del, pvg, doh

## Test Coverage

The test suite includes 12 comprehensive test cases:
- **TC01-TC11:** Each validates one specific condition with boundary value testing
- **TC12:** Validates multiple combinations of valid inputs
- **Total Test Data Points:** 26 (boundary cases + valid combinations)

### Test Results
```
Tests run: 12
Failures: 0
Errors: 0
Success rate: 100%
```

## Usage Example

```java
FlightSearch flightSearch = new FlightSearch();

boolean isValid = flightSearch.runFlightSearch(
    "25/12/2025",    // Departure date (DD/MM/YYYY)
    "syd",           // Departure airport code
    false,           // Emergency row seating
    "27/12/2025",    // Return date (DD/MM/YYYY)
    "mel",           // Destination airport code
    "economy",       // Seating class
    2,               // Adult passengers
    1,               // Child passengers
    0                // Infant passengers
);

if (isValid) {
    // Search parameters are valid, proceed with flight search
    System.out.println("Flight search validated successfully");
} else {
    // Invalid parameters, show error to user
    System.out.println("Invalid search parameters");
}
```

## API Documentation

### `runFlightSearch` Method

**Parameters:**
- `departureDate` (String): Departure date in DD/MM/YYYY format
- `departureAirportCode` (String): Three-letter airport code for departure
- `emergencyRowSeating` (boolean): Whether emergency row seating is requested
- `returnDate` (String): Return date in DD/MM/YYYY format
- `destinationAirportCode` (String): Three-letter airport code for destination
- `seatingClass` (String): Class of seating (lowercase)
- `adultPassengerCount` (int): Number of adult passengers (18+ years)
- `childPassengerCount` (int): Number of child passengers (2-11 years)
- `infantPassengerCount` (int): Number of infant passengers (<2 years)

**Returns:**
- `boolean`: true if all parameters are valid, false otherwise

**Behavior:**
- If validation succeeds: All class attributes are initialized with the provided values
- If validation fails: No attributes are modified, returns false immediately

## Development Guidelines

### Code Style
- Comprehensive JavaDoc comments for all public methods
- Clear, descriptive variable names
- Consistent indentation (4 spaces)
- Maximum line length: 100 characters

### Testing Strategy
- Boundary value analysis for all numeric conditions
- Equivalence partitioning for categorical inputs
- Both positive and negative test cases
- Verify both return values and attribute initialization

