package com.arenella.recruit.campaigns.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.arenella.recruit.campaigns.beans.CampaignEmail;
import com.arenella.recruit.campaigns.beans.CampaignEmailAttachment;

/**
* Unit tests for the CampaignEmailEntity class 
*/
class CampaignEmailEntityTest {

	private static final UUID 								ID						= UUID.randomUUID();
	private static final UUID 								EXTERNAL_EMAIL_ID		= UUID.randomUUID();
	private static final UUID 								CAMPAIGN_ID				= UUID.randomUUID();
	private static final UUID 								ROLE_ID					= UUID.randomUUID();
	private static final String 							OWNING_RECRUITER_ID 	= "rec33";
	private static final String 							SENDER_NAME				= "jimmy";
	private static final String 							SENDER_EMAIL			= "a@b.cd";
	private static final String 							SUBJECT 				= "a Subject";
	private static final String 							BODY 					= "body of email";
	private static final LocalDateTime						CREATED					= LocalDateTime.of(2026, 11,24,16,33,55);
	private static final boolean							EMAIL_READ				= true;
	private static final Set<CampaignEmailAttachmentEntity> ATTACHMENTS				= Set.of(new CampaignEmailAttachmentEntity());
	
	/**
	* Tests construction via a Builder 
	*/
	@Test
	void testConstruction() {
		
		CampaignEmailEntity entity = CampaignEmailEntity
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
		
		assertEquals(ID, 					entity.getId());
		assertEquals(EXTERNAL_EMAIL_ID, 	entity.getExternalEmailId());
		assertEquals(CAMPAIGN_ID, 			entity.getCampaignId());
		assertEquals(ROLE_ID, 				entity.getRoleId().orElseThrow());
		assertEquals(OWNING_RECRUITER_ID, 	entity.getOwningRecruiterId());
		assertEquals(SENDER_NAME, 			entity.getSenderName());
		assertEquals(SENDER_EMAIL, 			entity.getSenderEmail());
		assertEquals(SUBJECT, 				entity.getSubject());
		assertEquals(BODY, 					entity.getBody());
		assertEquals(CREATED, 				entity.getCreated());
		assertEquals(EMAIL_READ, 			entity.isReadByAtLeastOneUser());
		assertEquals(1, 					entity.getAttachments().size());
		
	}
	
	/**
	* Tests Defaults 
	*/
	@Test
	void testConstructionDefaults() {
		
		CampaignEmailEntity entity = CampaignEmailEntity
				.builder()
				.build();
		
		assertTrue(entity.getAttachments().isEmpty());
		assertTrue(entity.getRoleId().isEmpty());
	}
	
	/**
	* Tests conversion from Entity to Domain representation
	*/
	@Test
	void testFromEntity() {
		
		CampaignEmailEntity entity = CampaignEmailEntity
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
		
		assertEquals(ID, 					entity.getId());
		assertEquals(EXTERNAL_EMAIL_ID, 	entity.getExternalEmailId());
		assertEquals(CAMPAIGN_ID, 			entity.getCampaignId());
		assertEquals(ROLE_ID, 				entity.getRoleId().orElseThrow());
		assertEquals(OWNING_RECRUITER_ID, 	entity.getOwningRecruiterId());
		assertEquals(SENDER_NAME, 			entity.getSenderName());
		assertEquals(SENDER_EMAIL, 			entity.getSenderEmail());
		assertEquals(SUBJECT, 				entity.getSubject());
		assertEquals(BODY, 					entity.getBody());
		assertEquals(CREATED, 				entity.getCreated());
		assertEquals(EMAIL_READ, 			entity.isReadByAtLeastOneUser());
		assertEquals(1, 					entity.getAttachments().size());
		
		CampaignEmail email = CampaignEmailEntity.fromEntity(entity);
		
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
		
	}
	
	/**
	* Tests conversion from Domain to Entity representation
	*/
	@Test
	void testToEntity() {
		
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
					.attachments(Set.of(CampaignEmailAttachment.builder().build()))
				.build();
		
		assertEquals(ID, 					email.getId());
		assertEquals(EXTERNAL_EMAIL_ID, 	email.getExternalEmailId());
		assertEquals(CAMPAIGN_ID, 			email.getCampaignId());
		assertEquals(ROLE_ID, 				email.getRoleId().orElseThrow());
		assertEquals(OWNING_RECRUITER_ID, 	email.getOwningRecruiterId());
		assertEquals(SENDER_NAME, 			email.getSenderName());
		assertEquals(SENDER_EMAIL, 			email.getSenderEmail());
		assertEquals(SUBJECT, 				email.getSubject());
		assertEquals(CREATED, 				email.getCreated());
		assertEquals(BODY, 					email.getBody());
		assertEquals(EMAIL_READ, 			email.isReadByAtLeastOneUser());
		assertEquals(1, 					email.getAttachments().size());
		
		CampaignEmailEntity entity = CampaignEmailEntity.toEntity(email);
		
		assertEquals(ID, 					entity.getId());
		assertEquals(EXTERNAL_EMAIL_ID, 	entity.getExternalEmailId());
		assertEquals(CAMPAIGN_ID, 			entity.getCampaignId());
		assertEquals(ROLE_ID, 				entity.getRoleId().orElseThrow());
		assertEquals(OWNING_RECRUITER_ID, 	entity.getOwningRecruiterId());
		assertEquals(SENDER_NAME, 			entity.getSenderName());
		assertEquals(SENDER_EMAIL, 			entity.getSenderEmail());
		assertEquals(SUBJECT, 				entity.getSubject());
		assertEquals(BODY, 					email.getBody());
		assertEquals(CREATED, 				entity.getCreated());
		assertEquals(EMAIL_READ, 			entity.isReadByAtLeastOneUser());
		assertEquals(1, 					entity.getAttachments().size());
		
	}
	
}