package com.arenella.recruit.campaigns.controllers;

import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.arenella.recruit.campaigns.beans.CampaignEmail;

/**
* API Outboud representation of an Email 
*/
public class CampaignEmailAPIOutbound {

	private UUID 										id;
	private UUID 										campaignId;
	private UUID 										roleId;
	private String 										owningRecruiterId;
	private String 										firstName;
	private String 										surname;
	private String										email;
	private String 										subject;
	private Set<CampaignEmailAttachmentAPIOutbound> 	attachments	= new LinkedHashSet<>(); 
	
	/**
	* Default Constructor 
	*/
	public CampaignEmailAPIOutbound() {
		//Hibernate
	}
	
	/**
	* Constructor based upon a Builder
	* @param builder - Contains the Initialization values
	*/
	public CampaignEmailAPIOutbound(CampaignEmailAPIOutboundBuilder builder) {
		
		this.id 				= builder.id;
		this.campaignId			= builder.campaignId;
		this.roleId				= builder.roleId;
		this.owningRecruiterId 	= builder.owningRecruiterId;
		this.firstName 			= builder.firstName;
		this.surname 			= builder.surname;
		this.email				= builder.email;
		this.subject 			= builder.subject;
		
		this.attachments.clear();
		this.attachments.addAll(builder.attachments);
	}
	
	/**
	* Returns the Id of the Email
	* @return - Id of the email
	*/
	public UUID getId() {
		return this.id;
	}
	
	/**
	* Returns the Id of the Campaign the Email is associated with
	* @return - Id of the Campaign
	*/
	public UUID getCampaignId() {
		return this.campaignId;
	}
	
	/**
	* Returns the Id of the Role ( If Role level ) the Email 
	* is associated with
	* @return - Id of the Role
	*/
	public Optional<UUID> getRoleId() {
		return Optional.ofNullable(this.roleId);
	}
	
	/**
	* Returns the Id of the Recruiter that the email was originally sent to. The email is visible to 
	* any recruiter in the Campaign/Role but the recruiter remains the owner and this Id can be 
	* used to link back to that recruiter.
	* @return
	*/
	public String getOwningRecruiterId() {
		return this.owningRecruiterId;
	}
	
	/**
	* Returns the email senders first name
	* @return first name of sender
	*/
	public String getFirstName() {
		return this.firstName;
	}
	
	/**
	* Returns the email senders surname
	* @return surname of sender
	*/
	public String getSurname() {
		return this.surname;
	}
	
	/**
	* Returns the email senders email address
	* @return email of sender
	*/
	public String getEmail() {
		return this.email;
	}
	
	/**
	* Returns the email subject
	* @return email subject
	*/
	public String getSubject() {
		return this.subject;
	}
	
	/**
	* Returns any attachements for the email
	* @return attachements
	*/
	public Set<CampaignEmailAttachmentAPIOutbound> getAttachments() {
		return this.attachments;
	}
	
	/**
	* Returns a Builder for the Class 
	* @return
	*/
	public static CampaignEmailAPIOutboundBuilder builder() {
		return new CampaignEmailAPIOutboundBuilder();
	}
	
	/**
	* Builder for the Class 
	*/
	public static class CampaignEmailAPIOutboundBuilder {
		
		private UUID 										id;
		private UUID 										campaignId;
		private UUID 										roleId;
		private String 										owningRecruiterId;
		private String 										firstName;
		private String 										surname;
		private String										email;
		private String 										subject;
		private Set<CampaignEmailAttachmentAPIOutbound> 	attachments	= new LinkedHashSet<>(); 
		
		/**
		* Sets the Unique Id of the email
		* @param id - Id of the email
		* @return Builder
		*/
		public CampaignEmailAPIOutboundBuilder from(CampaignEmail email) {
			this.id 				= email.getId();
			this.campaignId 		= email.getCampaignId();
			this.roleId				= email.getRoleId().orElse(null);
			this.owningRecruiterId	= email.getOwningRecruiterId();
			this.firstName			= email.getFirstName();
			this.surname			= email.getSurname();
			this.email				= email.getEmail();
			this.subject			= email.getSubject();
			this.attachments.clear();

			this.attachments.addAll(email.getAttachments().stream().map(CampaignEmailAttachmentAPIOutbound::fromDomain).collect(Collectors.toSet()));
			return this; 
			
		}
		
		/**
		* Returns an initialized instance 
		* @return Initialized instance
		*/
		public CampaignEmailAPIOutbound build() {
			return new CampaignEmailAPIOutbound(this);
		}
	}
	
}
