package com.billassembly.merchant.application.checker;

import com.billassembly.merchant.application.dto.FieldViolation;
import com.billassembly.merchant.application.exceptions.MerchantValidationException;
import com.billassembly.merchant.domain.reference.IndianState;

import java.util.ArrayList;
import java.util.List;


public final class GstinChecker {

    private GstinChecker() {
    }

    public static String checkGstin(String gstin, String pan, String stateCode) {
        List<FieldViolation> violations = new ArrayList<>();

        if (gstin == null) {
            if (stateCode != null && IndianState.fromGstCode(stateCode).isEmpty()) {
                violations.add(new FieldViolation("state_code", "invalid_value",
                        "is not a known GST state code"));
            }
        } else {
            String gstinState = gstin.substring(0, 2);
            if (IndianState.fromGstCode(gstinState).isEmpty()) {
                violations.add(new FieldViolation("gstin", "invalid_value",
                        "starts with " + gstinState + ", which is not a known GST state code"));
            }
            if (!gstin.substring(2, 12).equals(pan)) {
                violations.add(new FieldViolation("gstin", "gstin_pan_mismatch",
                        "characters 3 to 12 must equal the PAN"));
            }
            if (stateCode != null && !stateCode.equals(gstinState)) {
                violations.add(new FieldViolation("state_code", "gstin_pan_mismatch",
                        "must equal the first 2 digits of the GSTIN (" + gstinState + ")"));
            }
            stateCode = gstinState;
        }

        if (!violations.isEmpty()) {
            throw new MerchantValidationException("gstin_pan_mismatch", violations);
        }
        return stateCode;
    }
}
