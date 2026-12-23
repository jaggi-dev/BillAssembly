package com.billassembly.merchant.domain.reference;

public enum MerchantCategoryCode implements CodedEnum {

    MCC_4111("4111", "Local and Suburban Commuter Transportation",   "transport", RiskLevel.LOW),
    MCC_4121("4121", "Taxicabs and Limousines",                      "transport", RiskLevel.LOW),
    MCC_4511("4511", "Airlines and Air Carriers",                    "travel", RiskLevel.MEDIUM),
    MCC_4722("4722", "Travel Agencies and Tour Operators",           "travel", RiskLevel.MEDIUM),
    MCC_4814("4814", "Telecommunication Services",                   "utilities", RiskLevel.LOW),
    MCC_4900("4900", "Utilities: Electric, Gas, Water",              "utilities", RiskLevel.LOW),
    MCC_5045("5045", "Computers and Peripheral Equipment",           "retail", RiskLevel.LOW),
    MCC_5200("5200", "Home Supply Warehouse Stores",                 "retail", RiskLevel.LOW),
    MCC_5311("5311", "Department Stores",                            "retail", RiskLevel.LOW),
    MCC_5411("5411", "Grocery Stores and Supermarkets",              "retail", RiskLevel.LOW),
    MCC_5533("5533", "Automotive Parts and Accessories Stores",      "retail", RiskLevel.LOW),
    MCC_5541("5541", "Service Stations (fuel)",                      "retail", RiskLevel.LOW),
    MCC_5651("5651", "Family Clothing Stores",                       "retail", RiskLevel.LOW),
    MCC_5691("5691", "Men's and Women's Clothing Stores",            "retail", RiskLevel.LOW),
    MCC_5722("5722", "Household Appliance Stores",                   "retail", RiskLevel.LOW),
    MCC_5732("5732", "Electronics Stores",                           "retail", RiskLevel.MEDIUM),
    MCC_5812("5812", "Eating Places and Restaurants",                "food", RiskLevel.LOW),
    MCC_5814("5814", "Fast Food Restaurants",                        "food", RiskLevel.LOW),
    MCC_5815("5815", "Digital Goods: Books, Movies, Music",          "digital", RiskLevel.MEDIUM),
    MCC_5816("5816", "Digital Goods: Games",                         "digital", RiskLevel.MEDIUM),
    MCC_5817("5817", "Digital Goods: Applications",                  "digital", RiskLevel.MEDIUM),
    MCC_5912("5912", "Drug Stores and Pharmacies",                   "health", RiskLevel.MEDIUM),
    MCC_5921("5921", "Package Stores: Beer, Wine and Liquor",        "restricted", RiskLevel.HIGH),
    MCC_5942("5942", "Book Stores",                                  "retail", RiskLevel.LOW),
    MCC_5944("5944", "Jewelry, Watch and Silverware Stores",         "retail", RiskLevel.MEDIUM),
    MCC_5977("5977", "Cosmetic Stores",                              "retail", RiskLevel.LOW),
    MCC_5992("5992", "Florists",                                     "retail", RiskLevel.LOW),
    MCC_5993("5993", "Cigar Stores and Stands",                      "restricted", RiskLevel.HIGH),
    MCC_5999("5999", "Miscellaneous and Specialty Retail Stores",    "retail", RiskLevel.MEDIUM),
    MCC_6300("6300", "Insurance Sales and Premiums",                 "financial", RiskLevel.MEDIUM),
    MCC_7011("7011", "Hotels and Lodging",                           "travel", RiskLevel.LOW),
    MCC_7230("7230", "Beauty and Barber Shops",                      "services", RiskLevel.LOW),
    MCC_7372("7372", "Computer Programming and Data Processing",     "services", RiskLevel.LOW),
    MCC_7399("7399", "Business Services (not elsewhere classified)", "services", RiskLevel.MEDIUM),
    MCC_7832("7832", "Motion Picture Theaters",                      "entertainment", RiskLevel.LOW),
    MCC_7995("7995", "Betting and Gambling",                         "restricted", RiskLevel.HIGH),
    MCC_7997("7997", "Clubs and Fitness Centers",                    "entertainment", RiskLevel.LOW),
    MCC_8011("8011", "Doctors and Physicians",                       "health", RiskLevel.LOW),
    MCC_8021("8021", "Dentists and Orthodontists",                   "health", RiskLevel.LOW),
    MCC_8062("8062", "Hospitals",                                    "health", RiskLevel.LOW),
    MCC_8220("8220", "Colleges and Universities",                    "education", RiskLevel.LOW),
    MCC_8299("8299", "Schools and Educational Services",             "education", RiskLevel.LOW),
    MCC_8398("8398", "Charitable and Social Service Organizations",  "non_profit", RiskLevel.MEDIUM);

    private final String code;
    private final String description;
    private final String category;
    private final RiskLevel riskLevel;

    MerchantCategoryCode(String code, String description, String category, RiskLevel riskLevel) {
        this.code = code;
        this.description = description;
        this.category = category;
        this.riskLevel = riskLevel;
    }

    @Override public String code() { return code; }
    public String description() { return description; }
    public String category() { return category; }
    public RiskLevel riskLevel() { return riskLevel; }
}
