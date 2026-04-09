package ru.skillbox.socialnetwork.account.specification;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import ru.skillbox.socialnetwork.account.model.Account;

@Component
public class AccountSpecification {

    public static Specification<Account> hasCity(String city) {
        return (root, query, criteriaBuilder) -> {
          if (city == null || city.isBlank()) {
              return null;
          }
          return criteriaBuilder.equal(root.get("city"), city);
        };

    }

    public static Specification<Account> hasCountry(String country) {
        return (root, query, criteriaBuilder) -> {
            if (country == null || country.isBlank()) {
                return null;
            }
            return criteriaBuilder.equal(root.get("country"), country);
        };

    }

    public static Specification<Account> hasFirstName(String firstName) {
        return (root, query, criteriaBuilder) -> {
            if (firstName == null || firstName.isBlank()) {
                return null;
            }
            return criteriaBuilder.equal(root.get("firstName"), firstName);
        };

    }

    public static Specification<Account> hasLastName(String lastName) {
        return (root, query, criteriaBuilder) -> {
            if (lastName == null || lastName.isBlank()) {
                return null;
            }
            return criteriaBuilder.equal(root.get("lastName"), lastName);
        };
    }

    public static Specification<Account> hasAuthor(String author) {
        return (root, query, criteriaBuilder) -> {
            if (author == null || author.isBlank()) {
                return null;
            }
            return criteriaBuilder.equal(root.get("firstName"), author);
        };
    }

    public static Specification<Account> isNonDeleted() {
        return ((root, query, criteriaBuilder) -> criteriaBuilder.isFalse(root.get("deleted")));
    }
}
