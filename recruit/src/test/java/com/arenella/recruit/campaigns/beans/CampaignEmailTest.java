package com.arenella.recruit.campaigns.beans;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/**
* Unit tests for the CampaignEmail class 
*/
class CampaignEmailTest {

	private static final UUID 								ID						= UUID.randomUUID();
	private static final UUID 								EXTERNAL_EMAIL_ID		= UUID.randomUUID();
	private static final UUID 								CAMPAIGN_ID				= UUID.randomUUID();
	private static final UUID 								ROLE_ID					= UUID.randomUUID();
	private static final String 							OWNING_RECRUITER_ID 	= "rec33";
	private static final String 							SENDER_NAME				= "jimmy";
	private static final String 							SENDER_EMAIL			= "a@b.cd";
	private static final String 							SUBJECT 				= "a Subject";
	private static final String 							BODY 					= "email body";
	private static final LocalDateTime						CREATED					= LocalDateTime.of(2026, 11,24,16,33,55);
	private static final boolean							EMAIL_READ				= true;
	private static final Set<CampaignEmailAttachment> 		ATTACHMENTS				= Set.of(new CampaignEmailAttachment());
	
	/**
	* Tests construction via a Builder 
	*/
	@Test
	void testConstruction() {
		
		CampaignEmail email = CampaignEmail
				.builder()
					.id(ID)
					.externalEmailId(EXTERNAL_EMAIL_ID)
					.campaignId(CAMPAIGN_ID)
					.roleId(ROLE_ID)
					.owningRecruiterId(OWNING_RECRUITER_ID)
					.senderName(SENDER_NAME)
					.senderEmail(SENDER_EMAIL)
					.subject(SUBJECT)
					.body(BODY)
					.created(CREATED)
					.readByAtLeastOneUser(EMAIL_READ)
					.attachments(ATTACHMENTS)
				.build();
		
		assertEquals(ID, 					email.getId());
		assertEquals(EXTERNAL_EMAIL_ID, 	email.getExternalEmailId());
		assertEquals(CAMPAIGN_ID, 			email.getCampaignId());
		assertEquals(ROLE_ID, 				email.getRoleId().orElseThrow());
		assertEquals(OWNING_RECRUITER_ID, 	email.getOwningRecruiterId());
		assertEquals(SENDER_NAME, 			email.getSenderName());
		assertEquals(SENDER_EMAIL, 			email.getSenderEmail());
		assertEquals(SUBJECT, 				email.getSubject());
		assertEquals(BODY, 				email.getBody());
		assertEquals(CREATED, 				email.getCreated());
		assertEquals(EMAIL_READ, 			email.isReadByAtLeastOneUser());
		assertEquals(1, 					email.getAttachments().size());
		
	}
	
	/**
	* Tests construction via a Builder using an Existing Email
	*/
	@Test
	void testConstructionFromExisting() {
		
		CampaignEmail email = CampaignEmail
				.builder()
					.id(ID)
					.externalEmailId(EXTERNAL_EMAIL_ID)
					.campaignId(CAMPAIGN_ID)
					.roleId(ROLE_ID)
					.owningRecruiterId(OWNING_RECRUITER_ID)
					.senderName(SENDER_NAME)
					.senderEmail(SENDER_EMAIL)
					.subject(SUBJECT)
					.body(BODY)
					.created(CREATED)
					.readByAtLeastOneUser(EMAIL_READ)
					.attachments(ATTACHMENTS)
				.build();
		
		assertEquals(ID, 					email.getId());
		assertEquals(EXTERNAL_EMAIL_ID, 	email.getExternalEmailId());
		assertEquals(CAMPAIGN_ID, 			email.getCampaignId());
		assertEquals(ROLE_ID, 				email.getRoleId().orElseThrow());
		assertEquals(OWNING_RECRUITER_ID, 	email.getOwningRecruiterId());
		assertEquals(SENDER_NAME, 			email.getSenderName());
		assertEquals(SENDER_EMAIL, 			email.getSenderEmail());
		assertEquals(SUBJECT, 				email.getSubject());
		assertEquals(BODY, 					email.getBody());
		assertEquals(CREATED, 				email.getCreated());
		assertEquals(EMAIL_READ, 			email.isReadByAtLeastOneUser());
		assertEquals(1, 					email.getAttachments().size());
		
		CampaignEmail clone = CampaignEmail
				.builder()
					.from(email)
				.build();
		
		assertEquals(ID, 					clone.getId());
		assertEquals(EXTERNAL_EMAIL_ID, 	clone.getExternalEmailId());
		assertEquals(CAMPAIGN_ID, 			clone.getCampaignId());
		assertEquals(ROLE_ID, 				clone.getRoleId().orElseThrow());
		assertEquals(OWNING_RECRUITER_ID, 	clone.getOwningRecruiterId());
		assertEquals(SENDER_NAME, 			clone.getSenderName());
		assertEquals(SENDER_EMAIL, 			clone.getSenderEmail());
		assertEquals(SUBJECT, 				clone.getSubject());
		assertEquals(BODY, 					clone.getBody());
		assertEquals(CREATED, 				clone.getCreated());
		assertEquals(EMAIL_READ, 			clone.isReadByAtLeastOneUser());
		assertEquals(1, 					clone.getAttachments().size());
		
	}
	
	/**
	* Tests Defaults 
	*/
	@Test
	void testConstructionDefaults() {
		
		CampaignEmail entity = CampaignEmail
				.builder()
				.build();
		
		assertTrue(entity.getAttachments().isEmpty());
		assertTrue(entity.getRoleId().isEmpty());
		
	}
	
}