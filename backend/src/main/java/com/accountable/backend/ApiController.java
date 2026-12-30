package com.accountable.backend;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class ApiController {
	private final OrganizationRepository organizations;
	private final ContactRepository contacts;
	private final DealRepository deals;
	private final ActivityRepository activities;
	private final StageHistoryRepository history;

	public ApiController(
			OrganizationRepository organizations,
			ContactRepository contacts,
			DealRepository deals,
			ActivityRepository activities,
			StageHistoryRepository history) {
		this.organizations = organizations;
		this.contacts = contacts;
		this.deals = deals;
		this.activities = activities;
		this.history = history;
	}

	@GetMapping("/organizations")
	public Flux<Organization> organizations(@RequestParam(defaultValue = "") String search) {
		return search.isBlank() ? organizations.findAll().sort((a, b) -> a.name().compareToIgnoreCase(b.name()))
				: organizations.search(search);
	}

	@GetMapping("/organizations/{id}")
	public Mono<Organization> organization(@PathVariable Long id) {
		return organizations.findById(id).switchIfEmpty(Mono.error(notFound("Organization")));
	}

	@PostMapping("/organizations")
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Organization> createOrganization(@RequestBody Organization organization) {
		return organizations.save(new Organization(null, organization.name(), organization.website(),
				organization.industry(), organization.notes()));
	}

	@PutMapping("/organizations/{id}")
	public Mono<Organization> updateOrganization(@PathVariable Long id, @RequestBody Organization organization) {
		return organizations.findById(id).flatMap(existing -> organizations.save(
				new Organization(id, organization.name(), organization.website(), organization.industry(), organization.notes())))
				.switchIfEmpty(Mono.error(notFound("Organization")));
	}

	@DeleteMapping("/organizations/{id}")
	public Mono<Void> deleteOrganization(@PathVariable Long id) {
		return organizations.existsById(id).flatMap(found -> found ? organizations.deleteById(id)
				: Mono.error(notFound("Organization")));
	}

	@GetMapping("/contacts")
	public Flux<Contact> contacts(@RequestParam(defaultValue = "") String search,
			@RequestParam(required = false) String status) {
		if (status != null && !status.isBlank()) {
			return contacts.byStatus(status);
		}
		return search.isBlank() ? contacts.findAll().sort((a, b) -> a.name().compareToIgnoreCase(b.name()))
				: contacts.search(search);
	}

	@GetMapping("/contacts/{id}")
	public Mono<Contact> contact(@PathVariable Long id) {
		return contacts.findById(id).switchIfEmpty(Mono.error(notFound("Contact")));
	}

	@PostMapping("/contacts")
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Contact> createContact(@RequestBody Contact contact) {
		return contacts.save(new Contact(null, contact.name(), contact.email(), contact.phone(),
				contact.jobTitle(), contact.organizationId(), contact.status()));
	}

	@PutMapping("/contacts/{id}")
	public Mono<Contact> updateContact(@PathVariable Long id, @RequestBody Contact contact) {
		return contacts.findById(id).flatMap(existing -> contacts.save(
				new Contact(id, contact.name(), contact.email(), contact.phone(), contact.jobTitle(),
						contact.organizationId(), contact.status())))
				.switchIfEmpty(Mono.error(notFound("Contact")));
	}

	@DeleteMapping("/contacts/{id}")
	public Mono<Void> deleteContact(@PathVariable Long id) {
		return contacts.existsById(id).flatMap(found -> found ? contacts.deleteById(id)
				: Mono.error(notFound("Contact")));
	}

	@GetMapping("/deals")
	public Flux<Deal> deals(@RequestParam(defaultValue = "") String search,
			@RequestParam(required = false) String stage) {
		if (stage != null && !stage.isBlank()) {
			return deals.byStage(stage);
		}
		return search.isBlank() ? deals.findAll().sort((a, b) -> a.pipelinePosition().compareTo(b.pipelinePosition()))
				: deals.search(search);
	}

	@GetMapping("/deals/{id}")
	public Mono<Deal> deal(@PathVariable Long id) {
		return deals.findById(id).switchIfEmpty(Mono.error(notFound("Deal")));
	}

	@PostMapping("/deals")
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Deal> createDeal(@RequestBody Deal deal) {
		Integer probability = deal.probability() == null ? defaultProbability(deal.stage()) : deal.probability();
		Integer position = deal.pipelinePosition() == null ? 1 : deal.pipelinePosition();
		return deals.save(new Deal(null, deal.name(), deal.organizationId(), deal.mainContactId(), deal.stage(),
				deal.valueUsd(), probability, deal.expectedCloseDate(), deal.actualCloseDate(), position));
	}

	@PutMapping("/deals/{id}")
	public Mono<Deal> updateDeal(@PathVariable Long id, @RequestBody Deal deal) {
		return deals.findById(id).flatMap(existing -> {
			Integer probability = existing.stage().equals(deal.stage())
					? (deal.probability() == null ? existing.probability() : deal.probability())
					: defaultProbability(deal.stage());
			return deals.save(new Deal(id, deal.name(), deal.organizationId(), deal.mainContactId(), deal.stage(),
					deal.valueUsd(), probability, deal.expectedCloseDate(), deal.actualCloseDate(),
					deal.pipelinePosition() == null ? existing.pipelinePosition() : deal.pipelinePosition()));
		}).switchIfEmpty(Mono.error(notFound("Deal")));
	}

	@DeleteMapping("/deals/{id}")
	public Mono<Void> deleteDeal(@PathVariable Long id) {
		return deals.existsById(id).flatMap(found -> found ? deals.deleteById(id)
				: Mono.error(notFound("Deal")));
	}

	@PostMapping("/deals/{id}/move")
	public Mono<Deal> moveDeal(@PathVariable Long id, @RequestBody Map<String, Object> move) {
		String stage = String.valueOf(move.get("stage"));
		int position = Integer.parseInt(String.valueOf(move.getOrDefault("position", 1)));
		return deals.findById(id).flatMap(existing -> {
			boolean stageChanged = !existing.stage().equalsIgnoreCase(stage);
			int probability = stageChanged ? defaultProbability(stage) : existing.probability();
			Deal moved = new Deal(existing.id(), existing.name(), existing.organizationId(), existing.mainContactId(),
					stage, existing.valueUsd(), probability, existing.expectedCloseDate(), existing.actualCloseDate(), position);
			Mono<Deal> saved = deals.save(moved);
			if (!stageChanged) {
				return saved;
			}
			String description = "Moved from " + existing.stage() + " to " + stage;
			return saved.flatMap(result -> history.save(
					new StageHistory(null, result.id(), description, LocalDateTime.now())).thenReturn(result));
		}).switchIfEmpty(Mono.error(notFound("Deal")));
	}

	@GetMapping("/activities")
	public Flux<Activity> activities(@RequestParam(required = false) Long contactId,
			@RequestParam(required = false) Long dealId) {
		if (contactId != null || dealId != null) {
			return activities.timeline(contactId == null ? -1 : contactId, dealId == null ? -1 : dealId);
		}
		return activities.findAll();
	}

	@PostMapping("/activities")
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Activity> createActivity(@RequestBody Activity activity) {
		LocalDateTime occurred = activity.occurredAt() == null ? LocalDateTime.now() : activity.occurredAt();
		Boolean done = activity.done() == null ? false : activity.done();
		return activities.save(new Activity(null, activity.type(), activity.contactId(), activity.dealId(),
				activity.description(), occurred, activity.followUpDate(), done));
	}

	@PutMapping("/activities/{id}")
	public Mono<Activity> updateActivity(@PathVariable Long id, @RequestBody Activity activity) {
		return activities.findById(id).flatMap(existing -> activities.save(
				new Activity(id, activity.type(), activity.contactId(), activity.dealId(), activity.description(),
						activity.occurredAt() == null ? existing.occurredAt() : activity.occurredAt(),
						activity.followUpDate(), activity.done() == null ? false : activity.done())))
				.switchIfEmpty(Mono.error(notFound("Activity")));
	}

	@DeleteMapping("/activities/{id}")
	public Mono<Void> deleteActivity(@PathVariable Long id) {
		return activities.existsById(id).flatMap(found -> found ? activities.deleteById(id)
				: Mono.error(notFound("Activity")));
	}

	@PostMapping("/activities/{id}/done")
	public Mono<Activity> markFollowUpDone(@PathVariable Long id) {
		return activities.findById(id).flatMap(existing -> activities.save(
				new Activity(id, existing.type(), existing.contactId(), existing.dealId(), existing.description(),
						existing.occurredAt(), existing.followUpDate(), true)))
				.switchIfEmpty(Mono.error(notFound("Activity")));
	}

	@GetMapping("/contacts/{id}/timeline")
	public Flux<Object> contactTimeline(@PathVariable Long id) {
		return activities.timeline(id, -1L).map(activity -> (Object) activity);
	}

	@GetMapping("/deals/{id}/timeline")
	public Flux<Object> dealTimeline(@PathVariable Long id) {
		return Flux.concat(
				activities.timeline(-1L, id).map(activity -> (Object) activity),
				history.byDeal(id).map(entry -> (Object) entry));
	}

	@GetMapping("/follow-ups")
	public Flux<Activity> followUps() {
		return activities.openFollowUps();
	}

	@GetMapping("/dashboard")
	public Mono<Map<String, Object>> dashboard() {
		Mono<Map<String, Object>> dealsMono = deals.findAll().collectList().map(list -> {
			double openValue = list.stream().filter(d -> !"Won".equals(d.stage()) && !"Lost".equals(d.stage()))
					.mapToDouble(d -> d.valueUsd().doubleValue()).sum();
			double expectedValue = list.stream().filter(d -> !"Won".equals(d.stage()) && !"Lost".equals(d.stage()))
					.mapToDouble(d -> d.valueUsd().doubleValue() * d.probability() / 100.0).sum();
			double wonValue = list.stream().filter(d -> "Won".equals(d.stage()))
					.mapToDouble(d -> d.valueUsd().doubleValue()).sum();
			Map<String, Object> result = new LinkedHashMap<>();
			result.put("openValue", openValue);
			result.put("expectedValue", expectedValue);
			result.put("wonValue", wonValue);
			result.put("deals", list);
			return result;
		});
		Mono<Map<String, Object>> followUpsMono = activities.openFollowUps().collectList().map(list -> Map.of("followUps", list));
		Mono<Map<String, Object>> historyMono = history.findAll().collectList().map(list -> Map.of("recentActivity", list));

		return Mono.zip(dealsMono, followUpsMono, historyMono).map(tuple -> {
			Map<String, Object> result = new LinkedHashMap<>();
			result.putAll(tuple.getT1());
			result.putAll(tuple.getT2());
			result.putAll(tuple.getT3());
			return result;
		});
	}

	private static int defaultProbability(String stage) {
		return switch (stage == null ? "" : stage) {
			case "New" -> 10;
			case "Qualified" -> 25;
			case "Proposal" -> 50;
			case "Negotiation" -> 75;
			case "Won" -> 100;
			case "Lost" -> 0;
			default -> 10;
		};
	}

	private static ResponseStatusException notFound(String type) {
		return new ResponseStatusException(HttpStatus.NOT_FOUND, type + " not found");
	}
}
