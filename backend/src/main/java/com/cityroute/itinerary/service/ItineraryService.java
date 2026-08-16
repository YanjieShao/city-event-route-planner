package com.cityroute.itinerary.service;

import com.cityroute.auth.domain.UserAccount;
import com.cityroute.auth.repository.UserAccountRepository;
import com.cityroute.common.error.BusinessException;
import com.cityroute.common.error.ErrorCode;
import com.cityroute.itinerary.domain.ItineraryStatus;
import com.cityroute.itinerary.domain.SavedItinerary;
import com.cityroute.itinerary.domain.SavedSkip;
import com.cityroute.itinerary.domain.SavedStop;
import com.cityroute.itinerary.repository.SavedItineraryRepository;
import com.cityroute.notification.service.DisruptionAlertService;
import com.cityroute.plan.service.PlanService;
import com.cityroute.plan.solver.ItineraryPlan;
import com.cityroute.plan.solver.PlannedStop;
import com.cityroute.plan.solver.SkippedStop;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class ItineraryService {

    private final SavedItineraryRepository itineraries;
    private final UserAccountRepository users;
    private final PlanService plans;
    private final DisruptionAlertService alerts;
    private final Clock clock;

    public ItineraryService(SavedItineraryRepository itineraries,
                            UserAccountRepository users,
                            PlanService plans,
                            DisruptionAlertService alerts,
                            Clock clock) {
        this.itineraries = itineraries;
        this.users = users;
        this.plans = plans;
        this.alerts = alerts;
        this.clock = clock;
    }

    @Transactional
    public SavedItinerary save(Long userId, String title, PlanService.PlanCommand command) {
        UserAccount user = users.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "Unknown user"));
        PlanService.PlanResult result = plans.plan(command);
        SavedItinerary saved = itineraries.save(fromPlan(user, title, result));
        alerts.notifyFor(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<SavedItinerary> list(Long userId) {
        return itineraries.findByUserIdWithStops(userId);
    }

    @Transactional(readOnly = true)
    public SavedItinerary get(Long userId, Long id) {
        SavedItinerary saved = itineraries.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Itinerary not found"));
        saved.getSkips().size();
        return saved;
    }

    @Transactional
    public void delete(Long userId, Long id) {
        SavedItinerary saved = get(userId, id);
        itineraries.delete(saved);
    }

    private SavedItinerary fromPlan(UserAccount user, String title, PlanService.PlanResult result) {
        ItineraryPlan plan = result.plan();
        SavedItinerary saved = new SavedItinerary();
        saved.setUser(user);
        saved.setTitle(title == null || title.isBlank() ? defaultTitle(plan) : title);
        saved.setStatus(ItineraryStatus.SAVED);
        saved.setOriginLat(plan.origin().lat());
        saved.setOriginLng(plan.origin().lng());
        saved.setStartAt(plan.startAt());
        saved.setLatestReturnAt(plan.latestReturnAt());
        saved.setOptimizationMode(plan.mode());
        saved.setScore(plan.score());
        saved.setWalkMinutes(plan.totalWalkMinutes());
        saved.setExplanation(result.explanation().content());
        saved.setGeneratedBy(result.explanation().generatedBy());
        saved.setCreatedAt(Instant.now(clock));
        int seq = 0;
        for (PlannedStop stop : plan.stops()) {
            SavedStop row = new SavedStop();
            row.setItinerary(saved);
            row.setSeq(seq++);
            row.setCandidateId(stop.candidateId());
            row.setName(stop.name());
            row.setLat(stop.point().lat());
            row.setLng(stop.point().lng());
            row.setArriveAt(stop.arriveAt());
            row.setDepartAt(stop.departAt());
            row.setWalkMinutes(stop.walkMinutes());
            row.setWaitMinutes(stop.waitMinutes());
            row.setStayMinutes(stop.stayMinutes());
            saved.getStops().add(row);
        }
        for (SkippedStop skip : plan.skipped()) {
            SavedSkip row = new SavedSkip();
            row.setItinerary(saved);
            row.setCandidateId(skip.candidateId());
            row.setName(skip.name());
            row.setReason(skip.reason().name());
            row.setDetail(skip.detail());
            saved.getSkips().add(row);
        }
        return saved;
    }

    private static String defaultTitle(ItineraryPlan plan) {
        if (plan.stops().isEmpty()) {
            return "Empty Dublin day";
        }
        return plan.stops().getFirst().name() + " day";
    }
}
