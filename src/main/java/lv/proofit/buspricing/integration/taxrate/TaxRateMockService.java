package lv.proofit.buspricing.integration.taxrate;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
@ConditionalOnProperty(name = "pricing.tax-rate.provider", havingValue = "mock")
public class TaxRateMockService implements TaxRateService {

    @Override
    public Map<String, BigDecimal> getTaxRates(LocalDate purchaseDate) {
        Map<String, BigDecimal> taxRates = new HashMap<>();
        taxRates.put("VAT", new BigDecimal("21"));
        return taxRates;
    }
}