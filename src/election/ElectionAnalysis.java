package election;

/* 
 * Election Analysis class which parses past election data for the house/senate
 * in csv format, and implements methods which can return information about candidates
 * and nationwide election results. 
 * 
 * It stores the election data by year, state, then election using nested linked structures.
 * 
 * The years field is a Singly linked list of YearNodes.
 * 
 * Each YearNode has a states Circularly linked list of StateNodes
 * 
 * Each StateNode has its own singly linked list of ElectionNodes, which are elections
 * that occured in that state, in that year.
 * 
 * This structure allows information about elections to be stored, by year and state.
 * 
 * @author Colin Sullivan
 */
public class ElectionAnalysis {

    // Reference to the front of the Years SLL
    private YearNode years;

    public YearNode years() {
        return years;
    }

    /*
     * Read through the lines in the given elections CSV file
     * 
     * Loop Though lines with StdIn.hasNextLine()
     * 
     * Split each line with:
     * String[] split = StdIn.readLine().split(",");
     * Then access the Year Name with split[4]
     * 
     * For each year you read, search the years Linked List
     * -If it is null, insert a new YearNode with the read year
     * -If you find the target year, skip (since it's already inserted)
     * 
     * If you don't find the read year:
     * -Insert a new YearNode at the end of the years list with the corresponding year.
     * 
     * @param file String filename to parse, in csv format.
     */
    public void readYears(String file) {
		// WRITE YOUR CODE HERE
      StdIn.setFile(file);

      while (StdIn.hasNextLine()) {
        String[] split = StdIn.readLine().split(","); 
        int yearName = Integer.parseInt(split[4]);

        if (years == null) {
          years = new YearNode(yearName); //adds first year node to list
        }
        else {
          YearNode ptr = years; //reference front of years list

          while (ptr.getNext() != null && ptr.getYear() != yearName) { 
            ptr = ptr.getNext(); //traverses list, would stop if it finds the current year name
          }

          if (ptr.getYear() != yearName) { //if the current year never gets found, ptr references last node
            ptr.setNext(new YearNode(yearName)); //add year node to end of list
          }
        }
      }
        
    }

    /*
     * Read through the lines in the given elections CSV file
     * 
     * Loop Though lines with StdIn.hasNextLine()
     * 
     * Split each line with:
     * String[] split = StdIn.readLine().split(",");
     * Then access the State Name with split[1] and the year with split[4]
     * 
     * For each line you read, search the years Linked List for the given year.
     * 
     * In that year, search the states list. If the target state exists, continue
     * onto the next csv line. Else, insert a new state node at the END of that year's
     * states list (aka that years "states" reference will now point to that new node).
     * Remember the states list is circularly linked.
     * 
     * @param file String filename to parse, in csv format.
     */
    public void readStates(String file) {
		// WRITE YOUR CODE HERE
        StdIn.setFile(file);

        while (StdIn.hasNextLine()) {
          String[] split = StdIn.readLine().split(",");
          int year = Integer.parseInt(split[4]);
          String state = split[1]; //state name
          YearNode yearPtr = years; //reference to front of year list

          while (yearPtr != null && yearPtr.getYear() != year) {
            yearPtr = yearPtr.getNext(); //stops at correct year
          }

          if (yearPtr != null) {
            StateNode states = yearPtr.getStates(); //reference to end of state list inside year node

            if (states == null) { //if state list is empty
              StateNode newStateNode = new StateNode(state, null);
              newStateNode.setNext(newStateNode); //points to itself, making it a CLL
              yearPtr.setStates(newStateNode);
            }
            else {
              StateNode statePtr = states;
              boolean stateFound = false;

              do {
                if (statePtr.getStateName().equals(state)) {
                  stateFound = true;
                  break; //state already in the list
                }
                statePtr = statePtr.getNext();
              } while (statePtr != states);

              if (!stateFound) {
                StateNode newStateNode = new StateNode(state, states.getNext());
                states.setNext(newStateNode); //set old last node to point to new node
                yearPtr.setStates(newStateNode);
              }

              
            }
          }
        }
      }
    

    /*
     * Read in Elections from a given CSV file, and insert them in the
     * correct states list, inside the correct year node.
     * 
     * Each election has a unique ID, so multiple people (lines) can be inserted
     * into the same ElectionNode in a single year & state.
     * 
     * Before we insert the candidate, we should check that they dont exist already.
     * If they do exist, instead modify their information new data.
     * 
     * The ElectionNode class contains addCandidate() and modifyCandidate() methods for you to use.
     * 
     * @param file String filename of CSV to read from
     */
    public void readElections(String file) {
		  // WRITE YOUR CODE HERE
      StdIn.setFile(file);

      while (StdIn.hasNextLine()) {
        String line = StdIn.readLine();
        String[] split = line.split(",");
        int raceID = Integer.parseInt(split[0]);
        String stateName = split[1];
        int officeID = Integer.parseInt(split[2]);
        boolean senate = split[3].equals("U.S. Senate");
        int year = Integer.parseInt(split[4]);
        String canName = split[5];
        String party = split[6];
        int votes = Integer.parseInt(split[7]);
        boolean winner = split[8].toLowerCase().equals("true");

        YearNode yearPtr = years;
        while (yearPtr != null && yearPtr.getYear() != year){
          yearPtr = yearPtr.getNext(); //traverse year list for current year
        }

        if (yearPtr != null) { //if year is found
          StateNode statePtr = yearPtr.getStates(); //state list reference from that year
          boolean stateFound = false;

          if (statePtr != null) {
            do { //traverse states for correct state node 
              if (statePtr.getStateName().equals(stateName)) {
                stateFound = true;
                break;
              }
              statePtr = statePtr.getNext();
            } while (statePtr != yearPtr.getStates());
          }

          if (stateFound == true) {
            ElectionNode electionPtr = statePtr.getElections(); //election list reference from that state

            if (electionPtr == null) { //if election list is empty
              ElectionNode newElectionNode = new ElectionNode(); //add first election node and candidate
              newElectionNode.setRaceID(raceID);
              newElectionNode.setoOfficeID(officeID);
              newElectionNode.setSenate(senate);
              newElectionNode.addCandidate(canName, votes, party, winner);
              statePtr.setElections(newElectionNode); //new node is start of election list
            }
            else {
              while (electionPtr.getNext() != null && electionPtr.getRaceID() != raceID) {
                electionPtr = electionPtr.getNext(); //traverse list to find raceID
              }

              if (electionPtr.getRaceID() == raceID) { //if found
                if (electionPtr.isCandidate(canName)) electionPtr.modifyCandidate(canName, votes, party);
                else electionPtr.addCandidate(canName, votes, party, winner);
                //modify existing candidate or add new one
              }
              else {
                ElectionNode newElectionNode = new ElectionNode(); //insert new election node at the end
                newElectionNode.setoOfficeID(officeID);
                newElectionNode.setSenate(senate);
                newElectionNode.addCandidate(canName, votes, party, winner);
                electionPtr.setNext(newElectionNode);
              }
            }
          }
        }
      }
        
    }

    /*
     * DO NOT EDIT
     * 
     * Calls the next method to get the difference in voter turnout between two
     * years
     * 
     * @param int firstYear First year to track
     * 
     * @param int secondYear Second year to track
     * 
     * @param String state State name to track elections in
     * 
     * @return int Change in voter turnout between two years in that state
     */
    public int changeInTurnout(int firstYear, int secondYear, String state) {
        // DO NOT EDIT
        int last = totalVotes(firstYear, state);
        int first = totalVotes(secondYear, state);
        return last - first;
    }

    /*
     * Given a state name, find the total number of votes cast
     * in all elections in that state in the given year and return that number
     * 
     * If no elections occured in that state in that year, return 0
     * 
     * Use the ElectionNode method getVotes() to get the total votes for any single
     * election
     * 
     * @param year The year to track votes in
     * 
     * @param stateName The state to track votes for
     * 
     * @return avg number of votes this state in this year
     */
    public int totalVotes(int year, String stateName) {
      	// WRITE YOUR CODE HERE
        YearNode yearPtr = years; //start at front of years list
        while (yearPtr != null && yearPtr.getYear() != year) {
          yearPtr = yearPtr.getNext(); //traverse to find year node
        }

        if (yearPtr == null) { //if year not found
          return 0;
        }

        StateNode statePtr = yearPtr.getStates(); //search for state
        if (statePtr != null) {
          do {
            if (statePtr.getStateName().equals(stateName)) {
              break; //state found
            }
            statePtr = statePtr.getNext();
          } while (statePtr != yearPtr.getStates()); //loops back to traverse list
        }

        if (statePtr == null || !statePtr.getStateName().equals(stateName)) {
          return 0; //state not found
        }

        ElectionNode electionPtr = statePtr.getElections();
        int totalVotes = 0;

        while (electionPtr != null) { //traverse elections in the state and add votes
          totalVotes += electionPtr.getVotes();
          electionPtr = electionPtr.getNext();
        }


          
      	return totalVotes;
    }

    /*
     * Given a state name and a year, find the average number of votes in that
     * state's elections in the given year
     * 
     * @param year The year to track votes in
     * 
     * @param stateName The state to track votes for
     * 
     * @return avg number of votes this state in this year
     */
    public int averageVotes(int year, String stateName) {
      	// WRITE YOUR CODE HERE
        YearNode yearPtr = years; //start at front of years list
        while (yearPtr != null && yearPtr.getYear() != year) {
          yearPtr = yearPtr.getNext(); //traverse to find year node
        }

        if (yearPtr == null) { //if year not found
          return 0;
        }

        StateNode statePtr = yearPtr.getStates(); //search for state
        if (statePtr != null) {
          do {
            if (statePtr.getStateName().equals(stateName)) {
              break; //state found
            }
            statePtr = statePtr.getNext();
          } while (statePtr != yearPtr.getStates()); //loops back to traverse list
        }

        if (statePtr == null || !statePtr.getStateName().equals(stateName)) {
          return 0; //state not found
        }

        ElectionNode electionPtr = statePtr.getElections();
        int totalVotes = 0;
        int elections = 0; //now keeps count of number of elections

        while (electionPtr != null) {
          totalVotes += electionPtr.getVotes();
          elections++; //increment elections
          electionPtr = electionPtr.getNext();
        }

        if (elections == 0) {
          return 0;
        }
        
          
      	return totalVotes / elections;
    }

    /*
     * Given a candidate name, return the party they FIRST ran with
     * 
     * Search each year node for elections with the given candidate
     * name. Update that party each time you see the candidates name and
     * return the party they FIRST ran with
     * 
     * @param candidateName name to find
     * 
     * @return String party abbreviation
     */
    public String candidatesParty(String candidateName) {
		  // WRITE YOUR CODE HERE
      String party = null;

      YearNode yearPtr = years; //go through year list
      while (yearPtr != null) {
        StateNode statePtr = yearPtr.getStates(); //search each state for elections
        
        if (statePtr != null) {
          do {
            ElectionNode electionPtr = statePtr.getElections();
            
            while (electionPtr != null) {
              if (electionPtr.isCandidate(candidateName)) {
                party = electionPtr.getParty(candidateName); //get candidate's party
              }
              electionPtr = electionPtr.getNext();
            }
            
            statePtr = statePtr.getNext();
          } while (statePtr != yearPtr.getStates());
        }
        yearPtr = yearPtr.getNext();
      }
          
        return party;
    }
}