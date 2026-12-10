package com.orbinexa.erp.service.impl.support;

import com.orbinexa.erp.entity.Unit;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.service.AuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MasterCrudSupportTest {

    @Mock private AuditService auditService;
    @Mock private JpaRepository<Unit, Long> unitRepo;

    @InjectMocks
    private MasterCrudSupport support;

    @Test
    void assertUniqueCodeRejectsBlankAndDuplicateCodes() {
        assertThrows(BusinessRuleException.class,
                () -> support.assertUniqueCode("  ", null, id -> false, "Unit"));

        assertThrows(BusinessRuleException.class,
                () -> support.assertUniqueCode("KG", 5L, id -> id == 5L, "Unit"));

        assertDoesNotThrow(() -> support.assertUniqueCode("MT", null, id -> false, "Unit"));
    }

    @Test
    void toggleActiveFlipsBooleanStateAndAudits() {
        Unit unit = Unit.builder().id(1L).code("KG").name("Kilogram").active(true).build();
        when(unitRepo.findById(1L)).thenReturn(Optional.of(unit));

        support.toggleActive(unitRepo, 1L, "Unit", Unit::getActive, Unit::setActive, Unit::getName);

        assertFalse(unit.getActive());
        verify(unitRepo).save(unit);
        verify(auditService).log("Toggled unit Kilogram -> active=false");
    }
}

