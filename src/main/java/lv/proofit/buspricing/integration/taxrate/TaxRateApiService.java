package lv.proofit.buspricing.integration.taxrate;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Service
@ConditionalOnProperty(name = "pricing.tax-rate.provider", havingValue = "api")
public class TaxRateApiService implements TaxRateService {
    
    @Override
    public Map<String, BigDecimal> getTaxRates(LocalDate purchaseDate) {
        // TODO: Implement external API call to retrieve actual tax rates for the given date
        throw new UnsupportedOperationException("Tax rate API integration not yet implemented!");
    }
}
