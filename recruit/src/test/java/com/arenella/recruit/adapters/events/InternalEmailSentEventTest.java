package com.arenella.recruit.adapters.events;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.arenella.recruit.emailservice.beans.Email;
import com.arenella.recruit.emailservice.beans.EmailAttachment;
import com.arenella.recruit.emailservice.beans.Email.EmailRecipient;
import com.arenella.recruit.emailservice.beans.Email.EmailType;
import com.arenella.recruit.emailservice.beans.Email.Sender;
import com.arenella.recruit.emailservice.beans.Email.Status;
import com.arenella.recruit.emailservice.beans.Email.EmailRecipient.ContactType;
import com.arenella.recruit.emailservice.beans.Email.EmailTopic;
import com.arenella.recruit.emailservice.beans.Email.Sender.SenderType;

/**
* Unit tests for the InternalEmailSentEvent class 
*/
class InternalEmailSentEventTest {

	private final UUID 						recip1Id 					= UUID.randomUUID();
	private final UUID 						id							= UUID.randomUUID();
	private final String 					title						= "aTitle";
	private final EmailType 				emailType					= EmailType.EXTERN;
	private final String					senderContactId				= "scid1";
	private final Sender<?> 				sender						= new Sender<UUID>(UUID.randomUUID(), senderContactId, SenderType.SYSTEM, "norepy@renella-ict.com"); 
	private final LocalDateTime 			created						= LocalDateTime.of(2022,11,17, 19,11,00);
	private final LocalDateTime 			scheduledToBeSentAfter		= LocalDateTime.of(2022,11,17, 19,11,10);;
	private final LocalDateTime 			sent						= LocalDateTime.of(2022,11,17, 19,11,20);;
	private final String 					body						= "aBody";
	private final Status 					status						= Status.DRAFT;
	private final String					contactId1					= "cid1";
	private final EmailRecipient<UUID>		emailRecip1					= new EmailRecipient<UUID>(recip1Id,   contactId1, ContactType.RECRUITER);
	private final Set<EmailRecipient<UUID>> recipients					= Set.of(emailRecip1);
	private final Set<EmailAttachment>		attachments					= Set.of(EmailAttachment.builder().build());
	private final String					externalReference			= "fdds";
	private final String					senderFirstName 			= "Kevin";
	private final String					senderSurname 				= "Parkings";
	private final String					senderEmail 				= "kparkings@gmail.com";
	
	/**
	* Tests construction via a builder 
	*/
	@Test	
	void testConstruction() {
		
		Email email = Email
				.builder()
					.body(this.body)
					.created(this.created)
					.emailType(this.emailType)
					.id(this.id)
					.recipients(this.recipients)
					.scheduledToBeSentAfter(this.scheduledToBeSentAfter)
					.sender(this.sender)
					.sent(this.sent)
					.status(this.status)
					.title(this.title)
					.attachments(attachments)
					.externalReference(externalReference)
				.build();
		
		InternalEmailSentEvent event = InternalEmailSentEvent.builder().from(email, senderFirstName, senderSurname, senderEmail, EmailTopic.LISTING_RECRUITER_CONTACT_REQUEST).build();
		
		assertEquals(EmailTopic.LISTING_RECRUITER_CONTACT_REQUEST, 	event.getEmailTopic());
		assertEquals(title, 										event.getTitle());
		assertEquals(body, 										event.getBody());
		assertEquals(senderFirstName, 								event.getSenderFirstName());
		assertEquals(senderSurname, 								event.getSenderSurname());
		assertEquals(senderEmail, 									event.getSenderEmail());
		assertEquals(contactId1, 									event.getRecipientContactId());
		assertEquals(created, 										event.getCreated());
		assertEquals(1, 											event.getAttachments().size());
		
	}
	
}