package com.skillbridge.skillbridge_api.repository;

import com.skillbridge.skillbridge_api.entity.ExchangeRequest;
import com.skillbridge.skillbridge_api.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExchangeRequestRepository extends JpaRepository<ExchangeRequest, Long> {

    @Query("select r.sender.id, r.receiver.id from ExchangeRequest r "
            + "where r.status = :status and (r.sender.id = :userId or r.receiver.id = :userId)")
    List<Object[]> findPairsByStatusInvolving(@Param("status") RequestStatus status, @Param("userId") Long userId);

    @Query("select r from ExchangeRequest r join fetch r.sender join fetch r.receiver "
            + "join fetch r.offeredSkill join fetch r.wantedSkill "
            + "where r.receiver.id = :userId order by r.createdAt desc, r.id desc")
    List<ExchangeRequest> findInbox(@Param("userId") Long userId);

    @Query("select r from ExchangeRequest r join fetch r.sender join fetch r.receiver "
            + "join fetch r.offeredSkill join fetch r.wantedSkill "
            + "where r.sender.id = :userId order by r.createdAt desc, r.id desc")
    List<ExchangeRequest> findOutbox(@Param("userId") Long userId);

    @Query("select count(r) from ExchangeRequest r where r.status = :status and "
            + "((r.sender.id = :a and r.receiver.id = :b) or (r.sender.id = :b and r.receiver.id = :a))")
    long countBetween(@Param("status") RequestStatus status, @Param("a") Long a, @Param("b") Long b);
}
