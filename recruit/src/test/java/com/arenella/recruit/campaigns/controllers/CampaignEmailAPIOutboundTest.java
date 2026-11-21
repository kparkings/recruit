package com.arenella.recruit.campaigns.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.arenella.recruit.campaigns.beans.CampaignEmail;
import com.arenella.recruit.campaigns.beans.CampaignEmailAttachment;

/**
* Unit tests for the CampaignEmailAPIOutbound class
*/
public class CampaignEmailAPIOutboundTest {

	private static final UUID 								ID						= UUID.randomUUID();
	private static final UUID 								EXTERNAL_EMAIL_ID		= UUID.randomUUID();
	private static final UUID 								CAMPAIGN_ID				= UUID.randomUUID();
	private static final UUID 								ROLE_ID					= UUID.randomUUID();
	private static final String 							OWNING_RECRUITER_ID 	= "rec33";
	private static final String 							SENDING_CANDIDATE_ID 	= "123";
	private static final String 							FIRST_NAME				= "jimmy";
	private static final String 							SURNAME					= "boo";
	private static final String 							SUBJECT 				= "a Subject";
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
					.sendingCandidateId(SENDING_CANDIDATE_ID)
					.firstName(FIRST_NAME)
					.surname(SURNAME)
					.subject(SUBJECT)
					.attachments(ATTACHMENTS)
				.build();
		
		CampaignEmailAPIOutbound apiOutbound = CampaignEmailAPIOutbound.builder().from(email).build();
		
		assertEquals(ID, 					apiOutbound.getId());
		assertEquals(EXTERNAL_EMAIL_ID, 	apiOutbound.getExternalEmailId());
		assertEquals(CAMPAIGN_ID, 			apiOutbound.getCampaignId());
		assertEquals(ROLE_ID, 				apiOutbound.getRoleId().orElseThrow());
		assertEquals(OWNING_RECRUITER_ID, 	apiOutbound.getOwningRecruiterId());
		assertEquals(SENDING_CANDIDATE_ID, 	apiOutbound.getSendingCandidateId().orElse(null));
		assertEquals(FIRST_NAME, 			apiOutbound.getFirstName());
		assertEquals(SURNAME, 				apiOutbound.getSurname());
		assertEquals(SUBJECT, 				apiOutbound.getSubject());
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
		
		assertTrue(entity.getSendingCandidateId().isEmpty());
		assertTrue(entity.getAttachments().isEmpty());
		assertTrue(entity.getRoleId().isEmpty());
		
	}
	
}
