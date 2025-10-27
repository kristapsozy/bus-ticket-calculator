package lv.proofit.buspricing.integration.baseprice;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@ConditionalOnProperty(name = "pricing.base-price.provider", havingValue = "mock")
class BasePriceMockService implements BasePriceService {

    @Override
    public BigDecimal getBasePrice(String route) {
        return new BigDecimal("10.00");
    }
}
