package com.arenella.recruit.listings.adapters;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.arenella.recruit.adapters.events.ListingAddedEvent;
import com.arenella.recruit.adapters.events.ListingDeletedEvent;
import com.arenella.recruit.campaigns.adapters.CampaignsExternalEventListener;
import com.arenella.recruit.emailservice.adapters.MessagingEmailServiceExternalEventListener;
import com.arenella.recruit.emailservice.adapters.RequestSendEmailCommand;
import com.arenella.recruit.emailservice.adapters.RequestSendEmailCommand.Attachment;
import com.arenella.recruit.emailservice.beans.Email.EmailRecipient;
import com.arenella.recruit.emailservice.beans.Email.EmailTopic;
import com.arenella.recruit.emailservice.beans.Email.EmailType;
import com.arenella.recruit.emailservice.beans.Email.Sender;
import com.arenella.recruit.emailservice.beans.Email.EmailRecipient.ContactType;
import com.arenella.recruit.emailservice.beans.Email.Sender.SenderType;

/**
* An implementation of ExternalEventPublisher optimized to work when the 
* external services are physically located in the same Monolith.
* 
* Here we are calling we are connecting to the other services directly. If the 
* application is ever split middleware will be needed and this direct dependency
* will no longer exist. As this is a monolith we can connect directly but by adding 
* all the external dependencies into EventPublishers/Listeners it will be easy 
* to split the services at a later date
* 
* @author K Parkings
*/
@Component
public class MonolithListingExternalEventPublisher implements ExternalEventPublisher{

	
	private final CampaignsExternalEventListener 				campaignEventListener; 
	private final MessagingEmailServiceExternalEventListener 	emailServiceListener;
	
	/**
	* Constructor
	* @param campaignEventListener - Event Listener for Campaign service
	* @param emailServiceListener  - Event listener for Email service
	*/
	public MonolithListingExternalEventPublisher(CampaignsExternalEventListener campaignEventListener, MessagingEmailServiceExternalEventListener emailServiceListener) {
		this.campaignEventListener 	= campaignEventListener;
		this.emailServiceListener 	= emailServiceListener;
	}
	
	/**
	* Refer to ExternalEventPublisher for details 
	*/
	@Override
	public void publicRequestSendListingContactEmailCommand(CandidateRequestListingContactEmailCommand command) {
		
		Map<String, Object> modelExt = new HashMap<>();
		modelExt.put("listingName", 	command.getListingName());
		modelExt.put("recipientId", 	command.getRecruiterId());
		
		Map<String, Object> modelInt = new HashMap<>();
		modelInt.put("file", 			command.getFile());
		modelInt.put("fileType", 		command.getFileType());
		modelInt.put("listingName", 	command.getListingName());
		modelInt.put("message", 		command.getMessage());
		modelInt.put("recipientId", 	command.getRecruiterId());
		
		RequestSendEmailCommand cInt = 
				RequestSendEmailCommand
					.builder()
						.emailType(EmailType.INTERN)
						.model(modelInt)
						.persistable(true)
						.recipients(Set.of(new EmailRecipient<UUID>(UUID.randomUUID(), command.getRecruiterId(), ContactType.RECRUITER)))
						.sender(new Sender<>(UUID.randomUUID(), command.getCandidateId(), SenderType.CANDIDATE, "get in email service"))
						.title("Reaction To Job Posting " + command.getListingName())
						.topic(EmailTopic.LISTING_RECRUITER_CONTACT_REQUEST)
						.attachments(this.buildAttachment(command.getFileType(), command.getFile()))
						.externalReference(command.getListingId().toString())
					.build();
		
		this.emailServiceListener.listenForSendEmailCommand(cInt);
		
		RequestSendEmailCommand cExt = 
				RequestSendEmailCommand
					.builder()
						.emailType(EmailType.EXTERN)
						.model(modelExt)
						.persistable(false)
						.recipients(Set.of(new EmailRecipient<UUID>(UUID.randomUUID(), command.getRecruiterId(), ContactType.RECRUITER)))
						.sender(new Sender<>(UUID.randomUUID(), "", SenderType.SYSTEM, "no-reply@arenella-ict.com"))
						.title("Arenella-ICT - Reaction To Job Posting")
						.topic(EmailTopic.LISTING_RECRUITER_CONTACT_REQUEST)
					.build();
		
		this.emailServiceListener.listenForSendEmailCommand(cExt);
		
	}
	
	/**
	* Refer to ExternalEventPublisher for details 
	*/
	@Override
	public void publicRequestSendListingContactEmailCommand(RequestListingContactEmailCommand command) {
	
		Map<String, Object> modelExt = new HashMap<>();
		modelExt.put("listingName", 	command.getListingName());
		modelExt.put("senderName", 		command.getSenderName());
		modelExt.put("recipientId", 	command.getRecruiterId());
		
		Map<String, Object> modelInt = new HashMap<>();
		modelInt.put("file", 			command.getFile());
		modelInt.put("fileType", 		command.getFileType());
		modelInt.put("listingName", 	command.getListingName());
		modelInt.put("message", 		command.getMessage());
		modelInt.put("senderEmail", 	command.getSenderEmail());
		modelInt.put("senderName", 		command.getSenderName());
		modelInt.put("recipientId", 	command.getRecruiterId());
		
		RequestSendEmailCommand cInt = 
				RequestSendEmailCommand
					.builder()
						.emailType(EmailType.INTERN)
						.model(modelInt)
						.persistable(true)
						.recipients(Set.of(new EmailRecipient<UUID>(UUID.randomUUID(), command.getRecruiterId(), ContactType.RECRUITER)))
						.sender(new Sender<>(UUID.randomUUID(), command.getSenderName(), SenderType.UNREGISTERED_USER, command.getSenderEmail()))
						.title("Reaction To Job Posting " + command.getListingName())
						.topic(EmailTopic.LISTING_RECRUITER_CONTACT_REQUEST)
						.attachments(this.buildAttachment(command.getFileType(), command.getFile()))
						.externalReference(command.getListingId().toString())
					.build();
		
		this.emailServiceListener.listenForSendEmailCommand(cInt);
		
		RequestSendEmailCommand cExt = 
				RequestSendEmailCommand
					.builder()
						.emailType(EmailType.EXTERN)
						.model(modelExt)
						.persistable(false)
						.recipients(Set.of(new EmailRecipient<UUID>(UUID.randomUUID(), command.getRecruiterId(), ContactType.RECRUITER)))
						.sender(new Sender<>(UUID.randomUUID(), "", SenderType.SYSTEM, "no-reply@arenella-ict.com"))
						.title("Arenella-ICT - Reaction To Job Posting")
						.topic(EmailTopic.LISTING_RECRUITER_CONTACT_REQUEST)
					.build();
		
		this.emailServiceListener.listenForSendEmailCommand(cExt);
		
	}

	/**
	* Refer to ExternalEventPublisher for details 
	*/
	@Override
	public void RequestSendListingAlertHitEmailCommand(RequestSendEmailCommand command) {
		this.emailServiceListener.listenForSendEmailCommand(command);
	}
	
	/**
	* Refer to ExternalEventPublisher for details 
	*/
	@Override
	public void publishListingAddedEvent(ListingAddedEvent event) {
		this.campaignEventListener.listenFor(event);
	}

	/**
	* Refer to ExternalEventPublisher for details 
	*/
	@Override
	public void publishListingDeletedEvent(ListingDeletedEvent event) {
		this.campaignEventListener.listenFor(event);
	}
	
	/**
	* Constructs the Attachment
	* @param command - contains the info about possible attachment
	* @return Attachments
	*/
	//TODO: [KP] Need to update this when/if multiple attachments possible
	private Set<Attachment> buildAttachment(String fileType, byte[] file){
		
		if (file == null) {
			return Set.of();
		}
		
		return Set.of(new Attachment(fileType, "candidates-cv", file));
		
	}

}