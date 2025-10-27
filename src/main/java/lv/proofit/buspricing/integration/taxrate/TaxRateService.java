package lv.proofit.buspricing.integration.taxrate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public interface TaxRateService {
    Map<String, BigDecimal> getTaxRates(LocalDate purchaseDate);
}