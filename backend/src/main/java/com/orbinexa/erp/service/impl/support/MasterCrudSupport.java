package com.orbinexa.erp.service.impl.support;

import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.LongPredicate;

/**
 * DRY helper shared across Master data services for code uniqueness validation,
 * persistence with audit logging, and active-flag toggling.
 */
@Component
@RequiredArgsConstructor
public class MasterCrudSupport {

    private final AuditService auditService;

    public void assertUniqueCode(String code, Long id, LongPredicate existsWithOtherId, String entityLabel) {
        if (code == null || code.isBlank()) {
            throw new BusinessRuleException(entityLabel + " code is required");
        }
        long excludeId = id == null ? -1L : id;
        if (existsWithOtherId.test(excludeId)) {
            throw new BusinessRuleException(entityLabel + " code already exists: " + code);
        }
    }

    public <T> T saveAndAudit(JpaRepository<T, Long> repo, T entity, String auditMessage) {
        T saved = repo.save(entity);
        auditService.log(auditMessage);
        return saved;
    }

    public <T> void toggleActive(
            JpaRepository<T, Long> repo,
            Long id,
            String entityLabel,
            Function<T, Boolean> activeGetter,
            BiConsumer<T, Boolean> activeSetter,
            Function<T, String> identifierGetter
    ) {
        T entity = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(entityLabel + " not found"));
        boolean nextState = !Boolean.TRUE.equals(activeGetter.apply(entity));
        activeSetter.accept(entity, nextState);
        repo.save(entity);
        auditService.log("Toggled " + entityLabel.toLowerCase() + " " + identifierGetter.apply(entity) + " -> active=" + nextState);
    }
}
