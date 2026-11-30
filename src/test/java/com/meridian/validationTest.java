package com.meridian;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import tech.tablesaw.api.Table;
import java.io.InputStream;
import java.nio.file.Path;
import javafx.util.Pair;         
import java.io.UncheckedIOException;  
import java.util.*;
import java.io.IOException;


//Test Class: Reads mock data - ALL tests reference the same mock data csv file
public class validationTest {

    //private variables
    private Validation v;
    private Path missing_trades_path            = Path.of("src/test/java/com/meridian/resources/missing_trades.csv");
    private Path outOfRange_trades_path         = Path.of("src/test/java/com/meridian/resources/outOfRange_trades.csv");
    private Path invalid_trades_path            = Path.of("src/test/java/com/meridian/resources/invalid_trades.csv");
    private Path self_trades_path               = Path.of("src/test/java/com/meridian/resources/self_trades.csv");
    private Path duplicate_trades_path          = Path.of("src/test/java/com/meridian/resources/duplicate_trade_id.csv");
    private Path invalid_reference_trades_path  = Path.of("src/test/java/com/meridian/resources/invalid_reference.csv");
    private Path clean_mock_trades_path         = Path.of("src/test/java/com/meridian/resources/clean_mock_trades.csv");

    private List<Pair<String,Integer>> expected; 
    
    //SETUP: To avoid redundancy
    @BeforeEach
    void setUp(){
        v = new Validation();
        expected = new ArrayList<>();
    }

    //TESTS:
    @Test
    void givenMissingFields_whenValidate_thenReturnRowsWithMissing() throws IOException {
        //THIS TEST: Covers all 9 fields
        //GIVEN missing_trades.csv

        //WHEN CALL VALIDATE()
        v.validate(missing_trades_path);

        //CREATING EXPECTED RESULT
        expected.add(new Pair<>("missing_trade_id", 1));
        expected.add(new Pair<>("missing_instrument_id", 1));
        expected.add(new Pair<>("missing_instrument_type", 1));
        expected.add(new Pair<>("missing_trade_date", 1));
        expected.add(new Pair<>("missing_buyer", 1));
        expected.add(new Pair<>("missing_seller", 1));
        expected.add(new Pair<>("missing_quantity", 1));
        expected.add(new Pair<>("missing_price", 1));
        expected.add(new Pair<>("missing_trade_status", 1));


        //ACTUAL RESULT
        List<Pair<String,Integer>> actual = new ArrayList<>(); 

        for(Map.Entry<String, Integer> entry : v.errorCount.entrySet()){
            Pair<String, Integer> curP = new Pair(entry.getKey(), entry.getValue());   
            if(curP.getValue() > 0 && !entry.getKey().equals("instrId_instrType_misMatch")) { //I want to ignore the mismatch because this is only for missing error counts. InstrId in one of the rows maps to a blank instrument type which is techinically a misMatch as instrument type cannot be empty but Im chosing to ignore for this specific unit test
                actual.add(curP); 
            }
        }

        //SORT ACTUAL AND EXPECTED
        actual.sort(Comparator.comparing(Pair::getKey));
        expected.sort(Comparator.comparing(Pair::getKey));

        //THEN ACTUAL AND EXPECTED LISTS SHOULD BE EQUAL
        assertEquals(expected, actual, "Assertion Failed - lists are not equal");
    }

    @Test
    void givenOutOfRangeQuantityPrice_whenValidate_thenReturnRowsOutRange() throws IOException{
        //THIS TEST: Covers price_outofRange,negative_price and quantity_outOf_range
        //GIVEN outOfRange.csv

        //WHEN CALL VALIDATE()
        v.validate(outOfRange_trades_path);

         //CREATING EXPECTED RESULT
        expected.add(new Pair<>("price_outOf_range", 4));      // rows 3-6
        expected.add(new Pair<>("negative_price", 2));          // rows 5-6
        expected.add(new Pair<>("quantity_outOf_range", 4));    // rows 7-10

        //ACTUAL RESULT
        List<Pair<String,Integer>> actual = new ArrayList<>(); 

        for(Map.Entry<String, Integer> entry : v.errorCount.entrySet()){
            Pair<String, Integer> curP = new Pair(entry.getKey(), entry.getValue());   
            if(curP.getValue() > 0) { 
                actual.add(curP); 
            }
        }

        //SORT ACTUAL AND EXPECTED
        actual.sort(Comparator.comparing(Pair::getKey));
        expected.sort(Comparator.comparing(Pair::getKey));

        //THEN ACTUAL AND EXPECTED LISTS SHOULD BE EQUAL
        assertEquals(expected, actual, "Assertion Failed - lists are not equal");
    }

    @Test
    void givenInvalidRows_whenValidate_returnInvalidRowCounts() throws IOException{
        //THIS TEST: Covers invalid_trade_id_format, invalid_date_format, invalid_dates, invalid_quantity, invalid_price
        //GIVEN invalid_rows.csv

        //WHEN CALL VALIDATE
        v.validate(invalid_trades_path);

        //CREATING EXPECTED RESULT
        expected.add(new Pair<>("invalid_trade_id_format", 5));   // rows 1-5,
        expected.add(new Pair<>("invalid_date_format", 4));       // rows 6-9 (wrong shape)
        expected.add(new Pair<>("invalid_dates", 3));             // rows 10-12 (right shape, not a real date)
        expected.add(new Pair<>("non_iso_dates", 5));             
        expected.add(new Pair<>("invalid_quantity", 5));          // rows 13-17
        expected.add(new Pair<>("invalid_price", 5));             // rows 18-22

        //ACTUAL RESULT
        List<Pair<String,Integer>> actual = new ArrayList<>(); 

        for(Map.Entry<String, Integer> entry : v.errorCount.entrySet()){
            Pair<String, Integer> curP = new Pair(entry.getKey(), entry.getValue());   
            if(curP.getValue() > 0) { 
                actual.add(curP); 
            }
        }

        //SORT ACTUAL AND EXPECTED
        actual.sort(Comparator.comparing(Pair::getKey));
        expected.sort(Comparator.comparing(Pair::getKey));

        //THEN ACTUAL AND EXPECTED LISTS SHOULD BE EQUAL
        assertEquals(expected, actual, "Assertion Failed - lists are not equal");
    }

    @Test
    void givenSelfTrades_whenValidate_thenReturnFiveSelfTradeCounts() throws IOException{
        //THIS TEST: Covers self_trades
        //GIVEN self_trades.csv

        //WHEN CALL VALIDATE
        v.validate(self_trades_path);

        //CREATED EXPECTED RESULT
        expected.add(new Pair<>("self_trades", 5));   // rows 1-5

        //ACTUAL RESULT
        List<Pair<String,Integer>> actual = new ArrayList<>(); 

        for(Map.Entry<String, Integer> entry : v.errorCount.entrySet()){
            Pair<String, Integer> curP = new Pair(entry.getKey(), entry.getValue());   
            if(curP.getValue() > 0) { 
                actual.add(curP); 
            }
        }

        //SORT ACTUAL AND EXPECTED
        actual.sort(Comparator.comparing(Pair::getKey));
        expected.sort(Comparator.comparing(Pair::getKey));

        //THEN ACTUAL AND EXPECTED LISTS SHOULD BE EQUAL
        assertEquals(expected, actual, "Assertion Failed - lists are not equal");


    }

    @Test
    void givenDuplicateTrades_whenValidate_thenReturnThreeDupCounts() throws IOException{
        //THIS TEST: Covers duplicate_trade_id
        //GIVEN duplicate_trade.csv

        //WHEN CALL VALIDATE
        v.validate(duplicate_trades_path);

        //CREATED EXPECTED RESULT
        expected.add(new Pair<>("duplicate_trade_id", 2)); //2 because I dont count the first trade as a duplicate

        //ACTUAL RESULT
        List<Pair<String,Integer>> actual = new ArrayList<>(); 

        for(Map.Entry<String, Integer> entry : v.errorCount.entrySet()){
            Pair<String, Integer> curP = new Pair(entry.getKey(), entry.getValue());   
            if(curP.getValue() > 0) { 
                actual.add(curP); 
            }
        }

        //SORT ACTUAL AND EXPECTED
        actual.sort(Comparator.comparing(Pair::getKey));
        expected.sort(Comparator.comparing(Pair::getKey));

        //THEN ACTUAL AND EXPECTED LISTS SHOULD BE EQUAL
        assertEquals(expected, actual, "Assertion Failed - lists are not equal");
    }

    @Test
    void givenInvalidReferences_whenValidate_thenReturnInvalidReferenceCounts() throws IOException{
        //THIS TEST: unknown_instrument_id, instrId_instrType_misMatch, unknown_status_type
        //NOTE: unknown instrument type also gets counted in instrId_instrType_misMatch
        //GIVEN invalid_reference.csv

        //WHEN CALL VALIDATE
        v.validate(invalid_reference_trades_path);

        //CREATED EXPECTED RESULT
        expected.add(new Pair<>("unknown_instrument_id", 1));        // row 1
        expected.add(new Pair<>("instrId_instrType_misMatch", 2));   // rows 2-3
        expected.add(new Pair<>("unknown_status_type", 2));          // rows 4-5
        //ACTUAL RESULT
        List<Pair<String,Integer>> actual = new ArrayList<>(); 

        for(Map.Entry<String, Integer> entry : v.errorCount.entrySet()){
            Pair<String, Integer> curP = new Pair(entry.getKey(), entry.getValue());   
            if(curP.getValue() > 0) { 
                actual.add(curP); 
            }
        }

        //SORT ACTUAL AND EXPECTED
        actual.sort(Comparator.comparing(Pair::getKey));
        expected.sort(Comparator.comparing(Pair::getKey));

        //THEN ACTUAL AND EXPECTED LISTS SHOULD BE EQUAL
        assertEquals(expected, actual, "Assertion Failed - lists are not equal");
    }

    @Test
     void givenCleanData_whenValidate_returnNothing() throws IOException{
        //THIS TEST: Test ALL error_types to catch false positives
        //GIVEN clean_mock_trades.csv

        //WHEN CALL VALIDATE
        v.validate(clean_mock_trades_path);

        //CREATED EXPECTED RESULT
        //expected should remain empty as there are no . in this clean trade csv file

        //ACTUAL RESULT
        List<Pair<String,Integer>> actual = new ArrayList<>(); 

        for(Map.Entry<String, Integer> entry : v.errorCount.entrySet()){
            Pair<String, Integer> curP = new Pair(entry.getKey(), entry.getValue());   
            if(curP.getValue() > 0) { 
                actual.add(curP); 
            }
        }

        //THEN ACTUAL AND EXPECTED LISTS SHOULD BE EQUAL
        assertEquals(expected, actual, "Assertion Failed - lists are not equal");
    }
}