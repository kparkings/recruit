package com.arenella.recruit.emailservice.adapters;

import com.arenella.recruit.adapters.events.InternalEmailSentEvent;

/**
* Defines Events that the Service can Publish 
*/
public interface EmailExternalEventPublisher {

	/**
	* Publishes an Event representing an internal email being sent
	* @param event - Details of email being sent
	*/
	void publish(InternalEmailSentEvent event);
	
}
