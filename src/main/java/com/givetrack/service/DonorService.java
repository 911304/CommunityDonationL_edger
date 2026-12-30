package com.givetrack.service;

import java.sql.SQLException;
import java.util.List;
import com.givetrack.dao.AuditLogDAO;
import com.givetrack.dao.DonorDAO;
import com.givetrack.model.Donor;

public class DonorService {

    private final DonorDAO donorDAO = new DonorDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public int addDonor(Donor donor, int currentUserId) throws SQLException {
        if (donor == null || donor.getDonorName() == null || donor.getDonorName().trim().isEmpty()) {
            throw new IllegalArgumentException("Donor name is required.");
        }

        int donorId = donorDAO.insert(donor);
        if (donorId > 0) {
            String details = String.format("{\"donor_name\":\"%s\",\"phone\":\"%s\"}", donor.getDonorName(), donor.getPhone());
            auditLogDAO.log(currentUserId, "CREATE_DONOR", "donor", donorId, null, details);
        }
        return donorId;
    }

    public boolean updateDonor(Donor donor, int currentUserId) throws SQLException {
        if (donor == null || donor.getDonorId() <= 0) {
            throw new IllegalArgumentException("Invalid donor ID.");
        }
        if (donor.getDonorName() == null || donor.getDonorName().trim().isEmpty()) {
            throw new IllegalArgumentException("Donor name is required.");
        }

        Donor existing = donorDAO.findById(donor.getDonorId());
        if (existing == null) {
            throw new IllegalArgumentException("Donor does not exist.");
        }

        boolean updated = donorDAO.update(donor);
        if (updated) {
            String oldVal = String.format("{\"donor_name\":\"%s\",\"phone\":\"%s\"}", existing.getDonorName(), existing.getPhone());
            String newVal = String.format("{\"donor_name\":\"%s\",\"phone\":\"%s\"}", donor.getDonorName(), donor.getPhone());
            auditLogDAO.log(currentUserId, "UPDATE_DONOR", "donor", donor.getDonorId(), oldVal, newVal);
        }
        return updated;
    }

    public boolean deleteDonor(int donorId, int currentUserId) throws SQLException {
        if (donorDAO.hasDonations(donorId)) {
            throw new IllegalStateException("Cannot delete donor: donations are linked to this donor.");
        }

        Donor existing = donorDAO.findById(donorId);
        if (existing == null) {
            throw new IllegalArgumentException("Donor does not exist.");
        }

        boolean deleted = donorDAO.delete(donorId);
        if (deleted) {
            String oldVal = String.format("{\"donor_name\":\"%s\"}", existing.getDonorName());
            auditLogDAO.log(currentUserId, "DELETE_DONOR", "donor", donorId, oldVal, null);
        }
        return deleted;
    }

    public Donor getDonor(int donorId) throws SQLException {
        return donorDAO.findById(donorId);
    }

    public List<Donor> listAll() throws SQLException {
        return donorDAO.listAll();
    }

    public List<Donor> search(String query) throws SQLException {
        return donorDAO.search(query);
    }
}
