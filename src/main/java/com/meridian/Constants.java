package com.meridian;

import java.util.*;
import java.util.regex.Pattern;  

//CONSTANTS
public final class Constants {

    private Constants() {}   // prevents anyone from creating an instance

    //REGEX PATTERNS
    public static final String DATE_PATTERN           = "^(\\d{4}-\\d{2}-\\d{2}|\\d{4}\\.\\d{2}\\.\\d{2}|\\d{2}/\\d{2}/\\d{4}|\\d{2}-\\d{2}-\\d{4})$";
    public static final String TRADE_PATTERN          = "^TRD-[0-9A-Fa-f]{10}$";
    public static final String IS_STRING_FLOAT_OR_INT = "^-?\\d+(\\.\\d+)?$";
    public static final String IS_STRING_INT          = "^-?\\d+$"; 
    public static final String ISO_DATE              = "^(\\d{4}-\\d{2}-\\d{2})$";

    public static final Pattern DASH_OR_SLASH         = Pattern.compile("^(\\d{2}-\\d{2}-\\d{4}|\\d{2}/\\d{2}/\\d{4})$");
    public static final Pattern DOT_DATE              = Pattern.compile("^(\\d{4}\\.\\d{2}\\.\\d{2})$");
    public static final Pattern ISO_DATES_PATTERN_OBJ = Pattern.compile("^(\\d{4}-\\d{2}-\\d{2})$");

    //BOUNDARIES 
    public static final double MAX_PRICE              = 499.0;
    public static final double MIN_PRICE              = 10.0; 
    public static final int MIN_QTY                   = 100;
    public static final int MAX_QTY                   = 50_000;

    public static final Map<String, String> INSTRUMENT_ID_TO_TYPE = Map.ofEntries(
    Map.entry("MRCX", "Equity"),
    Map.entry("ALTF", "Equity"),
    Map.entry("VNTS", "Equity"),
    Map.entry("CRWD", "Equity"),
    Map.entry("IGTC", "ETF"),
    Map.entry("SLRS", "ETF"),
    Map.entry("NXCM", "Bond"),
    Map.entry("PNTP", "Bond"),
    Map.entry("HLWS", "Equity"),
    Map.entry("RDST", "Equity"),
    Map.entry("ORNM", "ETF"),
    Map.entry("BLHV", "Bond"),
    Map.entry("EVST", "Equity"),
    Map.entry("CLRG", "Equity"),
    Map.entry("TRNF", "Bond"),
    Map.entry("STRM", "ETF"),
    Map.entry("ATLS", "Equity"),
    Map.entry("CLBN", "Equity"),
    Map.entry("WGTS", "Bond"),
    Map.entry("FRVW", "ETF"),
    Map.entry("MXCP", "Equity"),
    Map.entry("BRCX", "Bond"),
    Map.entry("GLDT", "ETF"),
    Map.entry("SLVR", "ETF"),
    Map.entry("CPXT", "Equity"),
    Map.entry("DRVX", "Bond"),
    Map.entry("INFX", "Equity"),
    Map.entry("TRDX", "ETF"),
    Map.entry("FNDX", "Bond"),
    Map.entry("ANLX", "Equity")
    );

    //MASTER REFERENCE CONSTANTS
    //Set over array b/c arr is mutable whereas Set.of is immutable AND because Set has the contains method --> fast an easy lookup
    public static final Set<String> INSTRUMENT_TYPES    = Set.of("Equity", "ETF", "Bond");
    public static final Set<String> INSTRUMENT_STATUSES = Set.of("SETTLED", "PENDING", "REJECTED", "CANCELLED", "EXECUTED");

    //CANNOT USE SET.OF HERE BECAUSE IT REQUIRES AN EXPLICIT LISTING OF THE VALUES AND HERE I WANT TO SIMPLY CALL keySet()
    public static final Set<String> INSTRUMENT_IDS      = INSTRUMENT_ID_TO_TYPE.keySet();

    //FIELDS
    public static final List<String> FIELDS = List.of(
        "trade_id", "instrument_id", "instrument_type", "trade_date",
        "buyer", "seller", "quantity", "price", "trade_status"
    );

    //ERROR TYPES
    public static final List<String> ERROR_TYPES = List.of(
    "missing_trade_id",
    "invalid_trade_id_format",
    "duplicate_trade_id",
    "missing_instrument_id",
    "unknown_instrument_id",
    "invalid_date_format",
    "invalid_dates",
    "missing_trade_status",
    "unknown_status_type",
    "missing_buyer",
    "missing_seller",
    "missing_quantity",
    "missing_instrument_type",
    "missing_trade_date",
    "missing_price",
    "invalid_quantity",
    "invalid_price",
    "negative_price",
    "price_outOf_range",
    "quantity_outOf_range",
    "self_trades",
    "instrId_instrType_misMatch",
    "non_iso_dates"
    );
}