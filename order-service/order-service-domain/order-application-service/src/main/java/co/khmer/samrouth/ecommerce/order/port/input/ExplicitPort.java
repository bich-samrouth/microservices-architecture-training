package co.khmer.samrouth.ecommerce.order.port.input;

import co.khmer.samrouth.ecommerce.order.dto.CreateOrderCommand;

public interface ExplicitPort {
    // create execute
    void execute(CreateOrderCommand createOrderCommand);
}
