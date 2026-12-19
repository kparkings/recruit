package com.arenella.recruit.campaigns.controllers;

import java.time.LocalDateTime;
import java.util.UUID;

import com.arenella.recruit.campaigns.beans.Document;
import com.arenella.recruit.campaigns.beans.Document.DocumentType;

/**
* API Outbound representation of a Document. Doesn't contain the bytes to prevent 
* slow fetches until the file actually needs to be opened
*/
public class DocumentAPIOutbound {

	private UUID 			id;
	private String 			title;
	private DocumentType 	type;
	private LocalDateTime 	created;
	
	/**
	* Constructor based upon a Builder
	* @param builder - Contains the initialization values
	*/
	public DocumentAPIOutbound(DocumentAPIOutboundBuilder builder) {
		this.id 		= builder.id;
		this.title 		= builder.title;
		this.type 		= builder.type;
		this.created 	= builder.created;
	}
	
	/**
	* Returns the unique Id of the Document
	* @return Document Id
	*/
	public UUID getId() {
		return this.id;
	}
	
	/**
	* Returns the title of the Document
	* @return - title
	*/
	public String getTitle() {
		return this.title;
	}
	
	/**
	* Returns the type of the Document
	* @return type
	*/
	public DocumentType getType() {
		return this.type;
	}
	
	/**
	* Returns when the Document was added to the system
	* @return upload/creation date
	*/
	public LocalDateTime getCreated() {
		return this.created;
	}
	
	/**
	* Returns a Builder for the class
	* @return Builder
	*/
	public static DocumentAPIOutboundBuilder builder() {
		return new DocumentAPIOutboundBuilder();
	}
	
	/**
	* Builder for the class 
	*/
	public static class DocumentAPIOutboundBuilder {
	
		private UUID 			id;
		private String 			title;
		private DocumentType 	type;
		private LocalDateTime 	created;
		
		/**
		* Initializes builder from an existing document
		* @param document - Contains initialization values
		* @return Builder
		*/
		DocumentAPIOutboundBuilder from(Document document) {
			this.id 		= document.getDocumentId();
			this.title 		= document.getTitle();
			this.type 		= document.getType();
			this.created 	= document.getCreated();
			return this;
		}
		
		/**
		* Returns an initialized instance
		* @return Initialized instance
		*/
		public DocumentAPIOutbound build() {
			return new DocumentAPIOutbound(this);
		}
		
	}
	
}
