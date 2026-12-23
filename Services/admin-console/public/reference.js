const BUSINESS_TYPES = [
  {
    "code": "individual",
    "name": "Individual"
  },
  {
    "code": "proprietorship",
    "name": "Sole Proprietorship"
  },
  {
    "code": "partnership",
    "name": "Partnership Firm"
  },
  {
    "code": "llp",
    "name": "Limited Liability Partnership"
  },
  {
    "code": "private_limited",
    "name": "Private Limited Company"
  },
  {
    "code": "public_limited",
    "name": "Public Limited Company"
  },
  {
    "code": "trust",
    "name": "Trust"
  },
  {
    "code": "society",
    "name": "Society"
  }
];

const MCC_CODES = [
  {
    "code": "4111",
    "name": "Local and Suburban Commuter Transportation"
  },
  {
    "code": "4121",
    "name": "Taxicabs and Limousines"
  },
  {
    "code": "4511",
    "name": "Airlines and Air Carriers"
  },
  {
    "code": "4722",
    "name": "Travel Agencies and Tour Operators"
  },
  {
    "code": "4814",
    "name": "Telecommunication Services"
  },
  {
    "code": "4900",
    "name": "Utilities: Electric, Gas, Water"
  },
  {
    "code": "5045",
    "name": "Computers and Peripheral Equipment"
  },
  {
    "code": "5200",
    "name": "Home Supply Warehouse Stores"
  },
  {
    "code": "5311",
    "name": "Department Stores"
  },
  {
    "code": "5411",
    "name": "Grocery Stores and Supermarkets"
  },
  {
    "code": "5533",
    "name": "Automotive Parts and Accessories Stores"
  },
  {
    "code": "5541",
    "name": "Service Stations (fuel)"
  },
  {
    "code": "5651",
    "name": "Family Clothing Stores"
  },
  {
    "code": "5691",
    "name": "Men's and Women's Clothing Stores"
  },
  {
    "code": "5722",
    "name": "Household Appliance Stores"
  },
  {
    "code": "5732",
    "name": "Electronics Stores"
  },
  {
    "code": "5812",
    "name": "Eating Places and Restaurants"
  },
  {
    "code": "5814",
    "name": "Fast Food Restaurants"
  },
  {
    "code": "5815",
    "name": "Digital Goods: Books, Movies, Music"
  },
  {
    "code": "5816",
    "name": "Digital Goods: Games"
  },
  {
    "code": "5817",
    "name": "Digital Goods: Applications"
  },
  {
    "code": "5912",
    "name": "Drug Stores and Pharmacies"
  },
  {
    "code": "5921",
    "name": "Package Stores: Beer, Wine and Liquor"
  },
  {
    "code": "5942",
    "name": "Book Stores"
  },
  {
    "code": "5944",
    "name": "Jewelry, Watch and Silverware Stores"
  },
  {
    "code": "5977",
    "name": "Cosmetic Stores"
  },
  {
    "code": "5992",
    "name": "Florists"
  },
  {
    "code": "5993",
    "name": "Cigar Stores and Stands"
  },
  {
    "code": "5999",
    "name": "Miscellaneous and Specialty Retail Stores"
  },
  {
    "code": "6300",
    "name": "Insurance Sales and Premiums"
  },
  {
    "code": "7011",
    "name": "Hotels and Lodging"
  },
  {
    "code": "7230",
    "name": "Beauty and Barber Shops"
  },
  {
    "code": "7372",
    "name": "Computer Programming and Data Processing"
  },
  {
    "code": "7399",
    "name": "Business Services (not elsewhere classified)"
  },
  {
    "code": "7832",
    "name": "Motion Picture Theaters"
  },
  {
    "code": "7995",
    "name": "Betting and Gambling"
  },
  {
    "code": "7997",
    "name": "Clubs and Fitness Centers"
  },
  {
    "code": "8011",
    "name": "Doctors and Physicians"
  },
  {
    "code": "8021",
    "name": "Dentists and Orthodontists"
  },
  {
    "code": "8062",
    "name": "Hospitals"
  },
  {
    "code": "8220",
    "name": "Colleges and Universities"
  },
  {
    "code": "8299",
    "name": "Schools and Educational Services"
  },
  {
    "code": "8398",
    "name": "Charitable and Social Service Organizations"
  }
];

const STATES = [
  {
    "code": "AN",
    "gst": "35",
    "name": "Andaman and Nicobar Islands"
  },
  {
    "code": "AP",
    "gst": "37",
    "name": "Andhra Pradesh"
  },
  {
    "code": "AR",
    "gst": "12",
    "name": "Arunachal Pradesh"
  },
  {
    "code": "AS",
    "gst": "18",
    "name": "Assam"
  },
  {
    "code": "BR",
    "gst": "10",
    "name": "Bihar"
  },
  {
    "code": "CH",
    "gst": "04",
    "name": "Chandigarh"
  },
  {
    "code": "CG",
    "gst": "22",
    "name": "Chhattisgarh"
  },
  {
    "code": "DH",
    "gst": "26",
    "name": "Dadra and Nagar Haveli and Daman and Diu"
  },
  {
    "code": "DL",
    "gst": "07",
    "name": "Delhi"
  },
  {
    "code": "GA",
    "gst": "30",
    "name": "Goa"
  },
  {
    "code": "GJ",
    "gst": "24",
    "name": "Gujarat"
  },
  {
    "code": "HR",
    "gst": "06",
    "name": "Haryana"
  },
  {
    "code": "HP",
    "gst": "02",
    "name": "Himachal Pradesh"
  },
  {
    "code": "JK",
    "gst": "01",
    "name": "Jammu and Kashmir"
  },
  {
    "code": "JH",
    "gst": "20",
    "name": "Jharkhand"
  },
  {
    "code": "KA",
    "gst": "29",
    "name": "Karnataka"
  },
  {
    "code": "KL",
    "gst": "32",
    "name": "Kerala"
  },
  {
    "code": "LA",
    "gst": "38",
    "name": "Ladakh"
  },
  {
    "code": "LD",
    "gst": "31",
    "name": "Lakshadweep"
  },
  {
    "code": "MP",
    "gst": "23",
    "name": "Madhya Pradesh"
  },
  {
    "code": "MH",
    "gst": "27",
    "name": "Maharashtra"
  },
  {
    "code": "MN",
    "gst": "14",
    "name": "Manipur"
  },
  {
    "code": "ML",
    "gst": "17",
    "name": "Meghalaya"
  },
  {
    "code": "MZ",
    "gst": "15",
    "name": "Mizoram"
  },
  {
    "code": "NL",
    "gst": "13",
    "name": "Nagaland"
  },
  {
    "code": "OD",
    "gst": "21",
    "name": "Odisha"
  },
  {
    "code": "PY",
    "gst": "34",
    "name": "Puducherry"
  },
  {
    "code": "PB",
    "gst": "03",
    "name": "Punjab"
  },
  {
    "code": "RJ",
    "gst": "08",
    "name": "Rajasthan"
  },
  {
    "code": "SK",
    "gst": "11",
    "name": "Sikkim"
  },
  {
    "code": "TN",
    "gst": "33",
    "name": "Tamil Nadu"
  },
  {
    "code": "TS",
    "gst": "36",
    "name": "Telangana"
  },
  {
    "code": "TR",
    "gst": "16",
    "name": "Tripura"
  },
  {
    "code": "UP",
    "gst": "09",
    "name": "Uttar Pradesh"
  },
  {
    "code": "UK",
    "gst": "05",
    "name": "Uttarakhand"
  },
  {
    "code": "WB",
    "gst": "19",
    "name": "West Bengal"
  }
];
