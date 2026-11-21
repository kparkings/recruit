package com.arenella.recruit.campaigns.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.arenella.recruit.campaigns.beans.CampaignEmailAttachment;
import com.arenella.recruit.campaigns.beans.CampaignEmailAttachment.FileType;

/**
* Unit tests for the CampaignEmailAttachmentAPIOutbound class
*/
class CampaignEmailAttachmentAPIOutboundTest {

	private static final UUID 		ATTACHMENT_ID 	= UUID.randomUUID();
	private static final UUID 		EMAIL_ID 		= UUID.randomUUID();
	private static final String 	SUBJECT 		= "Application for role";
	private static final FileType 	FILE_TYPE 		= FileType.pdf;
	private static final byte[] 	FILE_BYTES 		= new byte[] {};
	
	/**
	* Tests construction via a Builder 
	*/
	@Test
	void testConstruction() {
		
		CampaignEmailAttachment attachment = CampaignEmailAttachment
				.builder()
					.attachmentId(ATTACHMENT_ID)
					.emailId(EMAIL_ID)
					.name(SUBJECT)
					.fileType(FILE_TYPE)
					.fileBytes(FILE_BYTES)
				.build();
		
		CampaignEmailAttachmentAPIOutbound apiOutbound = CampaignEmailAttachmentAPIOutbound.fromDomain(attachment);
		
		assertEquals(ATTACHMENT_ID, apiOutbound.getAttachmentId());
		assertEquals(EMAIL_ID, 		apiOutbound.getEmailId());
		assertEquals(SUBJECT, 		apiOutbound.getName());
		
	}
}
