package ru.skillbox.socialnetwork.account.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.skillbox.socialnetwork.account.model.Account;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<Account, UUID>, JpaSpecificationExecutor<Account> {

    Optional<Account> findByEmail(String email);

    @Query("select a from Account a where extract(month from a.birthDate) = :month and extract(day from a.birthDate) = :day")
    List<Account> findAllByBirthDate(@Param("month") int month, @Param("day") int day);

    @Modifying
    @Transactional
    @Query("update Account a set a.online = :isOnline, a.lastOnlineTime = :lastOnlineTime WHERE a.id IN :ids")
    void updateOnlineStatus(@Param("ids") List<UUID> ids, @Param("isOnline") boolean isOnline, @Param("lastOnlineTime") LocalDateTime lastOnlineTime);
}