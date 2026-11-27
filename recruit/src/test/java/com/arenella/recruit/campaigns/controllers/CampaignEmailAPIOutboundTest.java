package com.arenella.recruit.campaigns.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.arenella.recruit.campaigns.beans.CampaignEmail;
import com.arenella.recruit.campaigns.beans.CampaignEmailAttachment;

/**
* Unit tests for the CampaignEmailAPIOutbound class
*/
class CampaignEmailAPIOutboundTest {

	private static final UUID 								ID						= UUID.randomUUID();
	private static final UUID 								EXTERNAL_EMAIL_ID		= UUID.randomUUID();
	private static final UUID 								CAMPAIGN_ID				= UUID.randomUUID();
	private static final UUID 								ROLE_ID					= UUID.randomUUID();
	private static final String 							OWNING_RECRUITER_ID 	= "rec33";
	private static final String 							SENDER_NAME				= "jimmy";
	private static final String 							SUBJECT 				= "a Subject";
	private static final String 							BODY 				= "a Body";
	private static final String 							SENDER_EMAIL 			= "a.b@cd";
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
					.subject(SUBJECT)
					.body(BODY)
					.senderEmail(SENDER_EMAIL)
					.attachments(ATTACHMENTS)
					.created(CREATED)
					.readByAtLeastOneUser(EMAIL_READ)
				.build();
		
		CampaignEmailAPIOutbound apiOutbound = CampaignEmailAPIOutbound.builder().from(email).build();
		
		assertEquals(ID, 					apiOutbound.getId());
		assertEquals(CAMPAIGN_ID, 			apiOutbound.getCampaignId());
		assertEquals(ROLE_ID, 				apiOutbound.getRoleId().orElseThrow());
		assertEquals(OWNING_RECRUITER_ID, 	apiOutbound.getOwningRecruiterId());
		assertEquals(SENDER_NAME, 			apiOutbound.getSenderName());
		assertEquals(SENDER_EMAIL, 			apiOutbound.getSenderEmail());
		assertEquals(SUBJECT, 				apiOutbound.getSubject());
		assertEquals(BODY, 					apiOutbound.getBody());
		assertEquals(CREATED, 				apiOutbound.getCreated());
		assertEquals(EMAIL_READ, 			apiOutbound.isReadByAtLeastOneUser());
		assertEquals(1, 					apiOutbound.getAttachments().size());
		
	}
	
	/**
	* Tests Defaults 
	*/
	@Test
	void testConstructionDefaults() {
		
		CampaignEmailAPIOutbound entity = CampaignEmailAPIOutbound
				.builder()
				.build();
		
		assertTrue(entity.getAttachments().isEmpty());
		assertTrue(entity.getRoleId().isEmpty());
		
	}
	
}
