package com.arenella.recruit.adapters.events;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.arenella.recruit.emailservice.beans.Email;
import com.arenella.recruit.emailservice.beans.Email.EmailTopic;
import com.arenella.recruit.emailservice.beans.EmailAttachment.FileType;

/**
* Event containing details relating to a sent internal email 
*/
public class InternalEmailSentEvent {

	private UUID 						id;
	private EmailTopic					emailTopic;
	private String 						title;
	private String 						body;
	private String 						senderFirstName;
	private String 						senderSurname;
	private String 						senderEmail;
	private String						recipientContactId;
	private LocalDateTime 				created;
	private String						externalReference;
	private Set<Attachment>				attachments					= new LinkedHashSet<>();
	
	/**
	* Constructor based upon a Builder
	* @param builder - Contains initalization values
	*/
	public InternalEmailSentEvent(InternalEmailSentEventBuilder builder) {
		
		this.id 				= builder.id;
		this.emailTopic 		= builder.emailTopic;
		this.title 				= builder.title;
		this.body				= builder.body;
		this.senderFirstName 	= builder.senderFirstName;
		this.senderSurname	 	= builder.senderSurname;
		this.senderEmail		= builder.senderEmail;
		this.recipientContactId = builder.recipientContactId;
		this.externalReference	= builder.externalReference;
		this.created 			= builder.created;
		
		this.attachments.clear();
		this.attachments.addAll(builder.attachments);
		
	}
	
	/**
	* Returns the unique Id of the email
	* @return Id of email in email service
	*/
	public UUID getId() {
		return this.id;
	}
	
	/**
	* Returns the Topic of the email
	* @return way email is classified
	*/
	public EmailTopic getEmailTopic() {
		return this.emailTopic;
	}
	
	/**
	* Returns the title of the Email
	* @return Email title
	*/
	public String getTitle() {
		return this.title;
	}
	
	/**
	* Returns the Body of the Email
	* @return Email title
	*/
	public String getBody() {
		return this.body;
	}
	
	/**
	* Returns the first name of the sender of the Email
	* @return firstName of the Sender
	*/
	public String getSenderFirstName() {
		return this.senderFirstName;
	}
	
	/**
	* Returns the surname of the sender of the Email
	* @return surname of the Sender
	*/
	public String getSenderSurname() {
		return this.senderSurname;
	}

	/**
	* Returns the email adress of the sender of the Email
	* @return email address of the Sender
	*/
	public String getSenderEmail() {
		return this.senderEmail;
	}
	
	/**
	* Returns the Id of the Recipient of the email
	* @return Id of the email recipient
	*/
	public String getRecipientContactId() {
		return this.recipientContactId;
	}
	
	/**
	* Returns the date/time the Email was 
	* created
	* @return Creation time
	*/
	public LocalDateTime getCreated() {
		return this.created;
	}
	
	/**
	* Returns an Optional external reference for the email which depending upon the
	* Email topic allows an email to be associated with something such as a listing.
	* @return external reference
	*/
	public Optional<String> getExternalReference(){
		return Optional.ofNullable(this.externalReference);
	}
	
	/**
	* Returns the Attachments associated with the Email
	* @return Attachments
	*/
	public Set<Attachment> getAttachments() {
		return this.attachments;
	}
	
	/**
	* Returns a Builder for the Class
	* @return
	*/
	public static InternalEmailSentEventBuilder builder() {
		return new InternalEmailSentEventBuilder();
	}
	
	/**
	* Builder for the Class 
	*/
	public static class InternalEmailSentEventBuilder{
		
		private UUID 						id;
		private EmailTopic					emailTopic;
		private String						title;
		private String						body;
		private String 						senderFirstName;
		private String 						senderSurname;
		private String 						senderEmail;
		private String						recipientContactId;
		private LocalDateTime 				created;
		private String						externalReference;
		private Set<Attachment>				attachments					= new LinkedHashSet<>();
		
		/**
		* Populated Builder from Email the event relates to 
		* @param email - Email event related to 
		* @param topic - Topic of 
		* @param externalReference - General purpose Id. Actual use depends upon email topic.
		* @return
		*/
		public InternalEmailSentEventBuilder from(Email email, String senderFirstName, String senderSurname, String senderEmail, EmailTopic topic) {
			
			this.id 				= email.getId();
			this.emailTopic 		= topic;
			this.title 				= email.getTitle();
			this.body				= email.getBody();
			this.senderFirstName 	= senderFirstName;
			this.senderSurname 		= senderSurname;
			this.senderEmail		= senderEmail;
			this.recipientContactId = email.getRecipients().stream().findFirst().orElseThrow().getContactId();
			this.externalReference  = email.getExternalReference().orElse(null);
			this.created 			= email.getCreated();
			
			this.attachments.clear();
			
			this.attachments.addAll(email.getAttachments().stream().map(a -> new Attachment(a.getName(), a.getFileType(), a.getFileBytes())).collect(Collectors.toSet()));
		
		
			return this;
		}
		
		/**
		* Returns an initialized instance of the Class
		* @return Initialized instance
		*/
		public InternalEmailSentEvent build() {
			return new InternalEmailSentEvent(this);
		}
		
	}
	
	/**
	* Class represents and Attachment that is part of the Email 
	*/
	public static record Attachment(String name, FileType fileType, byte[] fileBytes){
	
	}
	
}