package com.arenella.recruit.emailservice.adapters;

import org.springframework.stereotype.Service;

import com.arenella.recruit.adapters.events.InternalEmailSentEvent;
import com.arenella.recruit.campaigns.adapters.CampaignsExternalEventListener;

/**
* An implementation of the Publisher for when the system is still using a Monolith architecture. If we move
* to an MS architecture then an implementation would write to an event log of queue. As we are using a monolith 
* at present the implementation simply calls the services that would be listing for the events directly. 
*/
@Service
public class EmailExternalEventPublisherMonolithExternalEventPublisher implements EmailExternalEventPublisher{

	private final CampaignsExternalEventListener campaignListener;
	
	/**
	* Constructor  
	* @param campaignListener - Listens for events
	*/
	public EmailExternalEventPublisherMonolithExternalEventPublisher(CampaignsExternalEventListener campaignListener) {
		this.campaignListener = campaignListener;
	}
	
	/**
	* Refer to the EmailExternalEventPublisher interface for details 
	*/	
	@Override
	public void publish(InternalEmailSentEvent event) {
		this.campaignListener.listenFor(event);
	}

}
