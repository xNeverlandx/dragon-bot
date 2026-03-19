package com.mugloar.dragon_bot;

import com.mugloar.dragon_bot.model.Ad;
import com.mugloar.dragon_bot.service.MissionFilterService;
import com.mugloar.dragon_bot.utils.ProbabilityMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MissionFilterServiceTest {

    @Mock
    private ProbabilityMapper mapper;

    @InjectMocks
    private MissionFilterService filter;

    @Test
    void chooseBestRejectsRiskyAdsWhenGoldLow() {
        Ad risky = ad("A1", "risky", 300, 5);
        Ad safe = ad("B1", "safe", 100, 5);

        when(mapper.getProbabilityValue("risky")).thenReturn(0.2);
        when(mapper.getProbabilityValue("safe")).thenReturn(0.8);

        Optional<Ad> result = filter.chooseBest(List.of(risky, safe), 150);

        assertThat(result).isPresent();
        assertThat(result.get().getAdId()).isEqualTo("B1");
    }

    @Test
    void urgencyBonusPrefersExpiringMission() {
        Ad late = ad("C1", "med", 200, 2);
        Ad relaxed = ad("D1", "med", 200, 6);

        when(mapper.getProbabilityValue("med")).thenReturn(0.7);

        Optional<Ad> result = filter.chooseBest(List.of(late, relaxed), 600);

        assertThat(result).isPresent();
        assertThat(result.get().getAdId()).isEqualTo("C1");
    }

    @Test
    void handlesNullProbability() {
        Ad a1 = ad("E1", null, 150, 5);
        Ad a2 = ad("E2", "safe", 140, 5);

        when(mapper.getProbabilityValue(null)).thenReturn(0.5);
        when(mapper.getProbabilityValue("safe")).thenReturn(0.8);

        Optional<Ad> result = filter.chooseBest(List.of(a1, a2), 500);

        assertThat(result).isPresent();
        assertThat(result.get().getAdId()).isEqualTo("E2");
    }

    @Test
    void prefersHigherRewardWhenProbabilitySame() {
        Ad low = ad("F1", "med", 100, 5);
        Ad high = ad("F2", "med", 200, 5);

        when(mapper.getProbabilityValue("med")).thenReturn(0.7);

        Optional<Ad> result = filter.chooseBest(List.of(low, high), 500);

        assertThat(result).isPresent();
        assertThat(result.get().getAdId()).isEqualTo("F2");
    }

    @Test
    void prefersLowerExpiresWhenAllEqual() {
        Ad fast = ad("G1", "med", 150, 2);
        Ad slow = ad("G2", "med", 150, 6);

        when(mapper.getProbabilityValue("med")).thenReturn(0.7);

        Optional<Ad> result = filter.chooseBest(List.of(fast, slow), 500);

        assertThat(result).isPresent();
        assertThat(result.get().getAdId()).isEqualTo("G1");
    }

    @Test
    void fallsBackToSafestWhenAllScorePoorly() {
        Ad risky = ad("X1", "risky", 20, 7);
        Ad safer = ad("X2", "lessrisky", 15, 6);

        when(mapper.getProbabilityValue("risky")).thenReturn(0.2);
        when(mapper.getProbabilityValue("lessrisky")).thenReturn(0.4);

        Optional<Ad> result = filter.chooseBest(List.of(risky, safer), 100);

        assertThat(result).isPresent();
        assertThat(result.get().getAdId()).isEqualTo("X2");
    }

    private Ad ad(String id, String prob, int reward, int expires) {
        Ad ad = new Ad();
        ad.setAdId(id);
        ad.setProbability(prob);
        ad.setReward(reward);
        ad.setExpiresIn(expires);
        return ad;
    }
}
