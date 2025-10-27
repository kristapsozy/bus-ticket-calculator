package lv.proofit.buspricing.integration.baseprice;

import java.math.BigDecimal;

public interface BasePriceService {
    BigDecimal getBasePrice(String route);
}