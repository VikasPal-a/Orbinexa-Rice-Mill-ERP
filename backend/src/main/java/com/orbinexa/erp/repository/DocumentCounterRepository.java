package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.DocumentCounter;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DocumentCounterRepository extends JpaRepository<DocumentCounter, Long> {

    /**
     * Acquires an exclusive row-level lock (SELECT ... FOR UPDATE in MySQL).
     * Lock timeout prevents threads from blocking indefinitely under high load.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints({
        @QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000") // 5-second timeout
    })
    @Query("SELECT dc FROM DocumentCounter dc " +
           "WHERE dc.docType = :docType " +
           "  AND dc.financialYear = :financialYear " +
           "  AND dc.branchCode = :branchCode")
    Optional<DocumentCounter> findForUpdate(
        @Param("docType") String docType,
        @Param("financialYear") String financialYear,
        @Param("branchCode") String branchCode
    );

    boolean existsByDocTypeAndFinancialYearAndBranchCode(String docType, String financialYear, String branchCode);
}

