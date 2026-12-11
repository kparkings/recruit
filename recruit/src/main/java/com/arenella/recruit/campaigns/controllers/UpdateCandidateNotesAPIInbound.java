package com.arenella.recruit.campaigns.controllers;

import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonPOJOBuilder;

/**
* Inbound API representation of a Note for 
* a Campaign Candidate 
*/
@JsonDeserialize(builder=UpdateCandidateNotesAPIInbound.UpdateCandidateNotesAPIInboundBuilder.class)
public class UpdateCandidateNotesAPIInbound {

	private String notes;
	
	/**
	* Constructor based on a Builder
	* @param builder - Contains initialization values
	*/
	public UpdateCandidateNotesAPIInbound(UpdateCandidateNotesAPIInboundBuilder builder) {
		this.notes = builder.notes;
	}
	
	/**
	* Returns the notes
	* @return Notes
	*/
	public String getNotes() {
		return this.notes;
	}
	
	/**
	* Builder for the class
	* @return Builder
	*/
	public static UpdateCandidateNotesAPIInboundBuilder builder() {
		return new UpdateCandidateNotesAPIInboundBuilder();
	}
	
	/**
	* Builder for the Class 
	*/
	@JsonPOJOBuilder(buildMethodName="build", withPrefix="")
	public static class UpdateCandidateNotesAPIInboundBuilder {
		
		private String notes;
		
		/**
		* Sets the notes for the Candidate relating to a specific
		* Campaign or Role
		* @param notes - Notes on the Candidate
		* @return Builder
		*/
		public UpdateCandidateNotesAPIInboundBuilder notes(String notes) {
			this.notes = notes;
			return this;
		}
		
		/**
		* Returns an initialized instance
		* @return - Initialized instance
		*/
		public UpdateCandidateNotesAPIInbound build() {
			return new UpdateCandidateNotesAPIInbound(this);
		}
		
	}
	
}