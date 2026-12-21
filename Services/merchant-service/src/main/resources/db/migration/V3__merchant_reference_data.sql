-- countries
CREATE TABLE merchant.countries (
    code       char(2)  PRIMARY KEY,
    name       text     NOT NULL,
    dial_code  text     NOT NULL,                 -- eg/ +91
    active     boolean  NOT NULL DEFAULT true
);

INSERT INTO merchant.countries (code, name, dial_code, active) VALUES
    ('IN', 'India',         '+91', true),
    ('US', 'United States', '+1',  false);


-- currencies
CREATE TABLE merchant.currencies (
    code        char(3)   PRIMARY KEY,
    name        text      NOT NULL,
    symbol      text      NOT NULL,
    minor_unit  smallint  NOT NULL CHECK (minor_unit BETWEEN 0 AND 3),  -- inr -> 2 paise 2 digits
    active      boolean   NOT NULL DEFAULT true
);

INSERT INTO merchant.currencies (code, name, symbol, minor_unit, active) VALUES
    ('INR', 'Indian Rupee', '₹', 2, true),
    ('USD', 'US Dollar',    '$', 2, true);


-- states
CREATE TABLE merchant.states (
    gst_code           char(2)  PRIMARY KEY,
    short_code         char(2)  NOT NULL UNIQUE,
    name               text     NOT NULL,
    country_code       char(2)  NOT NULL,
    is_union_territory boolean  NOT NULL DEFAULT false
);

INSERT INTO merchant.states (gst_code, short_code, name, country_code, is_union_territory) VALUES
    ('01', 'JK', 'Jammu and Kashmir',                         'IN', true),
    ('02', 'HP', 'Himachal Pradesh',                          'IN', false),
    ('03', 'PB', 'Punjab',                                    'IN', false),
    ('04', 'CH', 'Chandigarh',                                'IN', true),
    ('05', 'UK', 'Uttarakhand',                               'IN', false),
    ('06', 'HR', 'Haryana',                                   'IN', false),
    ('07', 'DL', 'Delhi',                                     'IN', true),
    ('08', 'RJ', 'Rajasthan',                                 'IN', false),
    ('09', 'UP', 'Uttar Pradesh',                             'IN', false),
    ('10', 'BR', 'Bihar',                                     'IN', false),
    ('11', 'SK', 'Sikkim',                                    'IN', false),
    ('12', 'AR', 'Arunachal Pradesh',                         'IN', false),
    ('13', 'NL', 'Nagaland',                                  'IN', false),
    ('14', 'MN', 'Manipur',                                   'IN', false),
    ('15', 'MZ', 'Mizoram',                                   'IN', false),
    ('16', 'TR', 'Tripura',                                   'IN', false),
    ('17', 'ML', 'Meghalaya',                                 'IN', false),
    ('18', 'AS', 'Assam',                                     'IN', false),
    ('19', 'WB', 'West Bengal',                               'IN', false),
    ('20', 'JH', 'Jharkhand',                                 'IN', false),
    ('21', 'OD', 'Odisha',                                    'IN', false),
    ('22', 'CG', 'Chhattisgarh',                              'IN', false),
    ('23', 'MP', 'Madhya Pradesh',                            'IN', false),
    ('24', 'GJ', 'Gujarat',                                   'IN', false),
    ('26', 'DH', 'Dadra and Nagar Haveli and Daman and Diu',  'IN', true),
    ('27', 'MH', 'Maharashtra',                               'IN', false),
    ('29', 'KA', 'Karnataka',                                 'IN', false),
    ('30', 'GA', 'Goa',                                       'IN', false),
    ('31', 'LD', 'Lakshadweep',                               'IN', true),
    ('32', 'KL', 'Kerala',                                    'IN', false),
    ('33', 'TN', 'Tamil Nadu',                                'IN', false),
    ('34', 'PY', 'Puducherry',                                'IN', true),
    ('35', 'AN', 'Andaman and Nicobar Islands',               'IN', true),
    ('36', 'TS', 'Telangana',                                 'IN', false),
    ('37', 'AP', 'Andhra Pradesh',                            'IN', false),
    ('38', 'LA', 'Ladakh',                                    'IN', true);


--business types
CREATE TABLE merchant.business_types (
                                         code            text     PRIMARY KEY,
                                         name            text     NOT NULL,
                                         gstin_required  boolean  NOT NULL DEFAULT false,
                                         active          boolean  NOT NULL DEFAULT true
);

INSERT INTO merchant.business_types (code, name, gstin_required) VALUES
                                                                     ('individual',      'Individual',                     false),
                                                                     ('proprietorship',  'Sole Proprietorship',            false),
                                                                     ('partnership',     'Partnership Firm',               false),
                                                                     ('llp',             'Limited Liability Partnership',  false),
                                                                     ('private_limited', 'Private Limited Company',        false),
                                                                     ('public_limited',  'Public Limited Company',         false),
                                                                     ('trust',           'Trust',                          false),
                                                                     ('society',         'Society',                        false);


-- merchant codes
CREATE TABLE merchant.mcc_codes (
    code        char(4)  PRIMARY KEY,
    description text     NOT NULL,
    category    text     NOT NULL,
    risk_level  text     NOT NULL DEFAULT 'low' CHECK (risk_level IN ('low','medium','high')),
    active      boolean  NOT NULL DEFAULT true
);

INSERT INTO merchant.mcc_codes (code, description, category, risk_level) VALUES
    ('4111', 'Local and Suburban Commuter Transportation',    'transport',     'low'),
    ('4121', 'Taxicabs and Limousines',                       'transport',     'low'),
    ('4511', 'Airlines and Air Carriers',                     'travel',        'medium'),
    ('4722', 'Travel Agencies and Tour Operators',            'travel',        'medium'),
    ('4814', 'Telecommunication Services',                    'utilities',     'low'),
    ('4900', 'Utilities: Electric, Gas, Water',               'utilities',     'low'),
    ('5045', 'Computers and Peripheral Equipment',            'retail',        'low'),
    ('5200', 'Home Supply Warehouse Stores',                  'retail',        'low'),
    ('5311', 'Department Stores',                             'retail',        'low'),
    ('5411', 'Grocery Stores and Supermarkets',               'retail',        'low'),
    ('5533', 'Automotive Parts and Accessories Stores',       'retail',        'low'),
    ('5541', 'Service Stations (fuel)',                       'retail',        'low'),
    ('5651', 'Family Clothing Stores',                        'retail',        'low'),
    ('5691', 'Men''s and Women''s Clothing Stores',           'retail',        'low'),
    ('5722', 'Household Appliance Stores',                    'retail',        'low'),
    ('5732', 'Electronics Stores',                            'retail',        'medium'),
    ('5812', 'Eating Places and Restaurants',                 'food',          'low'),
    ('5814', 'Fast Food Restaurants',                         'food',          'low'),
    ('5815', 'Digital Goods: Books, Movies, Music',           'digital',       'medium'),
    ('5816', 'Digital Goods: Games',                          'digital',       'medium'),
    ('5817', 'Digital Goods: Applications',                   'digital',       'medium'),
    ('5912', 'Drug Stores and Pharmacies',                    'health',        'medium'),
    ('5921', 'Package Stores: Beer, Wine and Liquor',         'restricted',    'high'),
    ('5942', 'Book Stores',                                   'retail',        'low'),
    ('5944', 'Jewelry, Watch and Silverware Stores',          'retail',        'medium'),
    ('5977', 'Cosmetic Stores',                               'retail',        'low'),
    ('5992', 'Florists',                                      'retail',        'low'),
    ('5993', 'Cigar Stores and Stands',                       'restricted',    'high'),
    ('5999', 'Miscellaneous and Specialty Retail Stores',     'retail',        'medium'),
    ('6300', 'Insurance Sales and Premiums',                  'financial',     'medium'),
    ('7011', 'Hotels and Lodging',                            'travel',        'low'),
    ('7230', 'Beauty and Barber Shops',                       'services',      'low'),
    ('7372', 'Computer Programming and Data Processing',      'services',      'low'),
    ('7399', 'Business Services (not elsewhere classified)',  'services',      'medium'),
    ('7832', 'Motion Picture Theaters',                       'entertainment', 'low'),
    ('7995', 'Betting and Gambling',                          'restricted',    'high'),
    ('7997', 'Clubs and Fitness Centers',                     'entertainment', 'low'),
    ('8011', 'Doctors and Physicians',                        'health',        'low'),
    ('8021', 'Dentists and Orthodontists',                    'health',        'low'),
    ('8062', 'Hospitals',                                     'health',        'low'),
    ('8220', 'Colleges and Universities',                     'education',     'low'),
    ('8299', 'Schools and Educational Services',              'education',     'low'),
    ('8398', 'Charitable and Social Service Organizations',   'non_profit',    'medium');


-- merchant statuses
CREATE TABLE merchant.merchant_statuses (
    code          text     PRIMARY KEY,
    description   text     NOT NULL,
    can_transact  boolean  NOT NULL,
    is_final      boolean  NOT NULL
);

INSERT INTO merchant.merchant_statuses (code, description, can_transact, is_final) VALUES
    ('active',    'Onboarded and allowed to take payments', true,  false),
    ('suspended', 'Temporarily switched off',               false, false),
    ('closed',    'Switched off for good',                  false, true);


-- default status for new merchants
ALTER TABLE merchant.merchants
    ALTER COLUMN status SET DEFAULT 'active';

-- create index on merchant status and mcc code
CREATE INDEX ix_merchants_status ON merchant.merchants (status);
CREATE INDEX ix_merchants_mcc    ON merchant.merchants (mcc);
