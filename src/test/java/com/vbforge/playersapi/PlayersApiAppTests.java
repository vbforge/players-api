package com.vbforge.playersapi;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Uses the in-memory "h2" profile so the test needs no MySQL. */
@SpringBootTest
@ActiveProfiles("h2")
class PlayersApiAppTests {

    @Test
    void contextLoads() {
    }

}
