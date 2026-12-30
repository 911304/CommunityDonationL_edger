
package com.givetrack.util;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.givetrack.service.AllocationService;

public class TestAllocation {

    private static final AllocationService service =
            new AllocationService();

    public static void main(String[] args) {

        System.out.println("==================================");
        System.out.println("   GiveTrack Allocation Testing");
        System.out.println("==================================");

        try {
            // 1. Get actual IDs from MySQL
            int donationId = getFirstId(
                    "SELECT donation_id FROM donation ORDER BY donation_id LIMIT 1",
                    "donation_id");

            int beneficiaryId = getFirstId(
                    "SELECT beneficiary_id FROM beneficiary ORDER BY beneficiary_id LIMIT 1",
                    "beneficiary_id");

            int adminId = getFirstId(
                    "SELECT admin_id FROM admin ORDER BY admin_id LIMIT 1",
                    "admin_id");

            // 2. Get current remaining balance
            BigDecimal beforeBalance =
                    service.getRemainingBalance(donationId);

            System.out.println("\nDonation ID: " + donationId);
            System.out.println("Beneficiary ID: " + beneficiaryId);
            System.out.println("Admin ID: " + adminId);
            System.out.println("Initial balance: Rs. " + beforeBalance);

            // 3. TEST VALID ALLOCATION
            System.out.println("\n--- TEST 1: VALID ALLOCATION ---");

            BigDecimal validAmount = new BigDecimal("1.00");

            if (beforeBalance.compareTo(validAmount) >= 0) {

                int allocationId = service.createAllocation(
                        donationId,
                        beneficiaryId,
                        adminId,
                        validAmount,
                        "Engine 2 test allocation"
                );

                System.out.println("PASS: Valid allocation accepted.");
                System.out.println("Generated Allocation ID: "
                        + allocationId);

            } else {
                System.out.println(
                    "SKIPPED: Insufficient balance for valid test."
                );
            }

            // 4. TEST OVER-ALLOCATION
            System.out.println("\n--- TEST 2: OVER-ALLOCATION ---");

            BigDecimal currentBalance =
                    service.getRemainingBalance(donationId);

            BigDecimal excessiveAmount =
                    currentBalance.add(new BigDecimal("1.00"));

            try {
                service.createAllocation(
                        donationId,
                        beneficiaryId,
                        adminId,
                        excessiveAmount,
                        "Over-allocation test"
                );

                System.out.println(
                    "FAIL: Over-allocation was incorrectly accepted."
                );

            } catch (IllegalArgumentException e) {
                System.out.println(
                    "PASS: Over-allocation correctly rejected."
                );
                System.out.println("Reason: " + e.getMessage());
            }

            // 5. TEST NEGATIVE ALLOCATION
            System.out.println("\n--- TEST 3: NEGATIVE AMOUNT ---");

            try {
                service.createAllocation(
                        donationId,
                        beneficiaryId,
                        adminId,
                        new BigDecimal("-100.00"),
                        "Negative amount test"
                );

                System.out.println(
                    "FAIL: Negative allocation was accepted."
                );

            } catch (IllegalArgumentException e) {
                System.out.println(
                    "PASS: Negative allocation correctly rejected."
                );
                System.out.println("Reason: " + e.getMessage());
            }

            // 6. TEST REMAINING BALANCE
            System.out.println("\n--- TEST 4: REMAINING BALANCE ---");

            BigDecimal afterBalance =
                    service.getRemainingBalance(donationId);

            System.out.println("Balance before: Rs. "
                    + beforeBalance);

            System.out.println("Balance after: Rs. "
                    + afterBalance);

            BigDecimal expectedBalance =
                    beforeBalance.subtract(validAmount);

            if (beforeBalance.compareTo(validAmount) >= 0
                    && afterBalance.compareTo(expectedBalance) == 0) {

                System.out.println(
                    "PASS: Remaining balance calculated correctly."
                );

            } else if (beforeBalance.compareTo(validAmount) < 0) {

                System.out.println(
                    "SKIPPED: No valid allocation was possible."
                );

            } else {
                System.out.println(
                    "FAIL: Remaining balance calculation is incorrect."
                );
            }

        } catch (Exception e) {

            System.out.println("\nTEST EXECUTION FAILED!");
            System.out.println("Reason: " + e.getMessage());
            e.printStackTrace();

        }

        System.out.println("\n==================================");
        System.out.println("       TESTING COMPLETED");
        System.out.println("==================================");
    }

    // Helper method to get real IDs from database
    private static int getFirstId(
            String sql, String columnName) throws Exception {

        try (Connection connection =
                     DBConnection.getConnection();

             PreparedStatement ps =
                     connection.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(columnName);
            }

            throw new IllegalStateException(
                    "No records found for " + columnName
            );
        }
    }
}
