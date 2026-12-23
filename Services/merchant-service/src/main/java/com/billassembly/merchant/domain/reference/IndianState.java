package com.billassembly.merchant.domain.reference;

import java.util.Arrays;
import java.util.Optional;

public enum IndianState implements CodedEnum {

    JK("01", "JK", "Jammu and Kashmir",                        true),
    HP("02", "HP", "Himachal Pradesh",                         false),
    PB("03", "PB", "Punjab",                                   false),
    CH("04", "CH", "Chandigarh",                               true),
    UK("05", "UK", "Uttarakhand",                              false),
    HR("06", "HR", "Haryana",                                  false),
    DL("07", "DL", "Delhi",                                    true),
    RJ("08", "RJ", "Rajasthan",                                false),
    UP("09", "UP", "Uttar Pradesh",                            false),
    BR("10", "BR", "Bihar",                                    false),
    SK("11", "SK", "Sikkim",                                   false),
    AR("12", "AR", "Arunachal Pradesh",                        false),
    NL("13", "NL", "Nagaland",                                 false),
    MN("14", "MN", "Manipur",                                  false),
    MZ("15", "MZ", "Mizoram",                                  false),
    TR("16", "TR", "Tripura",                                  false),
    ML("17", "ML", "Meghalaya",                                false),
    AS("18", "AS", "Assam",                                    false),
    WB("19", "WB", "West Bengal",                              false),
    JH("20", "JH", "Jharkhand",                                false),
    OD("21", "OD", "Odisha",                                   false),
    CG("22", "CG", "Chhattisgarh",                             false),
    MP("23", "MP", "Madhya Pradesh",                           false),
    GJ("24", "GJ", "Gujarat",                                  false),
    DH("26", "DH", "Dadra and Nagar Haveli and Daman and Diu", true),
    MH("27", "MH", "Maharashtra",                              false),
    KA("29", "KA", "Karnataka",                                false),
    GA("30", "GA", "Goa",                                      false),
    LD("31", "LD", "Lakshadweep",                              true),
    KL("32", "KL", "Kerala",                                   false),
    TN("33", "TN", "Tamil Nadu",                               false),
    PY("34", "PY", "Puducherry",                               true),
    AN("35", "AN", "Andaman and Nicobar Islands",              true),
    TS("36", "TS", "Telangana",                                false),
    AP("37", "AP", "Andhra Pradesh",                           false),
    LA("38", "LA", "Ladakh",                                   true);

    private final String gstCode;
    private final String shortCode;
    private final String displayName;
    private final boolean unionTerritory;

    IndianState(String gstCode, String shortCode, String displayName, boolean unionTerritory) {
        this.gstCode = gstCode;
        this.shortCode = shortCode;
        this.displayName = displayName;
        this.unionTerritory = unionTerritory;
    }

    @Override public String code() { return shortCode; }
    public String gstCode() { return gstCode; }
    public String displayName() { return displayName; }
    public boolean unionTerritory() { return unionTerritory; }

    public static Optional<IndianState> fromGstCode(String gstCode) {
        return Arrays.stream(values()).filter(s -> s.gstCode.equals(gstCode)).findFirst();
    }
}
