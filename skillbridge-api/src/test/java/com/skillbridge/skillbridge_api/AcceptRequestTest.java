package com.skillbridge.skillbridge_api;

import com.skillbridge.skillbridge_api.entity.Exchange;
import com.skillbridge.skillbridge_api.entity.ExchangeRequest;
import com.skillbridge.skillbridge_api.entity.Skill;
import com.skillbridge.skillbridge_api.entity.User;
import com.skillbridge.skillbridge_api.enums.RequestStatus;
import com.skillbridge.skillbridge_api.exception.ApiException;
import com.skillbridge.skillbridge_api.repository.ExchangeRepository;
import com.skillbridge.skillbridge_api.repository.ExchangeRequestRepository;
import com.skillbridge.skillbridge_api.repository.SkillRepository;
import com.skillbridge.skillbridge_api.repository.UserRepository;
import com.skillbridge.skillbridge_api.repository.UserSkillRepository;
import com.skillbridge.skillbridge_api.service.RequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AcceptRequestTest {

    private static final long SENDER = 1L;
    private static final long RECEIVER = 2L;

    private final ExchangeRequestRepository requests = mock(ExchangeRequestRepository.class);
    private final ExchangeRepository exchanges = mock(ExchangeRepository.class);
    private final RequestService service = new RequestService(requests, exchanges,
            mock(UserRepository.class), mock(SkillRepository.class), mock(UserSkillRepository.class));

    private final ExchangeRequest request = new ExchangeRequest();

    @BeforeEach
    void setUp() {
        request.setSender(user(SENDER));
        request.setReceiver(user(RECEIVER));
        request.setOfferedSkill(mock(Skill.class));
        request.setWantedSkill(mock(Skill.class));
        when(requests.findById(10L)).thenReturn(Optional.of(request));
        when(exchanges.save(any())).thenReturn(mock(Exchange.class));
    }

    @Test
    void receiverAcceptingCreatesAnExchange() {
        service.accept(RECEIVER, 10L);

        assertEquals(RequestStatus.ACCEPTED, request.getStatus());
        verify(exchanges).save(any());
    }

    @Test
    void senderCannotAcceptTheirOwnRequest() {
        assertThrows(ApiException.class, () -> service.accept(SENDER, 10L));

        verify(exchanges, never()).save(any());
    }

    @Test
    void sameRequestCannotBeAcceptedTwice() {
        service.accept(RECEIVER, 10L);

        assertThrows(ApiException.class, () -> service.accept(RECEIVER, 10L));
    }

    private static User user(long id) {
        User user = mock(User.class);
        when(user.getId()).thenReturn(id);
        return user;
    }
}
