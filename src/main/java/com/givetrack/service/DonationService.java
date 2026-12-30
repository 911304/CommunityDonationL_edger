package com.givetrack.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import com.givetrack.dao.AdminDAO;
import com.givetrack.dao.AuditLogDAO;
import com.givetrack.dao.DonationDAO;
import com.givetrack.dao.DonorDAO;
import com.givetrack.model.Donation;
import com.givetrack.model.Donor;

public class DonationService {

    private final DonationDAO donationDAO = new DonationDAO();
    private final DonorDAO donorDAO = new DonorDAO();
    private final AdminDAO adminDAO = new AdminDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public int createDonation(Donation donation, int currentUserId) throws SQLException {
        if (donation == null) {
            throw new IllegalArgumentException("Donation data is required.");
        }
        if (donation.getAmount() == null || donation.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Donation amount must be greater than zero.");
        }
        if (donation.getDonorId() <= 0) {
            throw new IllegalArgumentException("Valid donor must be selected.");
        }

        Donor donor = donorDAO.findById(donation.getDonorId());
        if (donor == null) {
            throw new IllegalArgumentException("Selected donor does not exist.");
        }

        if (donation.getAdminId() <= 0) {
            donation.setAdminId(adminDAO.getFirstAdminId());
        }

        if (donation.getDonationDate() == null) {
            donation.setDonationDate(new java.sql.Date(System.currentTimeMillis()));
        }

        if (donation.getPaymentMode() == null || donation.getPaymentMode().trim().isEmpty()) {
            donation.setPaymentMode("Cash");
        }

        int donationId = donationDAO.insert(donation);
        if (donationId > 0) {
            try {
                String auditDetails = String.format(
                    "{\"donor_id\":%d,\"amount\":%s,\"mode\":\"%s\",\"purpose\":\"%s\"}",
                    donation.getDonorId(), donation.getAmount(), donation.getPaymentMode(), donation.getPurpose()
                );
                auditLogDAO.log(currentUserId, "CREATE_DONATION", "donation", donationId, null, auditDetails);
            } catch (Exception e) {
                // non-blocking
            }
        }
        return donationId;
    }

    public Donation getDonation(int donationId) throws SQLException {
        return donationDAO.findById(donationId);
    }

    public List<Donation> listAll() throws SQLException {
        return donationDAO.listAllWithBalances();
    }

    public List<Donation> listAvailable() throws SQLException {
        return donationDAO.listAvailableForAllocation();
    }

    public List<Donation> search(String query) throws SQLException {
        return donationDAO.search(query);
    }
}
