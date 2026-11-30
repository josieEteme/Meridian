package com.meridian;

import org.tinylog.Logger;   
import java.util.*; 
import tech.tablesaw.api.*;
import java.util.regex.Pattern;

//DATE CONVERSION CLASS: Converts ONE date format to proper ISO format: YYYY.MM.DD. --> YYYY-MM-DD 
public class DateConversion {

    //Java has to convert regex plain text into an internal regex program it can use for comparing <--essentially compiling the regex
    //Instead of compiling the regex everytime which is a little expensive. Compiling will happen here--once, using java's object Pattern which is a regex compiling object. 
    public static void convertToISO(Table table){

        StringColumn dates = table.stringColumn("trade_date"); 

        for(int i = 0; i < table.rowCount(); i++){
            
            String curTradeDate = dates.get(i);

            if(Constants.DOT_DATE.matcher(curTradeDate).matches()){
                String newDateFormat = curTradeDate.replace(".","-");
                dates.set(i, newDateFormat);    
            }
        }
    }
}