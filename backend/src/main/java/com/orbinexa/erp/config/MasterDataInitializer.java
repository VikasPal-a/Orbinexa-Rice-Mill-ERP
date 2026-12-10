package com.orbinexa.erp.config;

import com.orbinexa.erp.entity.Category;
import com.orbinexa.erp.entity.ChartOfAccount;
import com.orbinexa.erp.entity.Unit;
import com.orbinexa.erp.repository.CategoryRepository;
import com.orbinexa.erp.repository.ChartOfAccountRepository;
import com.orbinexa.erp.repository.UnitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class MasterDataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final UnitRepository unitRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;

    @Override
    public void run(String... args) {
        seedCategories();
        seedUnits();
        seedGstAccounts();
    }

    private void seedGstAccounts() {
        if (!chartOfAccountRepository.existsById(2100)) {
            chartOfAccountRepository.save(new ChartOfAccount(2100, "Output GST Payable", ChartOfAccount.AccountType.LIABILITY));
            log.info("Seeded Output GST Payable account (2100) in Chart of Accounts.");
        }
    }

    private void seedCategories() {
        if (categoryRepository.count() == 0) {
            log.info("Seeding default Rice Mill categories...");
            List<Category> defaults = List.of(
                Category.builder().code("RAW_MAT").name("Raw Material (Paddy)").description("Paddy varieties sourced from farmers/mandis (Basmati, Non-Basmati, etc.)").active(true).build(),
                Category.builder().code("FIN_GOODS").name("Finished Goods (Rice)").description("Milled, sorted, and packed rice (Raw, Steam, Parboiled, Broken)").active(true).build(),
                Category.builder().code("BY_PROD").name("By-Products").description("Milling by-products including Rice Bran (oil-grade), Husk, and Nakku/Kinki").active(true).build(),
                Category.builder().code("PACK_MAT").name("Packing Material").description("Gunny bags, HDPE woven sacks (25kg/50kg), BOPP pouches, stitching thread").active(true).build(),
                Category.builder().code("SPARES").name("Consumables & Spares").description("Rubber rolls, emery stones, elevator belts, screen nets, and lubricants").active(true).build()
            );
            categoryRepository.saveAll(defaults);
            log.info("Seeded {} Rice Mill categories.", defaults.size());
        }
    }

    private void seedUnits() {
        if (unitRepository.count() == 0) {
            log.info("Seeding default Rice Mill units...");
            List<Unit> defaults = List.of(
                Unit.builder().code("KG").name("Kilogram (Kg)").active(true).build(),
                Unit.builder().code("QTL").name("Quintal (100 Kg)").active(true).build(),
                Unit.builder().code("TON").name("Metric Ton (1000 Kg)").active(true).build(),
                Unit.builder().code("BAG").name("Bag (50 Kg standard)").active(true).build(),
                Unit.builder().code("PCS").name("Pieces / Numbers").active(true).build()
            );
            unitRepository.saveAll(defaults);
            log.info("Seeded {} Rice Mill units.", defaults.size());
        }
    }
}

