package com.skillbridge.skillbridge_api.repository;

import com.skillbridge.skillbridge_api.entity.Exchange;
import com.skillbridge.skillbridge_api.enums.ExchangeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ExchangeRepository extends JpaRepository<Exchange, Long> {

    @Query("select r.sender.id, r.receiver.id from Exchange e join e.request r "
            + "where e.status = :status and (r.sender.id = :userId or r.receiver.id = :userId)")
    List<Object[]> findPairsByStatusInvolving(@Param("status") ExchangeStatus status, @Param("userId") Long userId);

    @Query("select e from Exchange e join fetch e.request r join fetch r.sender join fetch r.receiver "
            + "join fetch r.offeredSkill join fetch r.wantedSkill "
            + "where r.sender.id = :userId or r.receiver.id = :userId order by e.startDate desc, e.id desc")
    List<Exchange> findAllOfUser(@Param("userId") Long userId);

    @Query("select count(e) from Exchange e join e.request r where e.status = :status and "
            + "((r.sender.id = :a and r.receiver.id = :b) or (r.sender.id = :b and r.receiver.id = :a))")
    long countBetween(@Param("status") ExchangeStatus status, @Param("a") Long a, @Param("b") Long b);

    @Query("select e from Exchange e join fetch e.request r join fetch r.sender join fetch r.receiver "
            + "join fetch r.offeredSkill join fetch r.wantedSkill where e.id = :id")
    Optional<Exchange> findDetailById(@Param("id") Long id);

    @Query("select e from Exchange e where e.request.id in :requestIds")
    List<Exchange> findByRequestIds(@Param("requestIds") Collection<Long> requestIds);
}
