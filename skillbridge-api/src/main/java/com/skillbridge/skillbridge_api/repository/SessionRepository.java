package com.skillbridge.skillbridge_api.repository;

import com.skillbridge.skillbridge_api.entity.Session;
import com.skillbridge.skillbridge_api.enums.ExchangeStatus;
import com.skillbridge.skillbridge_api.enums.SessionStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface SessionRepository extends JpaRepository<Session, Long> {

    @Query("select s from Session s left join fetch s.skill where s.exchange.id = :exchangeId "
            + "order by s.scheduledAt asc, s.id asc")
    List<Session> findByExchangeIdOrderByScheduledAtAsc(@Param("exchangeId") Long exchangeId);

    @Query("select s.exchange.id, s.status, count(s) from Session s "
            + "where s.exchange.id in :exchangeIds group by s.exchange.id, s.status")
    List<Object[]> countByExchangeAndStatus(@Param("exchangeIds") Collection<Long> exchangeIds);

    @Query("select s from Session s join fetch s.exchange e join fetch e.request r "
            + "join fetch r.sender join fetch r.receiver left join fetch s.skill "
            + "where s.status = :status and e.status = :exchangeStatus and s.scheduledAt >= :after "
            + "and (r.sender.id = :userId or r.receiver.id = :userId) "
            + "order by s.scheduledAt asc, s.id asc")
    List<Session> findUpcoming(@Param("userId") Long userId, @Param("status") SessionStatus status,
                               @Param("exchangeStatus") ExchangeStatus exchangeStatus,
                               @Param("after") LocalDateTime after, Pageable pageable);
}
