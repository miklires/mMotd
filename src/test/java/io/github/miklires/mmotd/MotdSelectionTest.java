package io.github.miklires.mmotd;

import io.github.miklires.mmotd.MotdManager.RenderedMotd;
import io.github.miklires.mmotd.MotdManager.State;
import io.github.miklires.mmotd.analytics.PingTracker.Audience;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;

class MotdSelectionTest {
    private static final RenderedMotd FALLBACK = profile("fallback", List.of(), -1, -1, Audience.ANY);
    private static final RenderedMotd SCHEDULED = profile("scheduled", List.of("events.example.org"), 10, 20, Audience.RETURNING);
    private static final RenderedMotd SECOND = profile("second", List.of("secondary.example.org"), -1, -1, Audience.ANY);

    @Test
    void activeScheduleDoesNotOverrideFilters() {
        State state = stateWith(List.of(SCHEDULED));
        assertSame(SCHEDULED, state.pick("EVENTS.example.org.", 15, Audience.RETURNING));
        assertSame(FALLBACK, state.pick("other.example.org", 15, Audience.RETURNING));
        assertSame(FALLBACK, state.pick("events.example.org", 25, Audience.RETURNING));
        assertSame(FALLBACK, state.pick("events.example.org", 15, Audience.ANY));
    }

    @Test
    void nextApplicableScheduleCanWin() {
        State state = stateWith(List.of(SCHEDULED, SECOND));
        assertSame(SECOND, state.pick("secondary.example.org", 15, Audience.ANY));
    }

    private static State stateWith(List<RenderedMotd> scheduled) {
        return new State(List.of(FALLBACK, SCHEDULED), scheduled, List.of(), false, 0, 100,
                false, "", -1, false, Component.empty());
    }

    private static RenderedMotd profile(String id, List<String> hosts, int min, int max, Audience audience) {
        return new RenderedMotd(id, Component.text(id), Component.empty(), null, hosts, min, max, 1, audience);
    }
}
