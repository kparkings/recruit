package com.arenella.recruit.campaigns.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.arenella.recruit.campaigns.beans.Document;
import com.arenella.recruit.campaigns.beans.Document.DocumentType;

/**
* Unit tests for the DocumentAPIOutbound class 
*/
class DocumentAPIOutboundTest {

	private static final UUID 				ID 				= UUID.randomUUID();
	private static final UUID 				CAMPAIGN_ID 	= UUID.randomUUID();
	private static final UUID 				ROLE_ID 		= UUID.randomUUID();
	private static final String 			CANDIDATE_ID 	= "can1";
	private static final String 			TITLE 			= "a title";
	private static final DocumentType 		TYPE 			= DocumentType.PDF;
	private static final LocalDateTime 		CREATED 		= LocalDateTime.of(2026, 12,19, 19,8,0);

	/**
	* Tests construction via a Builder 
	*/
	@Test
	void testConstruction() {
	
		Document document = Document
				.builder()
					.documentId(ID)
					.campaignId(CAMPAIGN_ID)
					.roleId(ROLE_ID)
					.candidateId(CANDIDATE_ID)
					.title(TITLE)
					.type(TYPE)
					.created(CREATED)
				.build();
		
		DocumentAPIOutbound outbound = DocumentAPIOutbound
				.builder()
					.from(document)
				.build();
		
		assertEquals(ID, 			outbound.getId());
		assertEquals(CAMPAIGN_ID, 	outbound.getCampaignId());
		assertEquals(ROLE_ID, 		outbound.getRoleId().orElse(null));
		assertEquals(CANDIDATE_ID, 	outbound.getCandidateId().orElse(null));
		assertEquals(TITLE, 		outbound.getTitle());
		assertEquals(TYPE, 			outbound.getType());
		assertEquals(CREATED, 		outbound.getCreated());
		
	}
	
}