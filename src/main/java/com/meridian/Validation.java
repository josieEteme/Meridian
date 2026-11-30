package com.meridian; 

import tech.tablesaw.api.*;
import tech.tablesaw.io.csv.*;
import tech.tablesaw.selection.Selection; 
import java.util.*;
import java.util.regex.Pattern;             
import java.io.*;                           
import java.nio.charset.StandardCharsets;   
import java.nio.file.*; 
import org.tinylog.Logger;   

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

//VALIDATION CLASS: Validates csv trade data and isolates clean trades. Clean trade table is passed on to WriteCleanOutput file
public class Validation {

    //CSV PATH
    private Path csvPath = Path.of("meridian_trades_small.csv");

    //FILE-TABLE-CHECKS-OBJECT INSTANTIATION
    private FileTableChecks ftCheck = new FileTableChecks(); 
    
    //ERROR HASHMAP
    public static Map<String, Integer> errorCount = new HashMap<>();

    public Validation(){
        for( String type : Constants.ERROR_TYPES){
                errorCount.put(type, 0);
        }
    }

    //HELPER FUNCTIONS
    //instrID_to_InstrType FUNCTION: Ensures that each instrument id in each row maps to the correct instrument type
    private int countBlank(StringColumn col) {
        //ADDED WHITESPACE CHECK AS WELL -> .matchesRegex("^\\s+$")
        return col.countMissing() + col.matchesRegex("^\\s+$").size();
    }

    //FUNCTION: Finds all duplicate trade ids and flags them
    private void flagDuplicateTradeIds(StringColumn tradeIds){
        Set<String> ids = new HashSet<>(); 

        for(String tradeId : tradeIds){
            if(ids.contains(tradeId)){
                errorCount.put("duplicate_trade_id", errorCount.get("duplicate_trade_id")+1); 
            }
            else if(!tradeId.isEmpty()){
               ids.add(tradeId); 
            }
        }
    }

    //FUNCTION: Finds all the corresponding instrument types for each instrument id. Verifies the id maps to the correct instrument type by checking against the hashmap constant --> INSTRUMENT_ID_TO_TYPE
    private Selection instrIDToInstrType(StringColumn validInstrIds, StringColumn instrTypes){

        Selection result = Selection.with(); 

        for(int i = 0; i < validInstrIds.size(); i++){
            String curId = validInstrIds.get(i);
            String curType = instrTypes.get(i);

            if(!curType.isEmpty()){

                if(!curId.isEmpty() && !Constants.INSTRUMENT_IDS.contains(curId)){
                    errorCount.put("unknown_instrument_id", errorCount.get("unknown_instrument_id")+1);
                }

                else if(curId.isEmpty() || curType.equals(Constants.INSTRUMENT_ID_TO_TYPE.get(curId))){
                    result.add(i);
                }
                else if (!curType.equals(Constants.INSTRUMENT_ID_TO_TYPE.get(curId))){
                    errorCount.put("instrId_instrType_misMatch", errorCount.get("instrId_instrType_misMatch")+1);
                }
            }
        }
        return result; 
    }

    //FUNCTION: Performs validation checks, calls helper functions and function ->masterChecks() in private nested class MasterTableChecks to build a table with only clean and validated trades
    public void validate(Path csv_path) throws IOException{

        //CHECK FILE STRUCTURE
        ftCheck.fileErrorChecks(csv_path);
        ftCheck.checkFileRows(csv_path);

        //READ FILE + CREATE TABLESAW OBJ TABLE
        Logger.info("READING csv file: ", csv_path);
        Table table;
        try{
            CsvReadOptions options = CsvReadOptions.builder(csv_path.toFile())
                .columnTypes(name -> ColumnType.STRING) //Load columns as string or text first to avoid an error since rows within coumns are of different types
                .build();

            table = Table.read().usingOptions(options);
        } catch (RuntimeException e) {
            throw new IllegalStateException("Malformed CSV (check quotes, delimiter, row lengths): " + csv_path, e);
        }

        //CHECK TABLE STRUCTURE
        ftCheck.tableStructureChecks(table, csv_path);

        //VALIDATION CHECKS
        int rows = table.rowCount();
        Logger.info("LOADED: {} rows, {} cols from {}", rows, table.columnCount(), csv_path);

        //VARIABLES 
        StringColumn buyer        = table.stringColumn("buyer");
        StringColumn seller       = table.stringColumn("seller");
        StringColumn tradeId      = table.stringColumn("trade_id");
        StringColumn instrId      = table.stringColumn("instrument_id"); 
        StringColumn instrType    = table.stringColumn("instrument_type");
        StringColumn qtyStr       = table.stringColumn("quantity");
        StringColumn priceStr     = table.stringColumn("price");
        StringColumn tradeDates   = table.stringColumn("trade_date");
        StringColumn tradeStatus  = table.stringColumn("trade_status");

        //NOTE: Selection = wrapper around a bitmap, 1s are rows that match the regex, so size() counts the VALID rows.
        Selection validTradeIds   = tradeId.matchesRegex(Constants.TRADE_PATTERN);
        Selection validQuantities = qtyStr.matchesRegex(Constants.IS_STRING_INT);
        Selection validPrices     = priceStr.matchesRegex(Constants.IS_STRING_FLOAT_OR_INT);
        Selection validInstrIds   = instrId.isIn(Constants.INSTRUMENT_IDS);
        Selection validInstrTypes = instrType.isIn(Constants.INSTRUMENT_TYPES);

        Selection ISOdates        = tradeDates.matchesRegex(Constants.ISO_DATE);
        Selection dates           = tradeDates.matchesRegex(Constants.DATE_PATTERN);
        
        //CREATING MULTIPLE SELECTIONS --> WHOSE VALUE TYPES EXIST IN THE MASTER TABLE
        Selection selInstrId      = instrId.isIn(Constants.INSTRUMENT_IDS).or(instrId.isMissing());
        Selection selInstrType    = instrType.isIn(Constants.INSTRUMENT_TYPES);
        Selection selInstrStatus  = tradeStatus.isIn(Constants.INSTRUMENT_STATUSES);

       //VALID PRICE AND QUANTITY ROWS  
       //NOTE: Selection.with() is how you instantiate a new Selection object
        Selection priceNotNeg     = Selection.with();
        Selection priceInRange    = Selection.with();
        Selection qtyInRange      = Selection.with(); 

        //NOTE: The reason why I am looping through each col in validPrice and validRow is because 
        //doing a an execution on all cols at once to turn them into a "DoubleColumn" requires 
        //the use of table.where() and calling table.where copies the selected rows i.e. the prices and 
        // quantities that match the regex into a smaller table where the rows in this smaller table get re-numbered 
        //and no longer match their index in the original table. This would throw everything off.  

        for (int i : validPrices) {                      
            double p = Double.parseDouble(priceStr.get(i));
            if (p >= 0) priceNotNeg.add(i);
            if (p >= Constants.MIN_PRICE && p <= Constants.MAX_PRICE) priceInRange.add(i);
        }
        for (int i : validQuantities) {
            int q = Integer.parseInt(qtyStr.get(i));
            if (q >= Constants.MIN_QTY && q <= Constants.MAX_QTY) qtyInRange.add(i);
        }

        //FLAG DUPLICATE TRADE IDS
        flagDuplicateTradeIds(tradeId);

        //FLAG MISSING:
        errorCount.put("missing_buyer", countBlank(buyer));
        errorCount.put("missing_seller", countBlank(seller));
        errorCount.put("missing_trade_id", countBlank(tradeId));
        errorCount.put("missing_quantity", countBlank(qtyStr));
        errorCount.put("missing_trade_status", countBlank(tradeStatus));
        errorCount.put("missing_instrument_id", countBlank(instrId));
        errorCount.put("missing_instrument_type", countBlank(instrType));
        errorCount.put("missing_trade_date", countBlank(tradeDates));
        errorCount.put("missing_price", countBlank(priceStr));

        //FLAG NON ISO DATES, INVALID DATE FORMATS, QUANTITIES AND PRICES
        //Invalid = all rows - missing rows - matching rows (blanks are already counted as missing)
        errorCount.put("non_iso_dates", rows - ISOdates.size() - tradeDates.countMissing());
        errorCount.put("invalid_date_format", rows - dates.size() - tradeDates.countMissing());
        errorCount.put("invalid_trade_id_format", rows - validTradeIds.size() - tradeId.countMissing());
        errorCount.put("invalid_quantity", rows -  validQuantities.size() - qtyStr.countMissing());
        errorCount.put("invalid_price", rows - validPrices.size() - priceStr.countMissing());
        

        //FLAG RANGE VIOLATIONS (need numeric columns, built only from rows that match regex IS_STRING
        errorCount.put("negative_price", validPrices.size() - priceNotNeg.size());
        errorCount.put("price_outOf_range", validPrices.size() - priceInRange.size());
        errorCount.put("quantity_outOf_range", validQuantities.size() - qtyInRange.size());

        //FLAG SELF-TRADES
        errorCount.put("self_trades", buyer.isEqualTo(seller).size()); 

        //FLAG INSTRUMENT ID TO INSTRUMENT TYPE MISMATCH
        Selection validIdTypeMappings = instrIDToInstrType(instrId, instrType);

        //FLAGGING UNKNOWN TYPES
        Validation.errorCount.put("unknown_instrument_id", (rows - selInstrId.size()));  
        Validation.errorCount.put("unknown_status_type", rows - selInstrStatus.size() - countBlank(tradeStatus)); 

        //DATE YYYY.MM.DD -> YYYY-MM-DD CONVERSION - AFTER FLAGGING
        DateConversion.convertToISO(table);
        
        //NOTE: .EVAL() is a method that one-pass execution over all rows in a column and returns a selection
        //NOTE:  That one-pass executes the lambda expression and returns true or false for each row where all the mathcing rows in the returned selection are the rows that satisfied the condition i.e. returned true
        Selection validDates = tradeDates.eval(s -> {//Lambda expression: inside these brackets 
        if (Constants.ISO_DATES_PATTERN_OBJ.matcher(s).matches()) {
            try {
                LocalDate.parse(s);
                return true;
            } catch (DateTimeParseException e) {
                errorCount.put("invalid_dates", errorCount.get("invalid_dates") + 1);
                return false;
            }
        }
        else if (Constants.DASH_OR_SLASH.matcher(s).matches()){ 
            String[] p = s.split("[/-]");

            int str1 = Integer.parseInt(p[0]);
            int str2 = Integer.parseInt(p[1]);
            boolean dayFirst   = str1 >= 1 && str1 <= 31 && str2 >= 1 && str2 <= 12;
            boolean monthFirst = str2 >= 1 && str2 <= 31 && str1 >= 1 && str1 <= 12;

            if(!dayFirst && !monthFirst){errorCount.put("invalid_dates", errorCount.get("invalid_dates") + 1);}

            return dayFirst || monthFirst;     
        }
        else { return false;}                      
        });

        //GATHERING CLEAN TRADES
         Selection validTrades = validDates
        .and(validTradeIds)
        .and(validQuantities)
        .and(validPrices)
        .and(priceNotNeg)
        .and(priceInRange)
        .and(qtyInRange)
        .and(validIdTypeMappings)
        .and(selInstrId)
        .and(selInstrType)
        .and(selInstrStatus);

        Table cleanTrades = table.where(validTrades);

        Logger.info("LOADED CLEAN TRADES: {} rows, {} cols after validation checks", cleanTrades.rowCount(), cleanTrades.columnCount()); 

        //CALL WRITE CLEAN OUTPUT
        WriteCleanOutput w = new WriteCleanOutput();
        w.writeOutput(cleanTrades);

    }
}









