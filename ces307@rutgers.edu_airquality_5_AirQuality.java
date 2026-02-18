package quality;

import java.util.ArrayList;

/**
 * This class represents the AirQuality system which populates a hashtable with states and counties 
 * and calculates various statistics related to air quality.
 * 
 * This class is a part of the AirQuality project.
 * 
 * @author Anna Lu
 * @author Srimathi Vadivel
 */

public class AirQuality {

    private State[] states; // hash table used to store states. This HT won't need rehashing.

    /**
     * **DO NOT MODIFY THIS METHOD**
     * Constructor creates a table of size 10.
     */

    public AirQuality () {
        states  = new State[10];
    }     

    /**
     ** *DO NOT MODIFY THIS METHOD**
     * Returns the hash table.
     * @return the value held to represent the hash table
     */
    public State[] getHashTable() {
        return states;
    }
    
    /**
     * 
     * DO NOT UPDATE THIS METHOD
     * 
     * This method populates the hashtable with the information from the inputFile parameter.
     * It is expected to insert a state and then the counties into each state.
     * 
     * Once a state is added, use the load factor to check if a resize of the hash table
     * needs to occur.
     * 
     * @param inputFile A line from the inputFile with the following format:
     * State Name,County Name,AQI,Latitude,Longitude,Pollutant Name,Color
     */

    public void buildTable ( String inputFile ) {
        
        StdIn.setFile(inputFile); // opens the inputFile to be read
        StdIn.readLine();         // skips header
        
        while ( !StdIn.isEmpty() ) {

            String line = StdIn.readLine(); 
            State s = addState( line );
            addCountyAndPollutant(s, line );
        }
    }
    
    /**
     * Inserts a single State into the hash table states.
     * 
     * Note: No duplicate states allowed. If the state is already present, simply
     * return the State object. Otherwise, insert at the front of the list.
     * 
     * @param inputLine A line from the inputFile with the following format:
     * State Name,County Name,AQI,Latitude,Longitude,Pollutant Name,Color
     * 
     * USE: Math.abs("State Name".hashCode()) as the key into the states hash table.
     * USE: hash function as: hash(key) = key % array length
     * 
     * @return the State object if already present in the table or the newly created
     * State object inserted.
     */

    public State addState ( String inputLine ) {
        // Split the input line to get the state name
        String[] tokens = inputLine.split(",");
        String stateName = tokens[0];

        // Compute hash key and index
        int key = Math.abs(stateName.hashCode());
        int index = key % states.length;

        // Check if the state already exists in the hash table
        State current = states[index];
        while (current != null) {
            if (current.getName().equals(stateName)) {
                return current; // State already exists, return it
            }
            current = current.getNext();
        }

        // If state does not exist, create a new State object
        State newState = new State(stateName);

        // Insert it at the front of the linked list
        newState.setNext(states[index]);
        states[index] = newState;

        return newState; // Return the newly created state
    }
    
    /**
     * Returns true if the counties hash table (within State) needs to be resized (re-hashed) 
     *
     * Resize the hash table when (number of counties)/(array size) >= loadFactor
     * 
     * @return true if resizing needs to happen, false otherwise
     */

     public boolean checkCountiesHTLoadFactor ( State state ) {
         // Calculate the current load factor
         double currentLoadFactor = (double) state.getNumberOfCounties() / state.getCounties().length;

         // Check comparison for the state's load factor threshold
         return currentLoadFactor >= state.getLoadFactor();
    }

    /**
     * Resizes (rehashes) the State's counties hashtable by doubling its size.
     * 
     * USE: county.hashCode() as the key into the State's counties hash table.
     */
    public void rehash ( State state ) {
        // Get the current counties hash table and its size
        County[] oldTable = state.getCounties();

        if (oldTable == null || oldTable.length == 0) {
            state.setCounties(new County[2]); // Initialize to size 2 if empty
            return;
        }

        int newSize = oldTable.length * 2; // Double the size of the hash table
        County[] newTable = new County[newSize];

        // Rehash all counties from the old table to the new table
        for (County county : oldTable) {
            while (county != null) {
                County nextCounty = county.getNext(); // Save the next county before rehashing

                // Calculate the new index for this county in the new table
                int newIndex = Math.abs(county.getName().hashCode()) % newSize;

                // Insert the county at the front of the new index in the new table
                county.setNext(newTable[newIndex]);
                newTable[newIndex] = county;

                county = nextCounty; // Move to the next county in the chain
            }
        }

        // Update the State's counties hash table to the new table
        state.setCounties(newTable);
    }

    /**
     * This method:
     * 1) Inserts the county (from the input line) into State, if not already present.
     *    Check the State's counties hash table load factor after inserting. The hash table may need
     *    to be resized.
     *
     * 2) Then inserts the pollutant (from the input line) into County (from the input line), if not already present.
     *    If pollutant is present, update AQI.
     *
     * Note: no duplicate counties in the State.
     * Note: no duplicate pollutants in the County.
     *
     * @param inputLine A line from the inputFile with the following format:
     * State Name,County Name,AQI,Latitude,Longitude,Pollutant Name,Color
     *
     * USE: Math.abs("County Name".hashCode()) as the key into the State's counties hash table.
     * USE: the hash function as: hash(key) = key % array length
     */

    public void addCountyAndPollutant ( State state, String inputLine ) {
        // Split the input line to extract the required data
        String[] tokens = inputLine.split(",");
        String countyName = tokens[1];
        int AQI = Integer.parseInt(tokens[2]);
        double latitude = Double.parseDouble(tokens[3]);
        double longitude = Double.parseDouble(tokens[4]);
        String pollutantName = tokens[5];
        String color = tokens[6];

        // Compute hash key and index for the county
        int key = Math.abs(countyName.hashCode());
        int index = key % state.getCounties().length;

        // Check if the county already exists in the state's counties hash table
        County[] counties = state.getCounties();
        County current = counties[index];
        while (current != null) {
            if (current.getName().equals(countyName)) {
                break; // County found
            }
            current = current.getNext();
        }

        // If county does not exist
        if (current == null) {
            County newCounty = new County(countyName, latitude, longitude, null);
            state.addCounty(newCounty);

            // Check if resizing is required
            if (checkCountiesHTLoadFactor(state)) {
                rehash(state);
            }

            current = newCounty; // Set current to the newly added county
        }

        // Now handle the pollutant
        ArrayList<Pollutant> pollutants = current.getPollutants();
        boolean pollutantFound = false;

        // Check if the pollutant already exists
        for (Pollutant pollutant : pollutants) {
            if (pollutant.getName().equals(pollutantName)) {
                // update the aqi and color
                pollutant.setAQI(AQI);
                pollutant.setColor(color);
                pollutantFound = true;
                break;
            }
        }

        // If pollutant does not exist
        if (!pollutantFound) {
            Pollutant newPollutant = new Pollutant(pollutantName, AQI, color);
            pollutants.add(newPollutant);
        }
    }

    /**
     * Sets states' simple stats AQI for each State in the hash table.
     */
    public void setStatesAQIStats() {
        // Iterate over the hash table of states
        for (State state : states) {
            while (state != null) {
                double totalAQI = 0;
                int countyCount = 0;
                County highestAQICounty = null;
                County lowestAQICounty = null;

                // Initialize variables for highest and lowest average AQI
                double highestAQICountyAvgAQI = Double.MIN_VALUE;
                double lowestAQICountyAvgAQI = Double.MAX_VALUE;

                // Iterate over the counties hash table within the state
                for (County county : state.getCounties()) {
                    while (county != null) {
                        int countyTotalAQI = 0;
                        int pollutantCount = 0;

                        // Iterate over the pollutants in the current county
                        for (Pollutant pollutant : county.getPollutants()) {
                            countyTotalAQI += pollutant.getAQI();
                            pollutantCount++;
                        }

                        if (pollutantCount > 0) {
                            double countyAvgAQI = (double) countyTotalAQI / pollutantCount;
                            totalAQI += countyAvgAQI;
                            countyCount++;

                            // Update the highest AQI county
                            if (countyAvgAQI > highestAQICountyAvgAQI) {
                                highestAQICounty = county;
                                highestAQICountyAvgAQI = countyAvgAQI;
                            }

                            // Update the lowest AQI county
                            if (countyAvgAQI < lowestAQICountyAvgAQI) {
                                lowestAQICounty = county;
                                lowestAQICountyAvgAQI = countyAvgAQI;
                            }
                        }

                        county = county.getNext(); // Move to the next county
                    }
                }

                // Compute and set the average AQI of the state
                if (countyCount > 0) {
                    double stateAvgAQI = totalAQI / countyCount;
                    state.setAvgAQI(stateAvgAQI);
                }

                // Set the highest and lowest AQI counties for the state
                state.setHighestAQI(highestAQICounty);
                state.setLowestAQI(lowestAQICounty);

                state = state.getNext(); // Move to the next state
            }
        }
    }


    /**
     * In this method you will find all the counties within a state that have the same parameter name
     * and above the AQI threshold.
     * 
     * @param stateName The name of the state
     * @param pollutantName The parameter name to filter by
     * @param AQIThreshold The AQI threshold
     * @return ArrayList<County> List of counties that meet the criteria
     */

    public ArrayList<County> meetsThreshold(String stateName, String pollutantName, int AQIThreshold) {
        // List to store matching counties
        ArrayList<County> resultCounties = new ArrayList<>();

        // Iterating over the states hash table
        for (State state : states) {
            while (state != null) {
                if (state.getName().equals(stateName)) { // Match the state name
                    // Iterate over the counties in the state
                    for (County county : state.getCounties()) {
                        while (county != null) {
                            // Iterate over the pollutants in the county
                            for (Pollutant pollutant : county.getPollutants()) {
                                // Check if the pollutant matches the name and aqi exceeds threshold
                                if (pollutant.getName().equals(pollutantName) && pollutant.getAQI() >= AQIThreshold) {
                                    // Add county to the result list
                                    resultCounties.add(county);
                                    break;
                                }
                            }
                            county = county.getNext(); // to the next county
                        }
                    }
                    break; //state found
                }
                state = state.getNext(); // to the next state
            }
        }
        return resultCounties; //the list of counties that meet the criteria
    }

}
