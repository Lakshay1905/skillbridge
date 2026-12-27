package com.skillbridge.skillbridge_api;

import com.skillbridge.skillbridge_api.entity.Exchange;
import com.skillbridge.skillbridge_api.entity.ExchangeRequest;
import com.skillbridge.skillbridge_api.entity.User;
import com.skillbridge.skillbridge_api.exception.ApiException;
import com.skillbridge.skillbridge_api.repository.ExchangeRepository;
import com.skillbridge.skillbridge_api.service.ExchangeAccessService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ParticipantAccessTest {

    @Test
    void onlyTheTwoParticipantsCanOpenAnExchange() {
        ExchangeRequest request = new ExchangeRequest();
        request.setSender(user(1L));
        request.setReceiver(user(2L));
        Exchange exchange = new Exchange();
        exchange.setRequest(request);

        ExchangeRepository exchanges = mock(ExchangeRepository.class);
        when(exchanges.findDetailById(5L)).thenReturn(Optional.of(exchange));
        ExchangeAccessService access = new ExchangeAccessService(exchanges);

        assertSame(exchange, access.requireParticipant(1L, 5L));
        assertSame(exchange, access.requireParticipant(2L, 5L));
        assertThrows(ApiException.class, () -> access.requireParticipant(3L, 5L));
    }

    private static User user(long id) {
        User user = mock(User.class);
        when(user.getId()).thenReturn(id);
        return user;
    }
}
