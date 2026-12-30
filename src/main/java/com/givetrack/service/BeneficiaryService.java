package com.givetrack.service;

import java.sql.SQLException;
import java.util.List;
import com.givetrack.dao.AuditLogDAO;
import com.givetrack.dao.BeneficiaryDAO;
import com.givetrack.model.Beneficiary;

public class BeneficiaryService {

    private final BeneficiaryDAO beneficiaryDAO = new BeneficiaryDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public int addBeneficiary(Beneficiary beneficiary, int currentUserId) throws SQLException {
        if (beneficiary == null || beneficiary.getBeneficiaryName() == null || beneficiary.getBeneficiaryName().trim().isEmpty()) {
            throw new IllegalArgumentException("Beneficiary name is required.");
        }

        int beneficiaryId = beneficiaryDAO.insert(beneficiary);
        if (beneficiaryId > 0) {
            String details = String.format("{\"beneficiary_name\":\"%s\",\"phone\":\"%s\"}",
                    beneficiary.getBeneficiaryName(), beneficiary.getPhone());
            auditLogDAO.log(currentUserId, "CREATE_BENEFICIARY", "beneficiary", beneficiaryId, null, details);
        }
        return beneficiaryId;
    }

    public boolean updateBeneficiary(Beneficiary beneficiary, int currentUserId) throws SQLException {
        if (beneficiary == null || beneficiary.getBeneficiaryId() <= 0) {
            throw new IllegalArgumentException("Invalid beneficiary ID.");
        }
        if (beneficiary.getBeneficiaryName() == null || beneficiary.getBeneficiaryName().trim().isEmpty()) {
            throw new IllegalArgumentException("Beneficiary name is required.");
        }

        Beneficiary existing = beneficiaryDAO.findById(beneficiary.getBeneficiaryId());
        if (existing == null) {
            throw new IllegalArgumentException("Beneficiary does not exist.");
        }

        boolean updated = beneficiaryDAO.update(beneficiary);
        if (updated) {
            String oldVal = String.format("{\"beneficiary_name\":\"%s\"}", existing.getBeneficiaryName());
            String newVal = String.format("{\"beneficiary_name\":\"%s\"}", beneficiary.getBeneficiaryName());
            auditLogDAO.log(currentUserId, "UPDATE_BENEFICIARY", "beneficiary", beneficiary.getBeneficiaryId(), oldVal, newVal);
        }
        return updated;
    }

    public boolean deleteBeneficiary(int beneficiaryId, int currentUserId) throws SQLException {
        if (beneficiaryDAO.hasAllocations(beneficiaryId)) {
            throw new IllegalStateException("Cannot delete beneficiary: allocations are linked to this beneficiary.");
        }

        Beneficiary existing = beneficiaryDAO.findById(beneficiaryId);
        if (existing == null) {
            throw new IllegalArgumentException("Beneficiary does not exist.");
        }

        boolean deleted = beneficiaryDAO.delete(beneficiaryId);
        if (deleted) {
            String oldVal = String.format("{\"beneficiary_name\":\"%s\"}", existing.getBeneficiaryName());
            auditLogDAO.log(currentUserId, "DELETE_BENEFICIARY", "beneficiary", beneficiaryId, oldVal, null);
        }
        return deleted;
    }

    public Beneficiary getBeneficiary(int beneficiaryId) throws SQLException {
        return beneficiaryDAO.findById(beneficiaryId);
    }

    public List<Beneficiary> listAll() throws SQLException {
        return beneficiaryDAO.listAll();
    }

    public List<Beneficiary> search(String query) throws SQLException {
        return beneficiaryDAO.search(query);
    }
}
