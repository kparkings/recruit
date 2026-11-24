package com.arenella.recruit.listings.adapters;

import com.arenella.recruit.adapters.events.ListingAddedEvent;
import com.arenella.recruit.adapters.events.ListingDeletedEvent;
import com.arenella.recruit.emailservice.adapters.RequestSendEmailCommand;

/**
* Defines functionality for publishing Events to external services 
* @author K Parkings
*/
public interface ExternalEventPublisher {

	/**
	* Requests an email is sent to the recruiter who owns the listing 
	* @param command - Command containing details for email
	*/
	public void publicRequestSendListingContactEmailCommand(RequestListingContactEmailCommand command);

	/**
	* Requests an email is sent to the recruiter who owns the listing from an authenticated Candidate
	* @param command - Command containing details for email
	*/
	public void publicRequestSendListingContactEmailCommand(CandidateRequestListingContactEmailCommand command);
	
	/**
	* Sends command to send email to Candidate to inform them their is a new listing Matching 
	* the Alert the created
	* @param command - contains details about the Hit
	*/
	public void RequestSendListingAlertHitEmailCommand(RequestSendEmailCommand command);

	/**
	* Publishes an event informing of the creation of a new Listing
	* @param event - Details of created Listing
	*/
	public void publishListingAddedEvent(ListingAddedEvent event);

	/**
	* Published an Event informing of the deletion of a Listing
	* @param event - Details of the deleted Listing
	*/
	public void publishListingDeletedEvent(ListingDeletedEvent event);
	
}
