package com.arenella.recruit.campaigns.adapters;

import com.arenella.recruit.adapters.events.CandidateDeletedEvent;
import com.arenella.recruit.adapters.events.CandidateUpdateEvent;
import com.arenella.recruit.adapters.events.CandidateUpdatedEvent;
import com.arenella.recruit.adapters.events.IMMessageCreatedEvent;
import com.arenella.recruit.adapters.events.IMMessageReadEvent;
import com.arenella.recruit.adapters.events.InternalEmailSentEvent;
import com.arenella.recruit.adapters.events.ListingAddedEvent;
import com.arenella.recruit.adapters.events.ListingDeletedEvent;
import com.arenella.recruit.adapters.events.RecruiterCreatedEvent;
import com.arenella.recruit.adapters.events.RecruiterDeletedEvent;
import com.arenella.recruit.adapters.events.RecruiterNoOpenSubscriptionEvent;
import com.arenella.recruit.adapters.events.RecruiterUpdatedEvent;
import com.arenella.recruit.adapters.events.SubscriptionAddedEvent;
import com.arenella.recruit.candidates.adapters.CandidateCreatedEvent;

/**
* Defines Listeners for incoming events from External services
* @author K parkings
*/
public interface CampaignsExternalEventListener {

	/**
	* Listens for events for the creation of a new recruiter
	* @param event - Recruiter created
	*/
	public void listenForRecruiterCreatedEvent(RecruiterCreatedEvent event);

	/**
	* Listens for events for the updating of an existing recruiter
	* @param event - Recruiter update
	*/
	public void listenForRecruiterUpdatedEvent(RecruiterUpdatedEvent event);
	
	/**
	* Listens for SubscriptionAddedEvent 
	* @param event - SubscriptionAddedEvent
	*/
	public void listenForSubscriptionAddedEvent(SubscriptionAddedEvent event);

	/**
	* Listens for RecruiterNoOpenSubscriptionEvent 
	* @param event - RecruiterNoOpenSubscriptionEvent
	*/
	public void listenForRecruiterNoOpenSubscriptionsEvent(RecruiterNoOpenSubscriptionEvent recruiterNoOpenSubscriptionEvent);

	/**
	* Listens for Event informing that a Recruiter has been deleted
	* @param event
	*/
	public void listenForRecruiterAccountDeletedEvent(RecruiterDeletedEvent recruiterDeletedEvent);
	
	/**
	* Listens for Event informing that a Recruiter has been deleted
	* @param event
	*/
	public void listenForRecruiterDeletedEvent(RecruiterDeletedEvent event);

	/**
	* Listens for events stating a Candidate has been updated
	* @param candidateUpdateEvent
	*/
	public void listenFor(CandidateUpdateEvent candidateUpdateEvent);

	/**
	* Listens for events stating candidate has been deleted
	* @param candidateDeletedEvent
	*/
	public void listenFor(CandidateDeletedEvent candidateDeletedEvent);

	/**
	* Listens for event stating candidate has been updated
	* @param candidateUpdatedEvent
	*/
	public void listenFor(CandidateUpdatedEvent candidateUpdatedEvent);

	/**
	* Listens for event stating candidate has been created
	* @param candidateCreatedEvent
	*/
	public void listenFor(CandidateCreatedEvent candidateCreatedEvent);
	
	/**
	* Listens for an event stating that an Instant message was created
	* @param imMessageCreatedEvent - Details of the IM
	*/
	public void listenFor(IMMessageCreatedEvent imMessageCreatedEvent);
	
	/**
	* Listens for an event stating that an Instant message was read
	* @param imMessageReadEvent - Details of the IM
	*/
	public void listenFor(IMMessageReadEvent imMessageReadEvent);
	
	/**
	* Listens for an Event indicating that an internal email was sent
	* @param event - Details of the sent internal email
	*/
	public void listenFor(InternalEmailSentEvent event);
	
	/**
	* Listens for an Event indicating that a Listing was created
	* @param event - Details of created Listing
	*/
	public void listenFor(ListingAddedEvent event);

	/**
	* Listens for an Event indicating that a Listing was deleted
	* @param event - Details of the deleted Listing
	*/
	public void listenFor(ListingDeletedEvent event);
	
}