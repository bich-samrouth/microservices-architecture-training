package co.khmer.samrouth.ecommerce.customer.persistence.mapper;

import co.khmer.samrouth.ecommerce.customer.dto.CustomerResult;
import co.khmer.samrouth.ecommerce.customer.entity.Customer;
import co.khmer.samrouth.ecommerce.customer.persistence.entity.CustomerEntity;
import co.khmer.samrouth.ecommerce.order.valueobject.PhoneNumber;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface CustomerPersistenceMapper {

    @Mapping(source="id.value", target = "id")
    @Mapping(source="email.value", target = "email")
    @Mapping(source="phoneNumber.value", target = "phoneNumber")
    CustomerEntity customerToCustomerEntity(Customer customer);


    @Mapping(source="id", target = "id.value")
    @Mapping(source="email", target = "email.value")
    @Mapping(source = "phoneNumber", target = "phoneNumber", qualifiedByName = "toPhoneNumber")
    Customer customerEntityToCustomer(CustomerEntity customerEntity);

    @Named("toPhoneNumber")
    default PhoneNumber toPhoneNumber(String phoneNumber) {
        return phoneNumber == null ? null : new PhoneNumber(phoneNumber);
    }

    CustomerResult toCustomerResult(CustomerEntity customerEntity);

    CustomerResult customerEntityToCustomerResult(CustomerEntity customerEntity);
}
