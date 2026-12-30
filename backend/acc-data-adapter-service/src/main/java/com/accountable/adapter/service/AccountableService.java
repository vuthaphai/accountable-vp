package com.accountable.adapter.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.accountable.adapter.entity.Activity;
import com.accountable.adapter.entity.Contact;
import com.accountable.adapter.entity.Deal;
import com.accountable.adapter.entity.Organization;
import com.accountable.adapter.entity.StageHistory;
import com.accountable.adapter.exception.ResourceNotFoundException;
import com.accountable.adapter.repository.ActivityRepository;
import com.accountable.adapter.repository.ContactRepository;
import com.accountable.adapter.repository.DealRepository;
import com.accountable.adapter.repository.OrganizationRepository;
import com.accountable.adapter.repository.StageHistoryRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class AccountableService {
	private final OrganizationRepository organizations;
	private final ContactRepository contacts;
	private final DealRepository deals;
	private final ActivityRepository activities;
	private final StageHistoryRepository history;

	public AccountableService(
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

	public Flux<Organization> organizations(String search) {
		return search.isBlank() ? organizations.findAll().sort((a, b) -> a.name().compareToIgnoreCase(b.name()))
				: organizations.search(search);
	}

	public Mono<Organization> organization(Long id) {
		return organizations.findById(id)
				.switchIfEmpty(Mono.error(new ResourceNotFoundException("Organization")));
	}

	public Mono<Organization> createOrganization(Organization organization) {
		return organizations.save(new Organization(null, organization.name(), organization.website(),
				organization.industry(), organization.notes()));
	}

	public Mono<Organization> updateOrganization(Long id, Organization organization) {
		return organizations.findById(id).flatMap(existing -> organizations.save(
				new Organization(id, organization.name(), organization.website(), organization.industry(),
						organization.notes())));
	}

	public Mono<Void> deleteOrganization(Long id) {
		return organizations.deleteById(id);
	}

	public Flux<Contact> contacts(String search, String status) {
		if (status != null && !status.isBlank()) {
			return contacts.byStatus(status);
		}
		return search.isBlank() ? contacts.findAll().sort((a, b) -> a.name().compareToIgnoreCase(b.name()))
				: contacts.search(search);
	}

	public Mono<Contact> contact(Long id) {
		return contacts.findById(id)
				.switchIfEmpty(Mono.error(new ResourceNotFoundException("Contact")));
	}

	public Mono<Contact> createContact(Contact contact) {
		return contacts.save(new Contact(null, contact.name(), contact.email(), contact.phone(),
				contact.jobTitle(), contact.organizationId(), contact.status()));
	}

	public Mono<Contact> updateContact(Long id, Contact contact) {
		return contacts.findById(id).flatMap(existing -> contacts.save(
				new Contact(id, contact.name(), contact.email(), contact.phone(), contact.jobTitle(),
						contact.organizationId(), contact.status())));
	}

	public Mono<Void> deleteContact(Long id) {
		return contacts.deleteById(id);
	}

	public Flux<Deal> deals(String search, String stage) {
		if (stage != null && !stage.isBlank()) {
			return deals.byStage(stage);
		}
		return search.isBlank() ? deals.findAll().sort((a, b) -> a.pipelinePosition().compareTo(b.pipelinePosition()))
				: deals.search(search);
	}

	public Mono<Deal> deal(Long id) {
		return deals.findById(id)
				.switchIfEmpty(Mono.error(new ResourceNotFoundException("Deal")));
	}

	public Mono<Deal> createDeal(Deal deal) {
		Integer probability = deal.probability() == null ? defaultProbability(deal.stage()) : deal.probability();
		Integer position = deal.pipelinePosition() == null ? 1 : deal.pipelinePosition();
		return deals.save(new Deal(null, deal.name(), deal.organizationId(), deal.mainContactId(), deal.stage(),
				deal.valueUsd(), probability, deal.expectedCloseDate(), deal.actualCloseDate(), position));
	}

	public Mono<Deal> updateDeal(Long id, Deal deal) {
		return deals.findById(id).flatMap(existing -> {
			Integer probability = existing.stage().equals(deal.stage())
					? (deal.probability() == null ? existing.probability() : deal.probability())
					: defaultProbability(deal.stage());
			return deals.save(new Deal(id, deal.name(), deal.organizationId(), deal.mainContactId(), deal.stage(),
					deal.valueUsd(), probability, deal.expectedCloseDate(), deal.actualCloseDate(),
					deal.pipelinePosition() == null ? existing.pipelinePosition() : deal.pipelinePosition()));
		});
	}

	public Mono<Void> deleteDeal(Long id) {
		return deals.deleteById(id);
	}

	public Mono<Deal> moveDeal(Long id, Map<String, Object> move) {
		String stage = String.valueOf(move.get("stage"));
		int position = Integer.parseInt(String.valueOf(move.getOrDefault("position", 1)));
		return deals.findById(id).flatMap(existing -> {
			boolean stageChanged = !existing.stage().equalsIgnoreCase(stage);
			int probability = stageChanged ? defaultProbability(stage) : existing.probability();
			Deal moved = new Deal(existing.id(), existing.name(), existing.organizationId(), existing.mainContactId(),
					stage, existing.valueUsd(), probability, existing.expectedCloseDate(),
					existing.actualCloseDate(), position);
			Mono<Deal> saved = deals.save(moved);
			if (!stageChanged) {
				return saved;
			}
			String description = "Moved from " + existing.stage() + " to " + stage;
			return saved.flatMap(result -> history.save(
					new StageHistory(null, result.id(), description, LocalDateTime.now())).thenReturn(result));
		});
	}

	public Flux<Activity> activities(Long contactId, Long dealId) {
		if (contactId != null || dealId != null) {
			return activities.timeline(contactId == null ? -1 : contactId, dealId == null ? -1 : dealId);
		}
		return activities.findAll();
	}

	public Mono<Activity> createActivity(Activity activity) {
		LocalDateTime occurred = activity.occurredAt() == null ? LocalDateTime.now() : activity.occurredAt();
		Boolean done = activity.done() == null ? false : activity.done();
		return activities.save(new Activity(null, activity.type(), activity.contactId(), activity.dealId(),
				activity.description(), occurred, activity.followUpDate(), done));
	}

	public Mono<Activity> updateActivity(Long id, Activity activity) {
		return activities.findById(id).flatMap(existing -> activities.save(
				new Activity(id, activity.type(), activity.contactId(), activity.dealId(), activity.description(),
						activity.occurredAt() == null ? existing.occurredAt() : activity.occurredAt(),
						activity.followUpDate(), activity.done() == null ? false : activity.done())));
	}

	public Mono<Void> deleteActivity(Long id) {
		return activities.deleteById(id);
	}

	public Mono<Activity> markFollowUpDone(Long id) {
		return activities.findById(id).flatMap(existing -> activities.save(
				new Activity(id, existing.type(), existing.contactId(), existing.dealId(), existing.description(),
						existing.occurredAt(), existing.followUpDate(), true)));
	}

	public Flux<Object> contactTimeline(Long id) {
		return activities.timeline(id, -1L).map(activity -> (Object) activity);
	}

	public Flux<Object> dealTimeline(Long id) {
		return Flux.concat(
				activities.timeline(-1L, id).map(activity -> (Object) activity),
				history.byDeal(id).map(entry -> (Object) entry));
	}

	public Flux<Activity> followUps() {
		return activities.openFollowUps();
	}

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

	public static int defaultProbability(String stage) {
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
}
