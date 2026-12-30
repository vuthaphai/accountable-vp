package com.accountable.adapter.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.accountable.adapter.entity.Activity;
import com.accountable.adapter.entity.Contact;
import com.accountable.adapter.entity.Deal;
import com.accountable.adapter.entity.Organization;
import com.accountable.adapter.service.AccountableService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class AdapterController {
	private final AccountableService service;

	public AdapterController(AccountableService service) {
		this.service = service;
	}

	@GetMapping("/organizations")
	public Flux<Organization> organizations(@RequestParam(defaultValue = "") String search) {
		return service.organizations(search);
	}

	@GetMapping("/organizations/{id}")
	public Mono<Organization> organization(@PathVariable Long id) {
		return service.organization(id);
	}

	@PostMapping("/organizations")
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Organization> createOrganization(@RequestBody Organization organization) {
		return service.createOrganization(organization);
	}

	@PutMapping("/organizations/{id}")
	public Mono<Organization> updateOrganization(@PathVariable Long id, @RequestBody Organization organization) {
		return service.updateOrganization(id, organization);
	}

	@DeleteMapping("/organizations/{id}")
	public Mono<Void> deleteOrganization(@PathVariable Long id) {
		return service.deleteOrganization(id);
	}

	@GetMapping("/contacts")
	public Flux<Contact> contacts(@RequestParam(defaultValue = "") String search,
			@RequestParam(required = false) String status) {
		return service.contacts(search, status);
	}

	@GetMapping("/contacts/{id}")
	public Mono<Contact> contact(@PathVariable Long id) {
		return service.contact(id);
	}

	@PostMapping("/contacts")
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Contact> createContact(@RequestBody Contact contact) {
		return service.createContact(contact);
	}

	@PutMapping("/contacts/{id}")
	public Mono<Contact> updateContact(@PathVariable Long id, @RequestBody Contact contact) {
		return service.updateContact(id, contact);
	}

	@DeleteMapping("/contacts/{id}")
	public Mono<Void> deleteContact(@PathVariable Long id) {
		return service.deleteContact(id);
	}

	@GetMapping("/deals")
	public Flux<Deal> deals(@RequestParam(defaultValue = "") String search,
			@RequestParam(required = false) String stage) {
		return service.deals(search, stage);
	}

	@GetMapping("/deals/{id}")
	public Mono<Deal> deal(@PathVariable Long id) {
		return service.deal(id);
	}

	@PostMapping("/deals")
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Deal> createDeal(@RequestBody Deal deal) {
		return service.createDeal(deal);
	}

	@PutMapping("/deals/{id}")
	public Mono<Deal> updateDeal(@PathVariable Long id, @RequestBody Deal deal) {
		return service.updateDeal(id, deal);
	}

	@DeleteMapping("/deals/{id}")
	public Mono<Void> deleteDeal(@PathVariable Long id) {
		return service.deleteDeal(id);
	}

	@PostMapping("/deals/{id}/move")
	public Mono<Deal> moveDeal(@PathVariable Long id, @RequestBody Map<String, Object> move) {
		return service.moveDeal(id, move);
	}

	@GetMapping("/activities")
	public Flux<Activity> activities(@RequestParam(required = false) Long contactId,
			@RequestParam(required = false) Long dealId) {
		return service.activities(contactId, dealId);
	}

	@PostMapping("/activities")
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<Activity> createActivity(@RequestBody Activity activity) {
		return service.createActivity(activity);
	}

	@PutMapping("/activities/{id}")
	public Mono<Activity> updateActivity(@PathVariable Long id, @RequestBody Activity activity) {
		return service.updateActivity(id, activity);
	}

	@DeleteMapping("/activities/{id}")
	public Mono<Void> deleteActivity(@PathVariable Long id) {
		return service.deleteActivity(id);
	}

	@PostMapping("/activities/{id}/done")
	public Mono<Activity> markFollowUpDone(@PathVariable Long id) {
		return service.markFollowUpDone(id);
	}

	@GetMapping("/contacts/{id}/timeline")
	public Flux<Object> contactTimeline(@PathVariable Long id) {
		return service.contactTimeline(id);
	}

	@GetMapping("/deals/{id}/timeline")
	public Flux<Object> dealTimeline(@PathVariable Long id) {
		return service.dealTimeline(id);
	}

	@GetMapping("/follow-ups")
	public Flux<Activity> followUps() {
		return service.followUps();
	}

	@GetMapping("/dashboard")
	public Mono<Map<String, Object>> dashboard() {
		return service.dashboard();
	}
}
