package com.arenella.recruit.campaigns.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.arenella.recruit.campaigns.beans.Document;
import com.arenella.recruit.campaigns.beans.Document.DocumentType;

/**
* Unit tests for the DocumentEnity class 
*/
public class DocumentEntityTest {

	public static final UUID 			DOCUMENT_ID 		= UUID.randomUUID(); 
	public static final UUID 			CAMPAIGN_ID 		= UUID.randomUUID();
	public static final UUID 			ROLE_ID 			= UUID.randomUUID();
	public static final String 			CANDIDATE_ID 		= "can1";
	public static final String 			TITLE 				= "A title"; 
	public static final DocumentType 	TYPE 				= DocumentType.DOC; 
	public static final byte[] 			BYTES 				= new byte[] {};
	public static final LocalDateTime 	CREATED 			= LocalDateTime.of(2026, 4, 8, 22, 11, 10);
	
	/**
	* Tests construction via a Builder 
	*/
	@Test
	void testConstuction() {
		
		DocumentEntity document = DocumentEntity
				.builder()
					.documentId(DOCUMENT_ID)
					.campaignId(CAMPAIGN_ID)
					.roleId(ROLE_ID)
					.candidateId(CANDIDATE_ID)
					.title(TITLE)
					.type(TYPE)
					.bytes(BYTES)
					.created(CREATED)
				.build();
		
		assertEquals(DOCUMENT_ID, 	document.getDocumentId());
		assertEquals(CAMPAIGN_ID, 	document.getCampaignId());
		assertEquals(ROLE_ID, 		document.getRoleId().get());
		assertEquals(CANDIDATE_ID, 	document.getCandidateId().get());
		assertEquals(TITLE, 		document.getTitle());
		assertEquals(TYPE, 			document.getType());
		assertEquals(BYTES, 		document.getBytes());
		assertEquals(CREATED, 		document.getCreated());
		
	}
	
	/**
	* Tests construction via a Builder with default values
	*/
	@Test
	void testConstuctionDefaults() {
		
		DocumentEntity document = DocumentEntity
				.builder()
				.build();
		
		assertTrue(document.getRoleId().isEmpty());
		
	}

	/**
	* Tests conversion from Entity to Domain representation
	*/
	@Test
	void testFromEntity() {
		
		DocumentEntity entity = DocumentEntity
				.builder()
					.documentId(DOCUMENT_ID)
					.campaignId(CAMPAIGN_ID)
					.roleId(ROLE_ID)
					.candidateId(CANDIDATE_ID)
					.title(TITLE)
					.type(TYPE)
					.bytes(BYTES)
					.created(CREATED)
				.build();
		
		Document document = DocumentEntity.fromEntity(entity);
		
		assertEquals(DOCUMENT_ID, 	document.getDocumentId());
		assertEquals(CAMPAIGN_ID, 	document.getCampaignId());
		assertEquals(ROLE_ID, 		document.getRoleId().get());
		assertEquals(CANDIDATE_ID, 	document.getCandidateId().get());
		assertEquals(TITLE, 		document.getTitle());
		assertEquals(TYPE, 			document.getType());
		assertEquals(CREATED, 		document.getCreated());
		assertEquals(0, 			entity.getBytes().length);
	}
	
	/**
	* Tests conversion from Entity to Domain representation
	*/
	@Test
	void testToEntity() {
		
		Document document = Document
				.builder()
					.documentId(DOCUMENT_ID)
					.campaignId(CAMPAIGN_ID)
					.roleId(ROLE_ID)
					.candidateId(CANDIDATE_ID)
					.title(TITLE)
					.type(TYPE)
					.bytes(BYTES)
					.created(CREATED)
				.build();
		
		DocumentEntity entity= DocumentEntity.toEntity(document);
		
		assertEquals(DOCUMENT_ID, 	entity.getDocumentId());
		assertEquals(CAMPAIGN_ID, 	entity.getCampaignId());
		assertEquals(ROLE_ID, 		entity.getRoleId().get());
		assertEquals(CANDIDATE_ID, 		entity.getCandidateId().get());
		assertEquals(TITLE, 		entity.getTitle());
		assertEquals(TYPE, 			entity.getType());
		assertEquals(BYTES, 		entity.getBytes());
		assertEquals(CREATED, 		entity.getCreated());
		
	}
	
	/**
	* Tests conversion from Entity to Domain representation
	*/
	@Test
	void testFromEntityIncludeBytes() {
		
		DocumentEntity entity = DocumentEntity
				.builder()
					.documentId(DOCUMENT_ID)
					.campaignId(CAMPAIGN_ID)
					.roleId(ROLE_ID)
					.candidateId(CANDIDATE_ID)
					.title(TITLE)
					.type(TYPE)
					.bytes(BYTES)
					.created(CREATED)
				.build();
		
		Document document = DocumentEntity.fromEntityIncludeBytes(entity);
		
		assertEquals(DOCUMENT_ID, 	document.getDocumentId());
		assertEquals(CAMPAIGN_ID, 	document.getCampaignId());
		assertEquals(ROLE_ID, 		document.getRoleId().get());
		assertEquals(CANDIDATE_ID, 	document.getCandidateId().get());
		assertEquals(TITLE, 		document.getTitle());
		assertEquals(TYPE, 			document.getType());
		assertEquals(BYTES, 		document.getBytes());
		assertEquals(CREATED, 		document.getCreated());
	}
	
}