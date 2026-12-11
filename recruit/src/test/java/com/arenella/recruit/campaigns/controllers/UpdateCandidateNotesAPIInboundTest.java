package com.arenella.recruit.campaigns.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
* Unit tests for the UpdateCandidateNotesAPIInbound class 
*/
class UpdateCandidateNotesAPIInboundTest {

	private static final String NOTES = "Some notes on the Candidate";
	
	/**
	* Tests construction via the Builder 
	*/
	@Test
	void testBuilder() {
		
		UpdateCandidateNotesAPIInbound inbound = UpdateCandidateNotesAPIInbound.builder().notes(NOTES).build();
		
		assertEquals(NOTES, inbound.getNotes());
		
	}
	
}
