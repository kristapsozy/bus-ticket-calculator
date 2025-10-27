package lv.proofit.buspricing.integration.baseprice;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@ConditionalOnProperty(name = "pricing.base-price.provider", havingValue = "api")
class BasePriceApiService implements BasePriceService{

    @Override
    public BigDecimal getBasePrice(String route) {
        // TODO: Implement external API call to retrieve actual base price for the given route
        throw new RuntimeException("Base price API integration not yet implemented!");
    }
}
