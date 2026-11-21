package com.arenella.recruit.campaigns.controllers;

import java.util.UUID;

import com.arenella.recruit.campaigns.beans.CampaignEmailAttachment;

/**
* APIOutbound representation of an Email attachment 
*/
public class CampaignEmailAttachmentAPIOutbound {

	private UUID 		attachmentId;
	private UUID 		emailId;
	private String 		name;
	
	/**
	* Default Constructor 
	*/
	public CampaignEmailAttachmentAPIOutbound() {
		//Hibernate
	}
	
	/**
	* Constructor based upon a Builder
	* @param builder - contains initialization values
	*/
	public CampaignEmailAttachmentAPIOutbound(CampaignEmailAttachmentAPIOutboundBuilder builder) {
		this.attachmentId 	= builder.attachmentId;
		this.emailId 		= builder.emailId;
		this.name			= builder.name;
	}
	
	/**
	* Returns the Unique id of the attachment
	* @return uinuqeId/PK
	*/
	public UUID getAttachmentId() {
		return this.attachmentId;
	}
	
	/**
	* Returns the unique Id of the Email the attachment
	* belongs to
	* @return Id of the email
	*/
	public UUID getEmailId() {
		return this.emailId;
	}
	
	/**
	* Returns the name of the Attachment 
	* @return
	*/
	public String getName() {
		return this.name;
	}
	
	/**
	* Returns a Builder for the class
	* @return Builder for the class
	*/
	public static CampaignEmailAttachmentAPIOutboundBuilder builder() {
		return new CampaignEmailAttachmentAPIOutboundBuilder();
	}
	
	/**
	* Builder for the EmailAttachmentEntity class
	* @author K Parkings
	*/
	public static class CampaignEmailAttachmentAPIOutboundBuilder{
		
		private UUID 		attachmentId;
		private UUID 		emailId;
		private String		name;
		
		/**
		* Sets the Unique id of the attachment
		* @param attachmentId - id of the attahment
		* @return Builder
		*/
		public CampaignEmailAttachmentAPIOutboundBuilder attachmentId(UUID attachmentId) {
			this.attachmentId = attachmentId;
			return this;
		}
		
		/**
		* Sets the Unique id of the Email the attachment is 
		* associated with 
		* @param emailId - id of the email
		* @return Builder
		*/
		public CampaignEmailAttachmentAPIOutboundBuilder emailId(UUID emailId) {
			this.emailId = emailId;
			return this;
		}
		
		/**
		* Sets the name of the Attachment
		* @param name - attachment name
		* @return Builder
		*/
		public CampaignEmailAttachmentAPIOutboundBuilder name(String name) {
			this.name = name;
			return this;
		}
		
		/**
		* Returns an initialized instance of the
		* EmailAttachmentEntity class
		* @return instance
		*/
		public CampaignEmailAttachmentAPIOutbound build() {
			return new CampaignEmailAttachmentAPIOutbound(this);
		}
	}

	/**
	* Converts form Domain to APIOutbound representation of an EmailAttachment
	* @param attachment - To convert
	* @return converted
	*/
	public static CampaignEmailAttachmentAPIOutbound fromDomain(CampaignEmailAttachment attachment) {
		return CampaignEmailAttachmentAPIOutbound
				.builder()
					.attachmentId(attachment.getAttachmentId())
					.emailId(attachment.getEmailId())
					.name(attachment.getName())
				.build();
	}
	
}