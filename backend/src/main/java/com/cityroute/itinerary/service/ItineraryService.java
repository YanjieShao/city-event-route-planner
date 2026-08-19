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
import com.cityroute.plan.solver.DayPlan;
import com.cityroute.plan.solver.PlannedStop;
import com.cityroute.plan.solver.SkippedStop;
import com.cityroute.plan.solver.TripPlan;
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
        SavedItinerary saved = itineraries.save(fromPlan(user, title, result, command.originName()));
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

    private SavedItinerary fromPlan(UserAccount user, String title, PlanService.PlanResult result, String originName) {
        TripPlan trip = result.trip();
        SavedItinerary saved = new SavedItinerary();
        saved.setUser(user);
        saved.setCity(trip.city());
        saved.setTitle(title == null || title.isBlank() ? defaultTitle(trip) : title);
        saved.setStatus(ItineraryStatus.SAVED);
        saved.setOriginLat(trip.origin().lat());
        saved.setOriginLng(trip.origin().lng());
        saved.setOriginName(originName == null || originName.isBlank()
                ? trip.city().originName()
                : originName.trim());
        saved.setStartAt(trip.days().isEmpty() ? Instant.now(clock) : trip.days().getFirst().startAt());
        saved.setLatestReturnAt(trip.days().isEmpty() ? Instant.now(clock) : trip.days().getLast().latestReturnAt());
        saved.setDayCount(trip.dayCount());
        saved.setOptimizationMode(trip.mode());
        saved.setScore(trip.score());
        saved.setWalkMinutes(trip.totalWalkMinutes());
        saved.setExplanation(result.explanation().content());
        saved.setGeneratedBy(result.explanation().generatedBy());
        saved.setCreatedAt(Instant.now(clock));
        int seq = 0;
        for (DayPlan day : trip.days()) {
            for (PlannedStop stop : day.stops()) {
                SavedStop row = new SavedStop();
                row.setItinerary(saved);
                row.setDayIndex(day.dayIndex());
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
                row.setCategory(stop.category() == null ? null : stop.category().name());
                row.setTravelMode(stop.travelMode() == null ? "WALK" : stop.travelMode().name());
                row.setDescription(stop.description());
                row.setIncludeReason(stop.includeReason() == null ? null : stop.includeReason().name());
                row.setIncludeDetail(stop.includeDetail());
                saved.getStops().add(row);
            }
        }
        for (SkippedStop skip : trip.skipped()) {
            SavedSkip row = new SavedSkip();
            row.setItinerary(saved);
            row.setCandidateId(skip.candidateId());
            row.setName(skip.name());
            row.setCategory(skip.category() == null ? null : skip.category().name());
            row.setReason(skip.reason().name());
            row.setDetail(skip.detail());
            saved.getSkips().add(row);
        }
        return saved;
    }

    private static String defaultTitle(TripPlan trip) {
        String span = trip.dayCount() == 1 ? "day trip" : trip.dayCount() + "-day trip";
        return trip.city().displayName() + " " + span;
    }
}
