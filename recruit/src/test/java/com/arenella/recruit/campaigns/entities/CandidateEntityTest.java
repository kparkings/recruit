package com.arenella.recruit.campaigns.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.arenella.recruit.campaigns.beans.Candidate;
import com.arenella.recruit.campaigns.beans.Candidate.Type;

/**
* Unit tests for the CandidateEntity class 
*/
class CandidateEntityTest {

	private static final String 		ID 								= "123";
	private static final Type 			TYPE 							= Type.INTERNAL;
	private static final String 		FIRST_NAME 						= "kevin";
	private static final String 		SURNAME 						= "parkings";
	private static final String 		COUNTRY_CODE 					= "it";
	private static final String 		JOB_TITLE 						= "Java Developer";
	private static final String 		EMAIL 							= "kparkings@gmail.com";
	private static final boolean 		DELETED_FROM_SYSTEM 			= false;
	public static final LocalDateTime 	CREATED 						= LocalDateTime.of(2026, 9, 4, 18, 13, 01);
	public static final LocalDateTime 	LAST_DATA_RETENTION_AGREEMENT 	= LocalDateTime.of(2026, 9, 4, 19, 13, 01);
	public static final LocalDateTime 	LAST_DATA_RETENTION_EMAIL 		= LocalDateTime.of(2026, 9, 15, 12, 58, 01);
	public static final String			CREATED_BY						= "rec1";
	public static final UUID			CAMPAIGN_ID 					= UUID.randomUUID();
	public static final UUID			ROLE_ID							= UUID.randomUUID();
	public static final String			NOTES							= "some Notes";
	
	/**
	* Tests Construction based upon a Builder 
	*/
	@Test
	void testConstructor() {
		
		CandidateEntity entity = CandidateEntity
				.builder()
					.id(ID)
					.type(TYPE)
					.firstName(FIRST_NAME)
					.surname(SURNAME)
					.countryCode(COUNTRY_CODE)
					.jobTitle(JOB_TITLE)
					.email(EMAIL)
					.deletedFromSystem(DELETED_FROM_SYSTEM)
					.created(CREATED)
					.lastDataRetentionConfirmation(LAST_DATA_RETENTION_AGREEMENT)
					.dataRetentionRenewalEmailSent(LAST_DATA_RETENTION_EMAIL)
					.createdBy(CREATED_BY)
					.campaignId(CAMPAIGN_ID)
					.roleId(ROLE_ID)
					.notes(NOTES)
				.build();
		
		assertEquals(ID, 								entity.getId());
		assertEquals(TYPE, 								entity.getType());
		assertEquals(FIRST_NAME, 						entity.getFirstName());
		assertEquals(SURNAME, 							entity.getSurname());
		assertEquals(COUNTRY_CODE, 						entity.getCountryCode());
		assertEquals(JOB_TITLE, 						entity.getJobTitle());
		assertEquals(EMAIL, 							entity.getEmail());
		assertEquals(DELETED_FROM_SYSTEM, 				entity.isDeleteFromSystem());
		assertEquals(CREATED, 							entity.getCreated());
		assertEquals(LAST_DATA_RETENTION_AGREEMENT, 	entity.getLastDataRetentionConfirmation().orElseThrow());
		assertEquals(LAST_DATA_RETENTION_EMAIL, 		entity.getDataRetentionRenewalEmailSent().orElseThrow());
		assertEquals(CREATED_BY, 						entity.getCreatedBy());
		assertEquals(CAMPAIGN_ID, 						entity.getCampaignId().orElseThrow());
		assertEquals(ROLE_ID, 							entity.getRoleId().orElseThrow());
		assertEquals(NOTES, 							entity.getNotes());
		
	}
	
	/**
	* Tests conversion from Entity to Domain representation 
	*/
	@Test
	void testFromEntity() {
		
		Candidate candidate = Candidate
				.builder()
					.id(ID)
					.type(TYPE)
					.firstName(FIRST_NAME)
					.surname(SURNAME)
					.countryCode(COUNTRY_CODE)
					.jobTitle(JOB_TITLE)
					.email(EMAIL)
					.deletedFromSystem(DELETED_FROM_SYSTEM)
					.created(CREATED)
					.lastDataRetentionConfirmation(LAST_DATA_RETENTION_AGREEMENT)
					.dataRetentionRenewalEmailSent(LAST_DATA_RETENTION_EMAIL)
					.createdBy(CREATED_BY)
					.campaignId(CAMPAIGN_ID)
					.roleId(ROLE_ID)
					.notes(NOTES)
				.build();
		
		assertEquals(ID, 								candidate.getId());
		assertEquals(TYPE, 								candidate.getType());
		assertEquals(FIRST_NAME, 						candidate.getFirstName());
		assertEquals(SURNAME, 							candidate.getSurname());
		assertEquals(COUNTRY_CODE, 						candidate.getCountryCode());
		assertEquals(JOB_TITLE, 						candidate.getJobTitle());
		assertEquals(EMAIL, 							candidate.getEmail());
		assertEquals(DELETED_FROM_SYSTEM, 				candidate.isDeleteFromSystem());
		assertEquals(CREATED, 							candidate.getCreated());
		assertEquals(LAST_DATA_RETENTION_AGREEMENT, 	candidate.getLastDataRetentionConfirmation().orElseThrow());
		assertEquals(LAST_DATA_RETENTION_EMAIL, 		candidate.getDataRetentionRenewalEmailSent().orElseThrow());
		assertEquals(CREATED_BY, 						candidate.getCreatedBy());
		assertEquals(CAMPAIGN_ID, 						candidate.getCampaignId().orElseThrow());
		assertEquals(ROLE_ID, 							candidate.getRoleId().orElseThrow());
		assertEquals(NOTES, 							candidate.getNotes());
		
		CandidateEntity entity = CandidateEntity.toEntity(candidate);
		
		assertEquals(ID, 								entity.getId());
		assertEquals(TYPE, 								entity.getType());
		assertEquals(FIRST_NAME, 						entity.getFirstName());
		assertEquals(SURNAME, 							entity.getSurname());
		assertEquals(COUNTRY_CODE, 						entity.getCountryCode());
		assertEquals(JOB_TITLE, 						entity.getJobTitle());
		assertEquals(EMAIL, 							entity.getEmail());
		assertEquals(DELETED_FROM_SYSTEM, 				entity.isDeleteFromSystem());
		assertEquals(CREATED, 							entity.getCreated());
		assertEquals(LAST_DATA_RETENTION_AGREEMENT, 	entity.getLastDataRetentionConfirmation().orElseThrow());
		assertEquals(LAST_DATA_RETENTION_EMAIL, 		entity.getDataRetentionRenewalEmailSent().orElseThrow());
		assertEquals(CREATED_BY, 						entity.getCreatedBy());
		assertEquals(CAMPAIGN_ID, 						entity.getCampaignId().orElseThrow());
		assertEquals(ROLE_ID, 							entity.getRoleId().orElseThrow());
		assertEquals(NOTES, 							entity.getNotes());
		
	}
	
	/**
	* Tests conversion from Domain to Entity representation 
	*/
	@Test
	void testtoEntity() {
		
		CandidateEntity entity = CandidateEntity
				.builder()
					.id(ID)
					.type(TYPE)
					.firstName(FIRST_NAME)
					.surname(SURNAME)
					.countryCode(COUNTRY_CODE)
					.jobTitle(JOB_TITLE)
					.email(EMAIL)
					.deletedFromSystem(DELETED_FROM_SYSTEM)
					.created(CREATED)
					.lastDataRetentionConfirmation(LAST_DATA_RETENTION_AGREEMENT)
					.dataRetentionRenewalEmailSent(LAST_DATA_RETENTION_EMAIL)
					.createdBy(CREATED_BY)
					.campaignId(CAMPAIGN_ID)
					.roleId(ROLE_ID)
					.notes(NOTES)
				.build();
		
		assertEquals(ID, 								entity.getId());
		assertEquals(TYPE, 								entity.getType());
		assertEquals(FIRST_NAME, 						entity.getFirstName());
		assertEquals(SURNAME, 							entity.getSurname());
		assertEquals(COUNTRY_CODE, 						entity.getCountryCode());
		assertEquals(JOB_TITLE, 						entity.getJobTitle());
		assertEquals(EMAIL, 							entity.getEmail());
		assertEquals(DELETED_FROM_SYSTEM, 				entity.isDeleteFromSystem());
		assertEquals(CREATED, 							entity.getCreated());
		assertEquals(LAST_DATA_RETENTION_AGREEMENT, 	entity.getLastDataRetentionConfirmation().orElseThrow());
		assertEquals(LAST_DATA_RETENTION_EMAIL, 		entity.getDataRetentionRenewalEmailSent().orElseThrow());
		assertEquals(CREATED_BY, 						entity.getCreatedBy());
		assertEquals(CAMPAIGN_ID, 						entity.getCampaignId().orElseThrow());
		assertEquals(ROLE_ID, 							entity.getRoleId().orElseThrow());
		assertEquals(NOTES, 							entity.getNotes());
		
		Candidate candidate = CandidateEntity.fromEntity(entity);
		
		assertEquals(ID, 								candidate.getId());
		assertEquals(TYPE, 								candidate.getType());
		assertEquals(FIRST_NAME, 						candidate.getFirstName());
		assertEquals(SURNAME, 							candidate.getSurname());
		assertEquals(COUNTRY_CODE, 						candidate.getCountryCode());
		assertEquals(JOB_TITLE, 						candidate.getJobTitle());
		assertEquals(EMAIL, 							candidate.getEmail());
		assertEquals(DELETED_FROM_SYSTEM, 				candidate.isDeleteFromSystem());
		assertEquals(CREATED, 							candidate.getCreated());
		assertEquals(LAST_DATA_RETENTION_AGREEMENT, 	candidate.getLastDataRetentionConfirmation().orElseThrow());
		assertEquals(LAST_DATA_RETENTION_EMAIL, 		candidate.getDataRetentionRenewalEmailSent().orElseThrow());
		assertEquals(CREATED_BY, 						candidate.getCreatedBy());
		assertEquals(CAMPAIGN_ID, 						candidate.getCampaignId().orElseThrow());
		assertEquals(ROLE_ID, 							candidate.getRoleId().orElseThrow());
		assertEquals(NOTES, 							candidate.getNotes());
		
	}
	
}